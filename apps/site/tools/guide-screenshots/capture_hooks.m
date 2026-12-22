#import <UIKit/UIKit.h>
#import <notify.h>

static UIUserInterfaceStyle style = UIUserInterfaceStyleLight;

static void prepare(UIWindow *window) {
    [UIView setAnimationsEnabled:NO];
    window.layer.speed = 100;
    window.overrideUserInterfaceStyle = style;
}

static void listen(const char *name, UIUserInterfaceStyle requested) {
    int token;
    notify_register_dispatch(name, &token, dispatch_get_main_queue(), ^(int unused) {
        style = requested;
        for (UIScene *scene in UIApplication.sharedApplication.connectedScenes) {
            if (![scene isKindOfClass:UIWindowScene.class]) continue;
            for (UIWindow *window in ((UIWindowScene *)scene).windows) prepare(window);
        }
    });
}

__attribute__((constructor)) static void installCaptureHooks(void) {
    listen("bookkme.capture.light", UIUserInterfaceStyleLight);
    listen("bookkme.capture.dark", UIUserInterfaceStyleDark);
    [NSNotificationCenter.defaultCenter addObserverForName:UIWindowDidBecomeVisibleNotification object:nil queue:nil usingBlock:^(NSNotification *note) {
        prepare(note.object);
    }];
}
