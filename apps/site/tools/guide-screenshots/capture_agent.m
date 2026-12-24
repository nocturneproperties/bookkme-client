#import <UIKit/UIKit.h>
#import <Contacts/Contacts.h>
#import <IOSurface/IOSurfaceRef.h>
#import <mach/mach_time.h>
#import <objc/message.h>
#import <objc/runtime.h>
#import <dlfcn.h>
#import <netinet/in.h>
#import <sys/socket.h>

#pragma mark - Windows and theme

static UIUserInterfaceStyle style = UIUserInterfaceStyleLight;

static NSArray<UIWindow *> *visibleWindows(void) {
    NSMutableArray *windows = [NSMutableArray new];
    for (UIScene *scene in UIApplication.sharedApplication.connectedScenes) {
        if (![scene isKindOfClass:UIWindowScene.class]) continue;
        for (UIWindow *window in ((UIWindowScene *)scene).windows) if (!window.hidden) [windows addObject:window];
    }
    return [windows sortedArrayUsingComparator:^(UIWindow *a, UIWindow *b) { return [@(a.windowLevel) compare:@(b.windowLevel)]; }];
}

static void prepare(UIWindow *window) {
    [UIView setAnimationsEnabled:NO];
    window.layer.speed = 100;
    window.overrideUserInterfaceStyle = style;
}

static void applyTheme(NSString *theme) {
    style = [theme isEqual:@"dark"] ? UIUserInterfaceStyleDark : UIUserInterfaceStyleLight;
    for (UIWindow *window in visibleWindows()) prepare(window);
}

static void scrollToTop(UIView *view) {
    if ([view isKindOfClass:UIScrollView.class]) {
        UIScrollView *scroll = (UIScrollView *)view;
        BOOL vertical = scroll.contentSize.height > scroll.bounds.size.height;
        if (vertical) [scroll setContentOffset:CGPointMake(scroll.contentOffset.x, -scroll.adjustedContentInset.top) animated:NO];
    }
    for (UIView *child in view.subviews) scrollToTop(child);
}

static BOOL scrollsVertically(UIView *view) {
    if (![view isKindOfClass:UIScrollView.class] || [view isKindOfClass:UITextView.class]) return NO;
    UIScrollView *scroll = (UIScrollView *)view;
    return scroll.contentSize.height + scroll.adjustedContentInset.top + scroll.adjustedContentInset.bottom > scroll.bounds.size.height + 1;
}

static UIScrollView *scrollViewIn(UIView *view, CGPoint point) {
    if (view.hidden || !CGRectContainsPoint([view convertRect:view.bounds toView:nil], point)) return nil;
    for (UIView *child in view.subviews.reverseObjectEnumerator) {
        UIScrollView *found = scrollViewIn(child, point);
        if (found) return found;
    }
    return scrollsVertically(view) ? (UIScrollView *)view : nil;
}

static double scrollBy(CGPoint point, double distance) {
    UIScrollView *scroll;
    for (UIWindow *window in visibleWindows().reverseObjectEnumerator) if (!scroll) scroll = scrollViewIn(window, point);
    double before = scroll.contentOffset.y, top = -scroll.adjustedContentInset.top;
    double bottom = scroll.contentSize.height + scroll.adjustedContentInset.bottom - scroll.bounds.size.height;
    [scroll setContentOffset:CGPointMake(scroll.contentOffset.x, MAX(top, MIN(bottom, before + distance))) animated:NO];
    return scroll.contentOffset.y - before;
}

static UIDatePicker *datePickerIn(UIView *view) {
    for (UIView *child in view.subviews.reverseObjectEnumerator) {
        UIDatePicker *found = datePickerIn(child);
        if (found) return found;
    }
    return [view isKindOfClass:UIDatePicker.class] ? (UIDatePicker *)view : nil;
}

