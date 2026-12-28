# Translations

The rules, glossary and prompt for every translation of BookkMe's texts. **Read this file before adding, changing or translating any user-visible string**, whether you are an AI agent working in this repo or a person pasting strings into an AI chat. The file layout rules (sibling folders, identical keys, locale lists) are in **Translations** in the root `AGENTS.md`; this file covers the wording.

The goal is a text a native speaker would never suspect of being translated. A translation that is correct but reads like English in Ukrainian, Polish or Russian words is a defect, the same as a wrong placeholder.

## Languages

| Surface | Strings | Languages |
|---|---|---|
| Business app (Android/iOS) | `feature/*/presentation`, `designsystem`, `core/presentation`, `library/*` `moko-resources` | `base` (English), `uk`, `pl`, `ru` |
| Client web app / Telegram Mini App | `apps/client` and the feature modules it uses | `base`, `uk`, `pl`, `ru` |
| Website | `apps/site/src/commonMain/moko-resources` | `base`, `uk`, `pl` (no Russian) |

Translate into every sibling folder that exists next to the `base/strings.xml` you changed, and into no others.

## Sounding native

Translate what the string **does**, not what it says. Before writing, answer three questions: where is it shown (button, title, error, push), who reads it (owner, employee, client), and what would a person at the front desk of a salon say in that language at that moment. Then write that, inside the rules below.

1. **Write the sentence the target language would start with.** Do not keep the English word order, sentence count or parts of speech. `Who would you like?` is `До кого записатися?` / `Do kogo się zapisać?` / `К кому записаться?`, not a question about liking. `Almost there.` is `Майже готово.` / `Prawie gotowe.` / `Почти готово.`
2. **Known first, new last.** Slavic word order carries the emphasis that English puts in articles and stress: the topic opens the sentence, the news closes it. `No appointments for this day` → `На цей день записів немає`, `На этот день записей нет`; `No days off scheduled.` → `Вихідних не заплановано.` Polish states absence with `Brak` first: `Brak wizyt w tym dniu`.
3. **Drop what the language does not say.**
   - Possessives that only stand in for an article: `Check your internet connection` → `Перевірте підключення до інтернету`, `Sprawdź połączenie z internetem`, `Проверьте подключение к интернету`.
   - `Please`, `Oops!`, `successfully`, `simply`, `just`: `Please try again` → `Спробуйте ще раз`, `Spróbuj ponownie`, `Попробуйте ещё раз`; `Saved successfully` → `Збережено`, `Zapisano`, `Сохранено`. Apologise (`Перепрошуємо`, `Przepraszamy`, `Извините`) only when BookkMe itself failed and the English does.
   - Subject pronouns in Polish, always (`Możesz zamknąć`, never `Ty możesz zamknąć`); `ви`/`вы` whenever the verb ending already says it (`Спробуйте`, not `Ви спробуйте`).
   - `Are you sure you want to…?` in Ukrainian and Russian: ask with the bare infinitive, `Скасувати запис?`, `Отменить запись?`. Polish keeps either `Anulować wizytę?` or, for a destructive action, `Czy na pewno chcesz anulować tę wizytę?`.
4. **Use the reflexive possessive when the owner is the subject.** `Change the name on your account` → `Змініть імʼя у своєму обліковому записі`, `Zmień imię na swoim koncie`, `Измените имя в своём аккаунте`. `ваш` / `Twój` / `ваш` stay when the owner is not the subject: `Ваш доступ призупинено`, `Twój dostęp został zawieszony`.
5. **Say "it is possible", not "you can".** Ukrainian and Russian prefer the impersonal `можна` / `можно`, `не можна` / `нельзя`, `треба` / `нужно`, `варто` / `стоит`: `You can send a new one any time` → `Новий можна надіслати будь-коли`, `Новый можно отправить в любой момент`. Polish keeps the second person (`Nową możesz wysłać w każdej chwili`) or `można`.
6. **Verbs, not chains of nouns.** `to confirm the booking` is `щоб підтвердити запис`, `aby potwierdzić rezerwację`, `чтобы подтвердить запись`, never `для здійснення підтвердження запису` / `w celu dokonania potwierdzenia` / `для осуществления подтверждения`. Office style (`здійснити`, `належним чином`, `dokonać`, `niniejszy`, `осуществить`, `данный`) belongs only in legal documents.
7. **Report results with the short impersonal form**, without `було` / `został` / `был` unless the time matters: `Запит надіслано`, `Послугу видалено` (Ukrainian `-но/-то` with the object in the accusative); `Zapisano`, `Nie wybrano usług`, `Prośba wysłana`; `Сохранено`, `Запрос отправлен`.
8. **Choose the verb aspect by what happens.** A button that acts once is perfective (`Зберегти`, `Zapisz`, `Сохранить`). A switch or setting that describes ongoing behaviour is imperfective (`Надсилати звіти про збої`, `Wysyłaj raporty o awariach`, `Отправлять отчёты о сбоях`; `Автоматично схвалювати запити`, `Automatycznie zatwierdzaj prośby`).
9. **Keep people's words for people's things.** Use the word a client or a salon owner uses aloud (`записатися до майстра`, `umówić wizytę`, `записаться к мастеру`), not the interface jargon of the English (`slot`, `booking flow`, `no-show`). The glossary fixes these words; inside its limits pick the everyday one.
10. **Idioms, wordplay and marketing lines are rewritten, not translated.** Site headlines carry an idea and a rhythm: `No sign-up to give up on` → `Реєстрація, яку не кидають на півдорозі`, `Rejestracja, której nikt nie porzuca`. When no equivalent exists, write a plain strong sentence; never a literal one.
11. **One English word may need several translations.** `Done` is `Готово` on a button and `Завершено` as a status; `time` is `час` but in Polish `godzina` (a time of day) or `termin` (a free time to book), never `czas` for a clock time; a `free` time is `вільний` / `wolny` / `свободный`, never the word for "at no cost". When one key is reused where the languages need different forms (noun vs verb, button vs title, two genders), add a key instead of compromising.
12. **Test by reading without the English.** Read only the translation, aloud, as its reader on that screen. Rewrite if you can guess the English sentence behind it, if you would not say it to a client, or if a shorter way to say it exists.

When the English source is itself clumsy or wrong, fix the English string first (see **English source**), then translate the fixed text.

## Voice

- **Plain, short and friendly.** Write the way a well-made native app talks, not the way a manual or a government form does. The reference for standard controls (`Cancel`, `Done`, `Settings`, permissions, pickers) is the wording of iOS, Android and Telegram in that language; the reference for booking words is how salons and their clients speak.
- **Address the user directly.**
  - Ukrainian: plural `ви`, **lowercase** in the middle of a sentence (`ваш`, `вам`).
  - Russian: `вы`, **lowercase** in the middle of a sentence.
  - Polish: informal singular `ty`, with the pronoun **capitalised** in the middle of a sentence (`Twój`, `Twoja`, `Ci`, `Cię`, `Ciebie`, `Tobą`), as the existing texts do; `swój` stays lowercase. Never `Pan`/`Pani`/`Państwo`.