static NSString *pickTime(int hour, int minute) {
    UIDatePicker *picker;
    for (UIWindow *window in visibleWindows().reverseObjectEnumerator) if (!picker) picker = datePickerIn(window);
    if (!picker) return @"no time picker is open";
    NSCalendar *calendar = picker.calendar ?: NSCalendar.currentCalendar;
    [picker setDate:[calendar dateBySettingHour:hour minute:minute second:0 ofDate:picker.date options:0] animated:NO];
    [picker sendActionsForControlEvents:UIControlEventValueChanged];
    return nil;
}

#pragma mark - Accessibility tree

static void enableAccessibility(void) {
    void *library = dlopen("/usr/lib/libAccessibility.dylib", RTLD_NOW);
    for (NSString *name in @[@"_AXSSetAutomationEnabled", @"_AXSApplicationAccessibilitySetEnabled"]) {
        void (*enable)(BOOL) = dlsym(library, name.UTF8String);
        if (enable) enable(YES);
    }
}

static NSArray *childrenOf(id element) {
    for (NSString *name in @[@"automationElements", @"_accessibilityUserTestingChildren"]) {
        SEL selector = NSSelectorFromString(name);
        if (![element respondsToSelector:selector]) continue;
        NSArray *children = ((id (*)(id, SEL))objc_msgSend)(element, selector);
        if (children.count) return children;
    }
    return @[];
}

static NSUInteger typeOf(id element) {
    SEL selector = NSSelectorFromString(@"_accessibilityAutomationType");
    return [element respondsToSelector:selector] ? ((NSUInteger (*)(id, SEL))objc_msgSend)(element, selector) : 0;
}

static NSString *textOf(id value) {
    return [value isKindOfClass:NSAttributedString.class] ? [value string] : [value description];
}

static BOOL isInvisible(id element) {
    return [element isKindOfClass:UIView.class] && ([element isHidden] || [(UIView *)element alpha] < 0.01);
}

static NSArray<UIView *> *frontmostViews(void) {
    for (UIWindow *window in visibleWindows().reverseObjectEnumerator) {
        UIViewController *shown = window.rootViewController;
        while (shown.presentedViewController && !shown.presentedViewController.isBeingDismissed) shown = shown.presentedViewController;
        BOOL isMenu = [NSStringFromClass(shown.class) containsString:@"ContextMenu"];
        if (shown.presentingViewController && !isMenu) return @[shown.presentationController.containerView ?: shown.view];
    }
    return visibleWindows();
}

static void collect(id element, int depth, NSMutableArray *found) {
    if (isInvisible(element)) return;
    CGRect frame = [element accessibilityFrame];
    NSMutableDictionary *item = [NSMutableDictionary new];
    item[@"type"] = @(typeOf(element));
    item[@"class"] = NSStringFromClass([element class]);
    item[@"rect"] = @[@((int)frame.origin.x), @((int)frame.origin.y), @((int)frame.size.width), @((int)frame.size.height)];
    item[@"label"] = textOf([element accessibilityLabel]);
    item[@"value"] = textOf([element accessibilityValue]);
    item[@"enabled"] = @(([element accessibilityTraits] & UIAccessibilityTraitNotEnabled) == 0);
    [found addObject:item];
    if (depth < 80) for (id child in childrenOf(element)) collect(child, depth + 1, found);
}

#pragma mark - Touches

typedef struct __IOHIDEvent *HIDEvent;
static const uint32_t digitizerIsDisplayIntegrated = (11 << 16) | 25;

static UIWindow *windowAt(CGPoint point) {
    for (UIWindow *window in visibleWindows().reverseObjectEnumerator) {
        if ([window hitTest:[window convertPoint:point fromWindow:nil] withEvent:nil]) return window;
    }
    return visibleWindows().lastObject;
}