- **We are `ми` / `my` / `мы`.** BookkMe speaks as "we" only for what it does itself (`Ми надіслали код`, `Wysłaliśmy kod`, `Мы отправили код`), never to describe the user's own action.
- **No gendered forms for the user.** Ukrainian and Russian plural `ви`/`вы` are already neutral (`Ви увійшли`). In Polish avoid the past tense of the second person (`zapisałeś`/`zapisałaś`): use the present tense, an impersonal form (`Zapisano`, `Wysłano`) or a noun phrase (`Prośba wysłana.`). Only legal consent lines that cannot be rephrased carry both forms: `прочитав(-ла)`, `przeczytałem(-am)`, `przeczytałeś(-aś)`, `прочитал(а)`.
- **Roles are generic masculine nouns** (`клієнт`, `працівник`, `спеціаліст`; `klient`, `pracownik`, `specjalista`; `клиент`, `сотрудник`, `специалист`), but never build a sentence that forces a gender on a named person (see **Placeholders**).
- **The business is not a person.** Write about it in the third person (`бізнес`, `firma`, `бизнес`). Polish always uses `firma`, never `biznes`.
- **Do not add or drop meaning.** Keep the facts, numbers, limits and calls to action of the English text. Shorter is fine when nothing is lost. Never add a claim the English does not make (`безкоштовно`, `za darmo`, `найкращий`, `gwarantujemy`); the site never calls the product free.
- **Calm punctuation.** No exclamation mark unless the English has one, and none in errors. No emoji, no ALL CAPS.

### Register by surface

| Surface | Register |
|---|---|
| Business app | Neutral and efficient: the reader is at work. Labels are nouns, actions are short verbs, errors say what happened and what to do next. |
| Client web app / Mini App | Warmer and conversational: the reader is a guest. Screen titles are full sentences that end with a period (`Оберіть час.`, `Wybierz godzinę.`), messages sound like a person (`Майже готово.`). |
| Push and chat notifications | The fact first, in the first three or four words (who, what, when); one or two short sentences; no greeting. |
| Errors | What happened, then what to do: `Не вдалося оновити. Спробуйте ще раз.` Never blame (`Неправильний код`, not `Ви ввели неправильний код`), never a bare `Помилка` / `Błąd` / `Ошибка` when the cause is known. |
| Site landing pages | Confident marketing prose, rewritten for the language (rule 10). Short sentences, concrete nouns, no superlatives. |
| Site guides | Steps in the imperative (`Торкніться`, `Dotknij`), one action per step. A control is named in `**bold**` exactly as the app string of that language shows it; when the app string changes, the guide changes with it. |
| Legal texts and consent lines | Precise and formal; the meaning is never rewritten, shortened or softened. Document names follow the glossary. |

## Grammar patterns

| Element | English | Ukrainian | Polish | Russian |
|---|---|---|---|---|
| Action button | imperative (`Save`) | perfective infinitive (`Зберегти`) | perfective imperative (`Zapisz`) | perfective infinitive (`Сохранить`); dialog dismiss is `Отмена` |
| Switch or setting for ongoing behaviour | `Send crash reports` | imperfective infinitive (`Надсилати звіти про збої`) | imperfective imperative (`Wysyłaj raporty o awariach`) | imperfective infinitive (`Отправлять отчёты о сбоях`) |
| Screen/section title | noun phrase (`Work hours`) | noun phrase (`Робочі години`) | noun phrase (`Godziny pracy`) | noun phrase (`Рабочие часы`) |
| Title or hint that asks the user to act | `Choose a time.` | imperative, `ви` form (`Оберіть час.`) | imperative (`Wybierz godzinę.`) | imperative, `вы` form (`Выберите время.`) |
| Field label | `Service group` | noun (`Група послуг`) | noun (`Grupa usług`) | noun (`Группа услуг`) |
| Start and end fields of a range (dates, times) | `From` / `To` | noun, never a bare preposition (`Початок` / `Кінець`) | preposition (`Od` / `Do`) | noun, never a bare preposition (`Начало` / `Конец`) |
| Picker field placeholder | `Select client` | imperative (`Виберіть клієнта`) | imperative (`Wybierz klienta`) | imperative (`Выберите клиента`) |
| Optional field | `(optional)` | `(необовʼязково)` | `(opcjonalnie)` | `(необязательно)` |
| Confirmation question | `Withdraw request?` | infinitive (`Відкликати запит?`) | infinitive (`Wycofać prośbę?`) | infinitive (`Отозвать запрос?`) |
| Result of an action | `Request sent.` | `-но/-то` form (`Запит надіслано.`) | participle or `-no/-to` form (`Prośba wysłana.`, `Zapisano`) | short participle (`Запрос отправлен.`) |
| Failed action | `Couldn’t refresh` | `Не вдалося оновити` | `Nie udało się odświeżyć` | `Не удалось обновить` |
| Empty list | `No pending requests` | `Немає…` or topic first (`Вихідних не заплановано`) | `Brak` + genitive (`Brak oczekujących próśb`) | `Нет…` or topic first (`Список пуст`) |
| No permission | `You don’t have permission to view…` | `У вас немає дозволу на перегляд…` | `Nie masz uprawnień do przeglądania…` | `У вас нет разрешения на просмотр…` |
| Loading | `Saving…` | `Зберігаємо…` | `Zapisywanie…` | `Сохраняем…` |
| Status of an appointment (business app) | `Cancelled` | impersonal (`Скасовано`) | agrees with `wizyta`, feminine (`Anulowana`) | agrees with `запись`, feminine (`Отменена`) |
| Status shared by a request and a booking (client app) | `Confirmed` | impersonal (`Підтверджено`) | feminine, as both `prośba` and `rezerwacja` are (`Potwierdzona`) | neuter, as `запрос` and `запись` differ (`Подтверждено`) |

A label that describes a noun agrees with that noun; when one label serves nouns of different genders, use the impersonal or neuter form, as the last row does.

## Placeholders

A placeholder is a word the translator cannot inflect. Build the sentence so that the inserted text is correct **as it is**.

- **Know what the code inserts.** Open the ViewModel that formats the string: a person's name, a business name, a service, a date (`12 березня`), a time (`10:00`), a count, a price. The rules below depend on it.
- **A name stays in the nominative.** A person's or business's name cannot take a case, so it must not follow a preposition or a verb that demands one: `Від %s` renders as `Від Студія Ліна`, `Od %s` as `Od Studio Lina`. In order of preference:
  1. make the name the subject of a present or future verb: `%s підтвердить запит.`, `%s potwierdzi prośbę.`, `%s подтвердит запрос.`;
  2. set it off with a colon or a dash: `Продовжити: %s`, `Dalej: %s`, `%s: w tym dniu zamknięte.`;
  3. hang the case, and the gender of a past-tense verb, on a generic noun before it: `Ви приєдналися до бізнесу «%s».`, `W firmie %s zmieniły się usługi…`, `Бизнес «%s» отклонил этот запрос.`