static void touch(UIWindow *window, CGPoint point, BOOL down, BOOL moved) {
    HIDEvent (*createHand)(CFAllocatorRef, uint64_t, uint32_t, uint32_t, uint32_t, uint32_t, uint32_t, double, double, double, double, double, Boolean, Boolean, uint32_t) = dlsym(RTLD_DEFAULT, "IOHIDEventCreateDigitizerEvent");
    HIDEvent (*createFinger)(CFAllocatorRef, uint64_t, uint32_t, uint32_t, uint32_t, double, double, double, double, double, Boolean, Boolean, uint32_t) = dlsym(RTLD_DEFAULT, "IOHIDEventCreateDigitizerFingerEvent");
    void (*append)(HIDEvent, HIDEvent, uint32_t) = dlsym(RTLD_DEFAULT, "IOHIDEventAppendEvent");
    void (*setInteger)(HIDEvent, uint32_t, int) = dlsym(RTLD_DEFAULT, "IOHIDEventSetIntegerValue");
    void (*setContext)(HIDEvent, uint32_t, uint8_t, uint8_t, CFStringRef, double, float) = dlsym(RTLD_DEFAULT, "BKSHIDEventSetDigitizerInfo");
    uint64_t now = mach_absolute_time();
    uint32_t change = moved ? 4 : 3;
    HIDEvent hand = createHand(NULL, now, 3, 0, 0, change, 0, 0, 0, 0, 0, 0, 0, down, 0);
    HIDEvent finger = createFinger(NULL, now, 1, 2, change, point.x, point.y, 0, down ? 0.5 : 0, 0, down, down, 0);
    setInteger(hand, digitizerIsDisplayIntegrated, 1);
    setInteger(finger, digitizerIsDisplayIntegrated, 1);
    append(hand, finger, 0);
    setContext(hand, ((uint32_t (*)(id, SEL))objc_msgSend)(window, NSSelectorFromString(@"_contextId")), 0, 0, NULL, 0, 0);
    ((void (*)(id, SEL, HIDEvent))objc_msgSend)(UIApplication.sharedApplication, NSSelectorFromString(@"_enqueueHIDEvent:"), hand);
    CFRelease(finger);
    CFRelease(hand);
}

static void onMain(dispatch_block_t block) {
    dispatch_sync(dispatch_get_main_queue(), block);
}

static void tap(CGPoint point) {
    __block UIWindow *window;
    onMain(^{ window = windowAt(point); touch(window, point, YES, NO); });
    usleep(50000);
    onMain(^{ touch(window, point, NO, NO); });
}

static void drag(CGPoint from, CGPoint to, int milliseconds) {
    __block UIWindow *window;
    int steps = MAX(milliseconds / 10, 5);
    onMain(^{ window = windowAt(from); touch(window, from, YES, NO); });
    for (int step = 1; step <= steps + 8; step++) {
        double part = MIN(1.0, (double)step / steps);
        usleep(10000);
        onMain(^{ touch(window, CGPointMake(from.x + (to.x - from.x) * part, from.y + (to.y - from.y) * part), YES, YES); });
    }
    onMain(^{ touch(window, to, NO, NO); });
}

#pragma mark - Requests in flight

static NSHashTable<NSURLSessionTask *> *tasks;
static IMP originalResume;

static BOOL isAppRequest(NSURLSessionTask *task) {
    return [task.originalRequest.URL.host containsString:@"bookkme"] || [task.originalRequest.URL.path hasPrefix:@"/api/"];
}

static void trackedResume(NSURLSessionTask *task, SEL selector) {
    if (isAppRequest(task)) @synchronized (tasks) { [tasks addObject:task]; }
    ((void (*)(id, SEL))originalResume)(task, selector);
}

static void trackRequests(void) {
    tasks = [NSHashTable weakObjectsHashTable];
    NSURLSessionTask *sample = [NSURLSession.sharedSession dataTaskWithURL:[NSURL URLWithString:@"https://localhost"]];
    Method resume = class_getInstanceMethod(sample.class, @selector(resume));
    [sample cancel];
    originalResume = method_setImplementation(resume, (IMP)trackedResume);
}

static NSString *runningRequest(void) {
    @synchronized (tasks) {
        for (NSURLSessionTask *task in tasks) if (task.state == NSURLSessionTaskStateRunning) return task.originalRequest.URL.path;
    }
    return nil;
}

#pragma mark - Screen

static IOSurfaceRef surface;
static NSMutableData *lastFrame;