- **A name as the subject must not need a gender.** The past tense and adjectives agree in gender in all three languages (`%s підтвердив/підтвердила`, `potwierdził/potwierdziła`, `подтвердил/подтвердила`). Use the present or future tense, or an impersonal sentence: `%s has confirmed your booking.` → `Запис підтверджено — %s чекає на вас.`, `Rezerwacja potwierdzona — %s czeka na Ciebie.`
- **Do not address by a placeholder.** Ukrainian needs the vocative (`Анно`, `Тарасе`), and Polish prefers it in careful text; a placeholder gives the nominative. Write sentences that do not call the user by name.
- **No preposition whose form depends on the next sound right before a placeholder**, unless the inserted text is known: Ukrainian `у`/`в`, `з`/`із`/`зі`, `о`/`об` (`о 10:00` but `об 11:00`); Polish `w`/`we`, `z`/`ze` (`we wtorek`); Russian `в`/`во`, `с`/`со`, `к`/`ко`, `о`/`об` (`во вторник`). For a time or a weekday use a separator or a label instead: `%1$s, %2$s`, `%1$s · %2$s`, `Час: %s`.
- **Dates.** A formatted date with a day number (`12 березня`, `12 marca`, `12 марта`) is already in the genitive, so it fits bare or after `з`, `до`, `після`, `od`, `do`, `po`, `с`, `до`, `после`: `буде видалено %s`, `Obowiązuje od %s`. A weekday or month name alone does not; keep it out of such phrases.
- **Numbers and plurals.** A phrase that must name what it counts (`3 days`, the length of a day off; the booking totals; the subtotal of a new appointment) is a plural resource: `plurals.xml` beside `strings.xml`, with `one`, `few`, `many` and `other` in Ukrainian, Polish and Russian, formatted with `FeatureRes.plurals.key.format(count, count)`. Polish counts men with the genitive and a singular verb (`2 pracowników nie pracuje`). In an ordinary `<string>` a number must never need its noun to agree with it (Ukrainian and Russian: `1 послуга`, `2 послуги`, `5 послуг`, `21 послуга`; Polish: `1 usługa`, `2 usługi`, `5 usług`, `22 usługi`). Put the number after a colon or use a unit abbreviation:
  - `Imported: %d` → `Імпортовано: %d`, `Zaimportowano: %d`, `Импортировано: %d`
  - `Services: %d` → `Послуг: %d`, `Usługi: %d`, `Услуг: %d`
  - Durations: `%1$d хв`, `%1$d год` (uk), `%1$d min`, `%1$d godz.` (pl), `%1$d мин`, `%1$d ч` (ru)

  Never write `%d послуги` or `%d usługi`: it is wrong for most numbers. A number written into the string itself is declined normally: `За 2 години`, `За 48 годин`, `1 godzinę przed`, `48 godzin przed`, `За 2 часа`.
- **Order is free.** Move positional placeholders (`%1$s`, `%2$s`) to where the sentence needs them.
- **One string is one complete phrase.** Never translate a fragment that code glues to another (`Appointment with ` + name): the languages order and inflect the parts differently. Change the code to format a single string.

## Numbers, dates, time, money

- These are formatted in code for the locale. Do not write date or currency formats, decimal separators or currency signs into strings.
- When a sentence must contain a fixed time, use the 24-hour clock: `о 10:00` (uk), `o 10:00` (pl), `в 10:00` (ru); ranges `з 9:00 до 18:00`, `od 9:00 do 18:00`, `с 9:00 до 18:00`.
- Weekdays, months, languages and nationalities are lowercase in Ukrainian, Polish and Russian (`вівторок`, `marzec`, `polski`, `украинский`).
- Write quantities in digits, also below ten: `6-значний код`, `6-cyfrowy kod`, `6-значный код`; `до 3 разів за 90 днів`.

## Typography and format

- Keep every placeholder exactly: `%s`, `%d`, `%1$s`, `%2$d`. Do not translate them, change their numbers or drop them.
- Keep every `\n` line break, and the `**bold**` markers of site texts, around the matching words.
- **Sentence case everywhere.** Only the first word and proper names are capitalised; never Title Case, in English either. Document names capitalise the first word only (`Умови використання`, `Polityka prywatności`); only the English names keep their capitals (`Privacy Policy`).
- **End punctuation mirrors the English string**: a final period where the English has one, none where it has none. Punctuation inside the sentence follows the target language, not the English:
  - a comma before every subordinate clause (`що`, `щоб`, `коли`, `якщо`, `який`; `że`, `aby`, `gdy`, `jeśli`, `który`; `что`, `чтобы`, `когда`, `если`, `который`), which English often omits;
  - introductory words set off by commas (`Схоже, ви не в мережі`, `Похоже, вы не в сети`), but no comma after an opening adverbial (`After that, …` → `Після цього тут зʼявляться…`);
  - no comma before a single `і`/`та`, `i`/`oraz`/`lub`, `и`/`или`; no serial comma.
- Quotes: `«…»` in Ukrainian and Russian, `„…”` in Polish, `“…”` in English. A control named inside an app message goes in quotes (`Торкніться там «Підтвердити»`, `Dotknij tam „Potwierdź”`); in site guides it goes in `**bold**` without quotes.
- Ukrainian apostrophe: `ʼ` (U+02BC), as in `імʼя`, `обʼєкт`, `пʼять`. Never `'` or `\'`.
- English apostrophe: `’` (`can’t`), not a straight `'`.
- Ellipsis is one character `…`, never three dots. Loading texts end with it: `Зберігаємо…`, `Zapisywanie…`.
- Dashes: an em dash with spaces ` — ` between parts of a sentence in every language, also where Ukrainian and Russian drop "is" (`BookkMe — застосунок для…`); an en dash for ranges (`12–120`, `%1$s – %2$s`); a hyphen only inside words. The separator ` · ` and the signs `×`, `−`, `+` stay as in the English.
- Abbreviations: `ел. пошта` (uk), `эл. почта` (ru), `e-mail` / `adres e-mail` (pl). Units have no period except Polish `godz.`: `хв`, `год`, `min`, `мин`, `ч`.
- Do not insert non-breaking spaces, soft hyphens or other invisible characters; wrapping is the layout's job.
- XML: escape `&` as `&amp;` and `<` as `&lt;`. Copy values that are not language-dependent (ids, sample numbers, coordinates, URLs) unchanged; sample people and businesses in site mock-ups get local names (`Анна Коваль`, `Anna Kowalska`).
- Length: a button or tab label may be at most about 30% longer than the English one. When it would be longer, choose a shorter synonym or drop a word the screen already implies; never abbreviate a verb.

## English source

English is what every other language is translated from, so a weak source multiplies. The same voice applies: plain, short, sentence case, `’` and `…`.

- Contractions (`can’t`, `you’ll`, `doesn’t`); `Couldn’t …` for a failed action.
- `tap`, never `click` or `press`, in the apps; `OK`, `email`, `cancelled`; `sign in` (verb), `sign-in` (noun), `log out`.
- No `please` unless BookkMe failed and asks for patience; no `Oops`; no `successfully`.
- A space before an opening bracket: `Note (optional)`.
- Name the thing the same way on every screen, with the English column of the glossary.
- **Site landing headings** end with a period only when they are a slogan, a line where the site makes a claim: the hero headline, `Statement` bands (both halves together), `TelegramSection` and `SplitIntro` titles, opinion headings and the `ClosingBand` title (`Your clients book without an app.`, `Leaving is easy.`, `Your business isn’t our hostage.`). Every other heading is a label with no period: `SectionIntro` titles, card, step, feature, promise and diagram titles, Contact headings, page titles, nav and buttons (`How booking works`, `Private by design`, `No tracking`). A heading that is a question ends with `?` wherever it sits. Descriptions and subtitles are full sentences and end with a period. The translations follow through **End punctuation mirrors the English string**.
- Write strings that survive translation: no fragments to concatenate, no number glued to a noun that must agree with it (`Services: %d`, not `%d services`, in new strings), no name placeholder after `with`/`from`/`to` when a sentence with the name as subject works as well.

## Language-specific rules

### Ukrainian

Write modern standard Ukrainian under the 2019 orthography, not a translation of Russian.

**Euphony** is what makes Ukrainian sound Ukrainian; check every `у`/`в`, `і`/`й`, `з`/`із`/`зі`:

| Choice | Rule | Examples |
|---|---|---|
| `у` | between consonants; at the start of a sentence or after a pause before a consonant; always before `в`, `ф` and clusters such as `св`, `тв`, `хв`, `льв` | `запис у бізнесі`, `У списку`, `у вівторок`, `у своєму`, `у хвилинах` |
| `в` | between vowels; after a vowel before a consonant; at the start before a vowel | `записи в бізнесі`, `просто в Telegram`, `В історії` |
| `і` | between consonants; at the start of a sentence; before `й`, `є`, `ї`, `ю`, `я` | `час і дата`, `запит і його статус` |
| `й` | between vowels; after a vowel before a consonant | `дату й час`, `Поверніться й оберіть` |
| `та` | to avoid a second `і`/`й` in the same series | `Умови використання і Договір… та Політику…` |
| `з` | before a vowel; after a vowel before a single consonant | `з облікового запису`, `посилання з бота` |
| `із` | between consonants, and next to `з`, `с`, `ц`, `ч`, `ш`, `щ` | `із чату`, `обліковий запис із такою поштою` |
| `зі` | before a cluster that starts with `з`, `с`, `ш`, `щ`, and in `зі мною` | `зі списку`, `зі своїм` |

The same alternation runs through words: `увійти` / `ввійти`, `учора` / `вчора`, `увімкнути` / `ввімкнути` (`Ви вже ввійшли`, but `Увійти`).

**Always `вже`, not `уже`**, in every position, also between consonants and at the start of a sentence: `Цей час вже зайнятий`, `Вже підтверджено`. This is a choice of voice that overrides the euphony table. The only exception is right after a word that ends in `в` or `б`, where `вже` is hard to say: `Решту кроків уже виконано`.

**Sentence patterns**

- Results use `-но/-то` with the object in the accusative and without `було`: `Запит надіслано`, `Послугу видалено`, `Доступ призупинено`; not `Запит був надісланий`, `Послуга видалена`.
- No passive with `-ся` when someone does the action: `Записи завершуються автоматично` is fine (they end by themselves), but `Запит розглядається власником` → `Власник розглядає запит`.
- No active participles in `-учий/-ючий`, `-ачий/-ячий`: `існуючий` → `наявний`, `чинний`; `діючий` → `чинний`; `очікуючий запит` → `запит, що очікує`; `бажаючі` → `охочі`.
- Impersonal `можна`, `не можна`, `треба`, `варто` before `ви можете`, `ви повинні`, `вам необхідно`.
- Natural connectors: `щойно` (as soon as), `тож` (so), `доки` / `поки` (until, while), `наразі` / `зараз` (now), `будь-коли` (any time), `за потреби` (if needed), `на жаль` (unfortunately).
- Verb government: `записатися до` (майстра, спеціаліста) / `на` (послугу, вівторок, 10:00); `чекати на` відповідь; `дякуємо вам`; `звернутися до` підтримки; `надіслати на` ел. пошту; `за посиланням`, `за адресою`, `за бажанням`; `протягом` години; `згідно з` правилами; `відповідно до` налаштувань.
- `запис` is an appointment and `обліковий запис` is an account: always write the account in full, and keep the two out of one clause when the sentence can be split.
- `вибрати` is the default verb for picking an item (business app, guides); the client booking flow says `обрати`. Keep one verb within a screen. Send is `надіслати`, never `відправити`.

**Russisms and calques to avoid**

| Avoid | Write |
|---|---|
| являється | є |
| даний (запис, момент) | цей; зараз, наразі |
| на протязі | протягом |
| слідуючий, наступні (дії:) | наступний; такі |
| співпадає | збігається |
| приймати участь | брати участь |
| прийняти рішення | ухвалити рішення |
| вибачаємось | перепрошуємо, вибачте |
| відміна, відмінити (запис) | скасування, скасувати |
| в залежності від | залежно від |
| у якості | як |
| так як | оскільки, бо |
| при вході, при необхідності | під час входу, за потреби |
| по телефону, по пошті, по бажанню | телефоном, ел. поштою, за бажанням |
| по замовчуванню | типово, за замовчуванням |
| вірний, невірний (код) | правильний, неправильний |
| любий | будь-який |
| поступати (сповіщення поступають) | надходити |
| рахувати (вважати) | вважати |
| включити, виключити (функцію) | увімкнути, вимкнути |
| міроприємство | захід |
| приміняти | застосовувати |
| згідно (без «з») | згідно з |
| заявка (на запис) | запит |
| акаунт | обліковий запис |
| додаток (app) | застосунок |
| мініпрограма, міні-застосунок | мінізастосунок |

Words with `міні-`, `максі-`, `мікро-`, `онлайн-` follow the orthography: `мінізастосунок` in one word, `онлайн-запис` with a hyphen.

### Polish