static void renderScreen(void) {
    static int (*render)(mach_port_t, CFStringRef, IOSurfaceRef, int, int);
    if (!surface) {
        render = dlsym(RTLD_DEFAULT, "CARenderServerRenderDisplay");
        CGSize size = UIScreen.mainScreen.nativeBounds.size;
        surface = IOSurfaceCreate((__bridge CFDictionaryRef)@{
            (id)kIOSurfaceWidth: @((int)size.width), (id)kIOSurfaceHeight: @((int)size.height),
            (id)kIOSurfaceBytesPerElement: @4, (id)kIOSurfacePixelFormat: @((int)'BGRA'),
        });
        lastFrame = [NSMutableData dataWithLength:IOSurfaceGetAllocSize(surface)];
    }
    render(0, CFSTR("LCD"), surface, 0, 0);
}

static BOOL frameChanged(void) {
    renderScreen();
    IOSurfaceLock(surface, kIOSurfaceLockReadOnly, NULL);
    const uint32_t *current = IOSurfaceGetBaseAddress(surface);
    uint32_t *previous = lastFrame.mutableBytes;
    size_t row = IOSurfaceGetBytesPerRow(surface) / 4, statusBar = 54 * 3 * row, count = row * IOSurfaceGetHeight(surface);
    int changed = 0;
    for (size_t index = statusBar; index < count; index += 7) changed += current[index] != previous[index];
    memcpy(previous, current, count * 4);
    IOSurfaceUnlock(surface, kIOSurfaceLockReadOnly, NULL);
    return changed > 40;
}

static NSString *settle(int quietMilliseconds, int timeoutMilliseconds) {
    uint64_t start = clock_gettime_nsec_np(CLOCK_MONOTONIC), quietSince = start;
    for (;;) {
        onMain(^{});
        NSString *request = runningRequest();
        BOOL changed = frameChanged();
        uint64_t now = clock_gettime_nsec_np(CLOCK_MONOTONIC);
        if (request || changed) quietSince = now;
        if (now - quietSince >= quietMilliseconds * NSEC_PER_MSEC) return nil;
        if (now - start > timeoutMilliseconds * NSEC_PER_MSEC) return request ? [@"still loading " stringByAppendingString:request] : @"the screen keeps changing";
        usleep(12000);
    }
}

static NSDictionary *saveScreen(NSString *path) {
    renderScreen();
    IOSurfaceLock(surface, kIOSurfaceLockReadOnly, NULL);
    size_t row = IOSurfaceGetBytesPerRow(surface);
    NSData *pixels = [NSData dataWithBytesNoCopy:IOSurfaceGetBaseAddress(surface) length:row * IOSurfaceGetHeight(surface) freeWhenDone:NO];
    BOOL saved = [pixels writeToFile:path atomically:NO];
    IOSurfaceUnlock(surface, kIOSurfaceLockReadOnly, NULL);
    return saved ? @{@"width": @(IOSurfaceGetWidth(surface)), @"height": @(IOSurfaceGetHeight(surface)), @"row": @(row)} : @{@"error": @"the screenshot was not written"};
}

#pragma mark - Address book

static NSString *replaceContacts(NSArray<NSArray<NSString *> *> *people) {
    CNContactStore *store = [CNContactStore new];
    CNSaveRequest *request = [CNSaveRequest new];
    NSError *error;
    CNContactFetchRequest *everyone = [[CNContactFetchRequest alloc] initWithKeysToFetch:@[CNContactIdentifierKey]];
    [store enumerateContactsWithFetchRequest:everyone error:&error usingBlock:^(CNContact *contact, BOOL *stop) {
        [request deleteContact:contact.mutableCopy];
    }];
    if (error) return error.localizedDescription;
    for (NSArray<NSString *> *person in people) {
        CNMutableContact *contact = [CNMutableContact new];
        contact.givenName = person[0];
        contact.familyName = person[1];
        contact.phoneNumbers = @[[CNLabeledValue labeledValueWithLabel:CNLabelPhoneNumberMobile value:[CNPhoneNumber phoneNumberWithStringValue:person[2]]]];
        [request addContact:contact toContainerWithIdentifier:nil];
    }
    return [store executeSaveRequest:request error:&error] ? nil : error.localizedDescription;
}