- **Aspect and mood.** Buttons are perfective imperatives (`Zapisz`, `Wyślij`, `Dodaj`, `Usuń`, `Wybierz`, `Przełóż`); switches for ongoing behaviour are imperfective (`Wysyłaj`, `Przypominaj`, `Zatwierdzaj`). Reflexive verbs keep `się`: `Zaloguj się`, `Wyloguj się`.
- **Impersonal results**: `Zapisano`, `Wysłano`, `Nie wybrano usług`, `Nie znaleziono`; or noun + participle: `Prośba wysłana`, `Ustawienia zaktualizowane`.
- **Absence is `Brak` + genitive** (`Brak wizyt w tym dniu`, `Brak oczekujących próśb`); negation takes the genitive too (`Nie masz uprawnień`, `Nie można usunąć konta`, `nie ma wolnych terminów`).
- **`liczba` for what can be counted, `ilość` for what cannot**: `liczba usług`, `Zwiększ liczbę`.
- **Time words.** A time of day is `godzina` (`Wybierz godzinę`, `o tej godzinie`), a free time to book is `termin`, a length is `czas trwania`. Never `czas` for a clock time.
- **Booking verbs.** A client `rezerwuje` a visit or `umawia się` / `zapisuje się do` a person: `Do kogo się zapisać?`, `Umów wizytę`. A person is never the object of `zarezerwować`.
- **Brand names decline when Polish speech declines them** (`w Telegramie`, `na Instagramie`, `z Telegrama`) and stay bare after a noun (`konto Google`, `bot BookkMe`). `BookkMe` is never declined (`w BookkMe`). Avoid apostrophe endings (`iPhone’a`): rephrase.
- **Prepositions before clusters**: `we wtorek`, `we wrześniu`, `ze specjalistą`, `ze swojego konta`.
- **Write `tę`** in the accusative (`tę wizytę`, `tę prośbę`), not `tą`.
- **Anglicisms** only where Polish apps use them (`link`, `e-mail`, `PIN`, `online`, `czat`, `bot`). Otherwise Polish words: `wtyczka` (plugin), `ustawienia`, `powiadomienia`, `przypomnienia`, `karta` (tab), `przełącznik` (switch).
- Cancelling a dialog or an operation is `Anuluj`; a cancelled appointment or booking is `anulowana`.
- `Prośba` is a booking request (feminine: `Prośba wysłana`, `Brak oczekujących próśb`).

| Avoid | Write |
|---|---|
| Ty możesz, Ty masz | Możesz, Masz |
| posiadać (konto, uprawnienia) | mieć |
| ilość (usług, wizyt) | liczba |
| w przypadku gdy, w sytuacji gdy | gdy, jeśli |
| w celu, celem (+ rzeczownik) | aby (+ bezokolicznik) |
| dokonać rezerwacji, dokonać zmiany | zarezerwować, zmienić |
| w dniu dzisiejszym, na ten moment | dzisiaj, teraz |
| iż; bądź (lub) | że; lub |
| dedykowany (dla) | przeznaczony dla, dla |
| wspierać (funkcję, format) | obsługiwać |
| kliknij tutaj | dotknij (+ co) or name the control |
| Proszę czekać | Wczytywanie… |
| email, mail | e-mail |
| zarezerwować specjalistę | zapisać się do specjalisty |
| mini aplikacja | miniaplikacja |

### Russian

- **Always write `ё`**: `ещё`, `придёт`, `отменён`, `всё`, `отчёты`.
- **No office style** (канцелярит): `осуществить`, `произвести`, `является`, `данный`, `в случае если`, `необходимо`, `в настоящее время` → `сделать` or the plain verb, `это`, `этот`, `если`, `нужно`, `сейчас`. `Произошла ошибка при сохранении` → `Не удалось сохранить`.
- **Results are short participles** that agree with their noun: `Запрос отправлен`, `Запись отменена`, `Настройки обновлены`; bare results are neuter: `Сохранено`, `Готово`.
- **Impersonal `можно` / `нельзя` / `нужно`** before `вы можете` / `вы не можете` / `вам необходимо`: `Отозвать её уже нельзя`.
- **Prepositions before clusters**: `во вторник`, `во вкладке`, `со специалистом`, `со своего аккаунта`, `ко всем`, `об отмене`.
- **Booking verbs**: `записаться к` (мастеру, специалисту) / `на` (услугу, время); `запись` is the appointment, never `бронь` or `слот`.
- **Gestures**: `нажмите` (tap), `нажмите и удерживайте` (press and hold), `смахните` (swipe), `потяните вниз` (pull down). Never `тапните`, `свайпните`, `кликните`.
- **Anglicisms** only when they are the everyday word (`аккаунт`, `онлайн`, `чат`, `бот`); not `логин` for signing in (`вход`, `войти`), not `апдейт`, `слот`, `дедлайн`.
- `аккаунт` (two `к`), `эл. почта`, `сотрудник` (not `работник`).
- `Отмена` only as the label of the button that dismisses a dialog; `Отменить` as an action (`Отменить запись`).
- `Вы уверены, что хотите…?` and `Вы действительно хотите…?` → the bare question: `Отменить запись?`

## Glossary

Use these terms everywhere: app screens, notifications, the site and its guides. When a term in the files differs from this table, the table wins; fix the old string when you touch its file.

| English | Ukrainian | Polish | Russian | Notes |
|---|---|---|---|---|
| BookkMe | BookkMe | BookkMe | BookkMe | Product name. Never translated, never `Bookk` |
| business | бізнес | firma | бизнес | The company using BookkMe |
| business owner, owner | власник бізнесу, власник | właściciel firmy, właściciel | владелец бизнеса, владелец | |
| appointment | запис | wizyta | запись | Business side |
| booking | запис | rezerwacja | запись | Client side; the client's list tab is `Записи` / `Rezerwacje` / `Записи` |
| book (verb) | записатися | zarezerwować, umówić się | записаться | `Book something else` → `Записатися на щось інше`, `Zarezerwuj coś innego` |
| booking request, request | запит (на запис) | prośba (o rezerwację) | запрос (на запись) | Never `заявка` (uk/ru) or `zapytanie` (pl) |
| time is taken (request) | час зайнято | termin zajęty | время занято | A pending request whose time an appointment already holds: `Час зайнято: 14:00–15:00`, `Termin zajęty: 14:00–15:00`. Never `накладка` or `конфлікт`/`konflikt`; for appointments see double booking |
| too close (request, appointment) | надто близько | za blisko | слишком близко | Less time between them than the break: `Надто близько: зайнято до 15:00`, `Za blisko: zajęte do 15:00` |
| pending request | запит, що очікує | oczekująca prośba | ожидающий запрос | |
| booking rules | правила бронювання | zasady rezerwacji | правила бронирования | The settings of online booking as a whole, e.g. the **Set booking rules** guide |
| booking link | посилання для запису | link do rezerwacji | ссылка для записи | The link clients open to book |
| booking reference | номер запису | numer rezerwacji | номер записи | The seven-digit number of a booking or request (`482 9137`), quoted on the phone; never `код`/`kod`, `референс` |
| online booking | онлайн-запис | rezerwacje online | онлайн-запись | |
| ahead (how far clients can book) | наперед | naprzód | вперёд | `Booking window` picker: `На 2 місяці наперед`, `Do 2 miesięcy naprzód`, `На 2 месяца вперёд` |
| booking window (how far ahead clients can book) | період запису | okres rezerwacji | период записи | Appointment settings field label |
| minimum notice (how long before the start clients can still book) | час до запису | wyprzedzenie | время до записи | Appointment settings field label, kept short to fit beside its value; the footer says it is a minimum. No minimum is `Без обмежень`, `Bez ograniczeń`, `Без ограничений`. The client reads it as `Записуйтеся щонайменше за 2 години до початку`, `Rezerwuj co najmniej 2 godziny przed wizytą`, `Записывайтесь не менее чем за 2 часа до начала` |
| pause / resume (online booking) | призупинити / відновити | wstrzymać / wznowić | приостановить / возобновить | `Pause online booking` setting and Home's `Resume`; the state is `призупинено` / `wstrzymane` / `приостановлена` |
| booked (services, price) | заброньовані | zarezerwowane, z rezerwacji | забронированные | |
| visit | візит | wizyta | визит | Client side: `This visit is over` |
| business link | посилання на бізнес | link do firmy | ссылка на бизнес | Dashboard item |
| logo | логотип | logo | логотип | The business’s square picture in Business settings |
| Navigate (to the business) | прокласти маршрут | wyznacz trasę | проложить маршрут | Button that opens the business in a maps app; never `навігація`/`nawiguj` |
| coordinates | координати | współrzędne | координаты | Latitude and longitude of the business, which open in a maps app |
| deposit | передоплата | zaliczka | предоплата | Money a client pays in advance to hold a booking, in a business’s rules |
| refund | повернення коштів | zwrot | возврат денег | Money given back to a client, in a business’s rules |
| Instagram bio | шапка профілю | bio | шапка профиля | Where a business puts its booking link: `в шапці профілю в Instagram`, `w bio na Instagramie` |
| client | клієнт | klient | клиент | |
| suspend (a client) | заблокувати | zablokować | заблокировать | Switch on the client’s details that stops them booking online; never `призупинити`/`zawiesić`/`приостановить`, which are for an employee’s access. The client app’s message doesn’t mention it |
| employee | працівник | pracownik | сотрудник | Business side |
| specialist | спеціаліст | specjalista | специалист | The same person as seen by a client while booking |
| service | послуга | usługa | услуга | |
| service group | група послуг | grupa usług | группа услуг | |
| staff only (service) | лише для працівників | tylko dla pracowników | только для сотрудников | A service hidden from clients: only employees can book it. Matches `Only staff can book it` |
| plugin | плагін | wtyczka | плагин | |
| permissions | права доступу | uprawnienia | права доступа | |
| invitation, invitation code | запрошення, код запрошення | zaproszenie, kod zaproszenia | приглашение, код приглашения | |
| work hours | робочі години | godziny pracy | рабочие часы | |
| business hours, business weekly hours | години роботи бізнесу | godziny pracy firmy | часы работы бизнеса | The business's weekly hours. An employee or a schedule that follows them `використовує` / `korzysta z` / `использует` them |
| business schedule (employee setting) | розклад бізнесу | grafik firmy | расписание бизнеса | Edit employee picker of what the employee takes from the business, labelled `Schedule` → `Розклад`, `Grafik`, `Расписание`; each option explains below its name which work hours, days off and days with different hours are the employee’s own (`власні`, `własne`, `свои`) and which are as the business’s (`як у бізнесу`, `takie jak w firmie`, `как у бизнеса`): `Own schedule` → `Власний розклад`, `Własny grafik`, `Своё расписание`; `Business weekly hours` → the row above; `Whole business schedule` → `Увесь розклад бізнесу`, `Cały grafik firmy`, `Всё расписание бизнеса` |
| schedule | розклад | grafik | расписание | |
| day off, days off | вихідний, вихідні | dzień wolny, dni wolne | выходной, выходные | |
| days with different hours | дні з іншими годинами | dni z innymi godzinami | дни с другими часами | Hours set for one date that replace the usual ones: open a closed day or change a working day's hours; closing a day is a day off. Section title in the plural, editor title in the singular: `Day with different hours`, `День з іншими годинами`, `Dzień z innymi godzinami`, `День с другими часами`; the add button `Add day`, `Додати день`, `Dodaj dzień`, `Добавить день`. In a sentence about the hours themselves: `different hours`, `інші години`, `inne godziny`, `другие часы`. Never `special hours` / `особливі години` / `godziny specjalne` / `особые часы`, which sound like a literal translation, and never `додатковий робочий день` / `dodatkowy dzień pracy` / `дополнительный рабочий день`, which leave out the change of hours |
| closed (business on a day) | не працює | zamknięta | не работает | `The business is closed on this day` → `Цього дня бізнес не працює`, `W tym dniu firma jest zamknięta`, `В этот день бизнес не работает` |
| break | перерва | przerwa | перерыв | |
| free time (slot) | вільний час | wolny termin | свободное время | Not `віконце`/`слот` |
| double booking | записи, що накладаються | nakładające się wizyty | пересекающиеся записи | Two appointments at the same time. Say it with the verb: `No double bookings` → `Записи не накладаються`, `Bez nakładających się wizyt`, `Записи не пересекаются`. Not `накладка`, and not `подвійний запис` / `двойная запись` (a bookkeeping term) |
| time (of day) | час | godzina | время | Polish never `czas` for a clock time |
| duration | тривалість | czas trwania | длительность | |
| price | ціна | cena | цена | |
| subtotal, total | проміжний підсумок, разом | suma częściowa, razem | промежуточный итог, итого | |
| upcoming, past | майбутні, минулі | nadchodzące, minione | предстоящие, прошедшие | |
| history | історія | historia | история | |
| analytics | аналітика | analityka | аналитика | Business app screens with revenue, appointment and client figures |
| revenue | дохід | przychód | выручка | Analytics: completed appointments at their final price. Ukrainian never `виручка`; masculine, so `Найбільший дохід`, `частка доходу`, `в їхньому доході` |
| period (analytics) | період | okres | период | Week, month or custom range the figures cover |
| custom (period) | власний | własny | свой | Segment label; the picker title is `Власний період`, `Własny okres`, `Свой период` |
| returning visit | повторний візит | powtórna wizyta | повторный визит | Analytics: a completed visit of a client who came before |
| lost (client) | втрачений | utracony | потерянный | Analytics: no completed visit for 90 days and nothing booked; plural `втрачені`, `utraceni`, `потерянные` |
| active (client) | активний | aktywny | активный | Analytics: a completed visit in the 90 days up to the period end; plural `активні`, `aktywni`, `активные` |
| won back (client) | повернений | odzyskany | возвращённый | Analytics: came back after more than 90 days without a visit; plural `повернені`, `odzyskani`, `возвращённые` |
| churn rate | відтік | odpływ klientów | отток | Analytics: lost clients ÷ active clients at the period start |
| reschedule | перенести | przełożyć | перенести | |
| complete (appointment) | завершити | zakończyć | завершить | Status: `Завершено`, `Zakończona`, `Завершена` |
| no-show | неявка | nieobecność | неявка | |
| cancel (appointment) | скасувати | anulować | отменить | Status: `Скасовано`, `Anulowana`, `Отменена` |
| scheduled | заплановано | zaplanowana | запланирована | Status |
| unresolved | без результату | nierozstrzygnięta | без результата | Status |
| missed (client side) | пропущено | nieobecność | пропущено | The client's view of a no-show |
| decline (request) | відхилити | odrzucić | отклонить | |
| approve (request) | схвалити | zatwierdzić | одобрить | The owner's answer to a request; `confirm` is every other confirmation |
| withdraw (own request) | відкликати | wycofać | отозвать | |
| confirm | підтвердити | potwierdzić | подтвердить | |
| discard (unsaved changes) | скасувати зміни | odrzucić zmiany | не сохранять изменения | Dialog shown when leaving an edit screen with unsaved changes: title `Скасувати зміни?`, `Odrzucić zmiany?`, `Не сохранять изменения?`; destructive button `Скасувати`, `Odrzuć`, `Не сохранять`; the other button `Продовжити редагування`, `Edytuj dalej`, `Продолжить редактирование`. Ukrainian never `відкинути` (`Відкинути зміни?` reads as a calque) |
| note | нотатка | notatka | заметка | `Note for the business` → `Нотатка для бізнесу`, `Notatka dla firmy` |
| dashboard (tab) | Головна | Pulpit | Главная | |
| settings | налаштування | ustawienia | настройки | |
| account | обліковий запис | konto | аккаунт | |
| demo | демо | demo | демо | Indeclinable: `Спробувати демо`, `Wypróbuj demo`, `Попробовать демо`. Starting one: `запустити демо`, `uruchomić demo`, `запустить демо` |
| demo account | пробний обліковий запис | konto demo | пробный аккаунт | A 14-day account started without signing up; it can't book until upgraded |
| keep the account | зберегти обліковий запис | zachować konto | сохранить аккаунт | Turning a demo account into a full one with a name, an email and a passkey. Never `upgrade`, `оновити`, `ulepszyć`, `обновить`: nothing is bought and nothing changes. The Settings row is `Keep this account` |
| full account | повноцінний обліковий запис | pełne konto | полноценный аккаунт | An account that is not a demo, said only when the two are compared |
| restore access, recovery | відновити доступ, відновлення | odzyskać dostęp, odzyskiwanie | восстановить доступ, восстановление | Getting back into an account without a working passkey, after support opens recovery for that account. Support "opens recovery" is `відкриває доступ до відновлення` / `открывает доступ к восстановлению`, never `відкриває відновлення` / `открывает восстановление` |
| erased (demo data) | видалено | usunięte | удалено | What happens to a demo 7 days after it ends |
| demo business | демо-бізнес | firma demo | демо-бизнес | The sample business of a demo account. Clients see `Demo business` while booking one, because it may not provide its services |
| empty business (demo) | порожній бізнес | pusta firma | пустой бизнес | A demo business without sample services, clients or bookings; the last option of `Kind of business` |
| sign in, sign-in screen | увійти, вхід | zaloguj się, logowanie | войти, вход | |
| Create new account (button on the sign-in screen) | Зареєструватися | Utwórz nowe konto | Создать новый аккаунт | Shares a row with `Trouble signing in?`, so it must fit on one line; `Створити новий обліковий запис` wraps |
| log out | вийти | wyloguj się | выйти | |
| passkey | ключ доступу | klucz dostępu | ключ доступа | |
| verification code | код підтвердження | kod weryfikacyjny | код подтверждения | |
| email | ел. пошта, адреса ел. пошти | e-mail, adres e-mail | эл. почта, адрес эл. почты | |
| phone number | номер телефону | numer telefonu | номер телефона | |
| notifications | сповіщення | powiadomienia | уведомления | |
| reminders | нагадування | przypomnienia | напоминания | |
| push notification | push-сповіщення | powiadomienie push | push-уведомление | |
| crash reports | звіти про збої | raporty o awariach | отчёты о сбоях | |
| support | підтримка | pomoc techniczna | поддержка | |
| team | команда | zespół | команда | |
| session | сеанс | sesja | сеанс | |
| export my data | експорт моїх даних | eksport moich danych | экспорт моих данных | |
| delete account | видалити обліковий запис | usuń konto | удалить аккаунт | |
| Terms of Service | Умови використання | Regulamin | Условия использования | Never `Terms of Use` in English. Decline the name in sentences (`akceptujesz Regulamin`, `przy Regulaminie`); Polish never uses `Warunki korzystania` |
| Privacy Policy | Політика конфіденційності | Polityka prywatności | Политика конфиденциальности | Decline the name in sentences |
| Data Processing Agreement | Договір про обробку даних | Umowa powierzenia przetwarzania danych | Договор об обработке данных | Decline the name in sentences |
| company details | реквізити компанії | dane firmy | реквизиты компании | The company that runs BookkMe, on the site's Contact page: `компанія`, `firma` (as in the legal texts), never `бізнес`, which is a customer's business. The company name, registration number and address are copied from the Contact section of the legal texts of that language |
| open-source licenses | ліцензії відкритого коду | licencje open source | лицензии открытого ПО | The libraries the apps use and their licenses (`/licenses` on the site). US spelling `license` in English. A library is `бібліотека з відкритим кодом`, `biblioteka open source` |
| Mini App | мінізастосунок | miniaplikacja | мини-приложение | Lowercase in sentences. One word in Ukrainian and Polish, a hyphen in Russian |
| browser | браузер | przeglądarka | браузер | Where the booking link opens outside Telegram: `У браузері`, `W przeglądarce` |
| app | застосунок | aplikacja | приложение | |
| tap | торкнутися | dotknąć | нажать | `Торкніться`, `Dotknij` (+ genitive: `Dotknij usługi`), `Нажмите` |
| press and hold | натиснути й утримувати | przytrzymać | нажать и удерживать | |
| swipe | гортати | przesunąć | смахнуть | |
| pull down to refresh | потягнути донизу, щоб оновити | pociągnąć w dół, aby odświeżyć | потянуть вниз, чтобы обновить | |
| turn on, turn off | увімкнути, вимкнути | włączyć, wyłączyć | включить, выключить | |
| tab | вкладка | karta | вкладка | |
| switch | перемикач | przełącznik | переключатель | |
| field | поле | pole | поле | |
| screen | екран | ekran | экран | |