static void keepKeyboardClosed(void) {
    for (Class field in @[UITextField.class, UITextView.class]) {
        class_replaceMethod(field, @selector(becomeFirstResponder), imp_implementationWithBlock(^BOOL(id view) { return NO; }), "B@:");
    }
}

#pragma mark - Commands

static id failure(NSString *error) {
    return error ? @{@"error": error} : @{};
}

static id run(NSDictionary *command) {
    NSString *name = command[@"do"];
    CGPoint point = CGPointMake([command[@"x"] doubleValue], [command[@"y"] doubleValue]);
    __block id result = @{};
    if ([name isEqual:@"tree"]) {
        NSMutableArray *found = [NSMutableArray new];
        onMain(^{ for (UIView *view in frontmostViews()) collect(view, 0, found); });
        return found;
    }
    if ([name isEqual:@"tap"]) tap(point);
    else if ([name isEqual:@"drag"]) drag(point, CGPointMake([command[@"toX"] doubleValue], [command[@"toY"] doubleValue]), [command[@"ms"] intValue]);
    else if ([name isEqual:@"settle"]) return failure(settle([command[@"quiet"] intValue], [command[@"timeout"] intValue]));
    else if ([name isEqual:@"screen"]) return saveScreen(command[@"path"]);
    else if ([name isEqual:@"theme"]) onMain(^{ applyTheme(command[@"style"]); });
    else if ([name isEqual:@"top"]) onMain(^{ for (UIWindow *window in visibleWindows()) scrollToTop(window); });
    else if ([name isEqual:@"scroll"]) onMain(^{ result = @{@"moved": @(scrollBy(point, [command[@"by"] doubleValue]))}; });
    else if ([name isEqual:@"time"]) onMain(^{ result = failure(pickTime([command[@"hour"] intValue], [command[@"minute"] intValue])); });
    else if ([name isEqual:@"contacts"]) return failure(replaceContacts(command[@"people"]));
    else return failure([@"unknown command " stringByAppendingString:name]);
    return result;
}

static void answer(int client) {
    FILE *input = fdopen(client, "r");
    char *line = NULL;
    size_t capacity = 0;
    while (getline(&line, &capacity, input) > 0) {
        @autoreleasepool {
            NSDictionary *command = [NSJSONSerialization JSONObjectWithData:[NSData dataWithBytes:line length:strlen(line)] options:0 error:nil];
            NSMutableData *reply = [NSJSONSerialization dataWithJSONObject:run(command) options:0 error:nil].mutableCopy;
            [reply appendBytes:"\n" length:1];
            for (size_t sent = 0; sent < reply.length;) {
                ssize_t count = write(client, reply.bytes + sent, reply.length - sent);
                if (count <= 0) break;
                sent += count;
            }
        }
    }
    free(line);
    fclose(input);
}

static void listenForCommands(void) {
    int server = socket(AF_INET, SOCK_STREAM, 0), on = 1;
    setsockopt(server, SOL_SOCKET, SO_REUSEADDR, &on, sizeof on);
    struct sockaddr_in address = {.sin_len = sizeof address, .sin_family = AF_INET, .sin_port = htons(atoi(getenv("BOOKKME_CAPTURE_PORT"))), .sin_addr.s_addr = htonl(INADDR_LOOPBACK)};
    if (bind(server, (struct sockaddr *)&address, sizeof address) || listen(server, 1)) {
        NSLog(@"bookkme capture: the port is taken");
        return;
    }
    for (;;) answer(accept(server, NULL, NULL));
}

__attribute__((constructor)) static void startCapture(void) {
    if (!getenv("BOOKKME_CAPTURE_PORT")) return;
    signal(SIGPIPE, SIG_IGN);
    enableAccessibility();
    trackRequests();
    keepKeyboardClosed();
    [NSNotificationCenter.defaultCenter addObserverForName:UIWindowDidBecomeVisibleNotification object:nil queue:nil usingBlock:^(NSNotification *note) {
        prepare(note.object);
    }];
    [NSThread detachNewThreadWithBlock:^{ listenForCommands(); }];
}