**Never translate:** BookkMe, Telegram, Google, Apple, App Store, Google Play, Instagram, iOS, Android, product and file names, placeholders and URLs. Ukrainian and Russian never decline a name in Latin letters (`у Telegram`, `из Telegram`); Polish declines `Telegram` and `Instagram` only (see **Polish**).

## How an AI agent translates in this repo

1. Read the whole `base/strings.xml` of the module, and the matching `uk`/`pl`/`ru` files, so new texts match the wording already on the neighbouring screens.
2. Find where each new string is shown: the key prefix names the feature and screen, and the screen code shows whether it is a button, title, field, status or message, and how much room it has. For a string with placeholders, read the ViewModel that formats it to learn what each placeholder holds.
3. Check the English first against **English source**; fix it before translating.
4. Translate one language at a time, each from the English and never from another translation: Russian wording carried into Ukrainian is the commonest defect. Write the draft from the meaning (**Sounding native**), then apply the patterns, placeholder rules and glossary.
5. Edit each language as its native reader: read only the translation, without the English, and apply rule 12 of **Sounding native** and that language's section. Then check every string against the **Review checklist** below.
6. Write the strings in the same order and position as in `base/strings.xml` in every sibling file.
7. When a new term appears that the glossary does not have, choose its translations, use them, and add the row to the glossary in the same change. When a string could not be made natural without knowing more (what a placeholder holds, which noun a status describes), say so in the summary instead of guessing.

## Prompt for any AI

Use this prompt to translate with an AI chat outside the repo, or to give a subagent. Replace the parts in `{…}`. The more real context you give in `{CONTEXT}` and `{EXISTING}`, the better the result: existing translations from the same screen are the strongest signal of the style to follow. For the best quality run it once per language.

````text
You are a senior software localizer and UX writer, and a native speaker of {LANGUAGE, e.g. Ukrainian}. You write the {LANGUAGE} interface texts of BookkMe, an app in which small businesses (beauty salons, barbers, studios, tutors) manage appointments, employees, services and clients, and their clients book visits in a web app and a Telegram Mini App.

Your goal is a text that a native speaker would never suspect of being translated: the words a well-made {LANGUAGE} app and a person at a salon's front desk would really use. A translation that is accurate but keeps English word order, English politeness or English noun chains is a failure.

Translate the English strings below into {LANGUAGE} ({CODE, e.g. uk}).

<context>
{CONTEXT: for each string, where it appears and what it does, e.g. "button on the appointment screen that moves the appointment to another time", "error shown under the email field", "screen title"; who reads it: a business owner/employee or a client; and what each placeholder holds, e.g. "%s is the business name", "%1$s is a date like 12 March, %2$s a time like 10:00"}
</context>

<existing_translations>
{EXISTING: 10–30 already translated strings from the same module or screen, in the same XML format, English and {LANGUAGE}}
</existing_translations>

<rules>
{Paste the sections "Sounding native", "Voice", "Grammar patterns", "Placeholders", "Numbers, dates, time, money" and "Typography and format" of docs/translations.md, and the "Language-specific rules" subsection of {LANGUAGE}}
</rules>

<glossary>
{Paste the "Glossary" table and the "Never translate" line of docs/translations.md}
</glossary>

<strings>
{The English strings as <string name="…">…</string> lines from base/strings.xml}
</strings>

Work in three passes and show only the result of the last one.

Pass 1, meaning. For each string decide what it does on screen and what a native speaker would say there. Write that sentence from scratch in {LANGUAGE}; do not convert the English sentence word by word. Use the glossary terms exactly and follow the wording and style of <existing_translations>.

Pass 2, native editor. Put the English aside and read only your {LANGUAGE} text, as its reader on that screen. Rewrite every string where:
- you can guess the English sentence behind it (word order, "your", "please", "successfully", "you can", "are you sure you want to");
- a verb was turned into a chain of nouns, or office style crept in;
- the new information is not at the end of the sentence;
- a name placeholder stands where it would need a case ending, a gendered verb or the vocative, or a number placeholder stands next to a noun that must agree with it;
- a shorter, more ordinary way to say it exists.

Pass 3, mechanics. Check every string: all placeholders (%s, %d, %1$s…), \n and **bold** kept; final punctuation as in the English; typographic quotes, apostrophes and the one-character ellipsis; commas before subordinate clauses; button labels not much longer than the English; the language-specific rules (Ukrainian: euphony of у/в, і/й, з/із/зі and no russisms; Polish: capitalised Ty forms, no gendered past forms for the user, correct aspect; Russian: ё and no office style); nothing added or left out.

Answer with one XML block containing exactly the same keys in the same order, and nothing inside the block except <string> lines. After the block, list any string whose meaning was ambiguous, whose placeholder content you had to assume, or whose English source you would change to make a natural translation possible, with the question you would ask; write "None" when there are none.
````

## Review checklist

- [ ] Every key of `base` exists in each sibling, in the same order, and no extra keys.
- [ ] Placeholders, `\n` and `**bold**` markers match the English string; final punctuation matches too.
- [ ] Glossary terms used; no term translated two ways in one change.
- [ ] Read without the English: no sentence gives away its English original (word order, `your`, `please`, `you can`, `are you sure`, noun chains).
- [ ] Buttons, switches, titles, results, errors and empty lists follow **Grammar patterns**, including the verb aspect.
- [ ] No name placeholder after a preposition, as the object of a verb, with a gendered verb or as a form of address; no time or weekday placeholder right after `о`/`у`/`в`/`з`, `w`/`z`, `в`/`с`/`к`/`о`.
- [ ] No noun that has to agree with a `%d`.
- [ ] Quotes `«…»` / `„…”`, Ukrainian `ʼ`, `…` as one character, sentence case, commas before subordinate clauses.
- [ ] Polish: `Ty` forms capitalised, no `-łeś/-łaś` for the user, `Brak` + genitive, `liczba` not `ilość`. Ukrainian/Russian: lowercase `ви`/`вы` mid-sentence.
- [ ] Ukrainian read once only for euphony (`у`/`в`, `і`/`й`, `з`/`із`/`зі`) and once only for russisms and calques. Russian read once for `ё` and office style.
- [ ] Each language translated from the English, not from another translation.
- [ ] Buttons and tabs fit (about +30% of the English length at most).
- [ ] Site guides that quote this string updated in `base`, `uk` and `pl` (see **Keep the site guides current** in `AGENTS.md`).
