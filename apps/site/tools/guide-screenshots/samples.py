from dataclasses import dataclass


@dataclass(frozen=True)
class Service:
    group: str
    name: str
    minutes: int
    price: int


@dataclass(frozen=True)
class Sample:
    business: str
    link: str
    second_business: str
    first_business: str
    currency: str
    owner: tuple
    team: list
    clients: list
    booking_clients: list
    newcomer: tuple
    starter: tuple
    contacts: list
    services: list


SAMPLES = {
    "en": Sample(
        business="Juniper Row",
        link="juniper-row",
        second_business="Quay Street Studio",
        first_business="Fern & Oak",
        currency="EUR",
        owner=("Hannah", "Whitlock", "Hair stylist"),
        team=[
            ("Jude", "Ellery", "Barber"), ("Priya", "Raman", "Nail technician"), ("Naomi", "Clarke", "Colorist"),
            ("Callum", "Reeve", "Massage therapist"), ("Freya", "Holt", "Makeup artist"), ("Imogen", "Vance", "Brow artist"),
        ],
        clients=[
            ("Beth", "Harlow"), ("Marcus", "Tate"), ("Leila", "Osman"), ("Dominic", "Shaw"), ("Phoebe", "Marsh"),
            ("Nathan", "Cole"), ("Rosalind", "Peck"), ("Theo", "Ashworth"), ("Aoife", "Brennan"), ("Isaac", "Byrne"),
        ],
        booking_clients=[("Martha", "Quinn"), ("Gareth", "Linley"), ("Simone", "Archer")],
        newcomer=("Esther", "Lowe"),
        starter=("Rowan", "Fisk"),
        contacts=[
            ("Adele", "Winter"), ("Conor", "Blake"), ("Edith", "Palmer"), ("Felix", "Dunne"), ("Joanna", "Rudd"),
            ("Malik", "Hassan"), ("Vera", "Stokes"),
        ],
        services=[
            Service("Hair", "Women's haircut", 60, 45), Service("Hair", "Men's haircut", 30, 28),
            Service("Hair", "Coloring", 120, 95), Service("Nails", "Manicure", 60, 38),
            Service("Nails", "Gel polish", 75, 48), Service("Nails", "Pedicure", 60, 50),
        ],
    ),
    "uk": Sample(
        business="Півтон",
        link="pivton",
        second_business="Студія «Дотик»",
        first_business="Майстерня «Пасмо»",
        currency="UAH",
        owner=("Дарина", "Гайова", "Перукарка"),
        team=[
            ("Роман", "Ільчук", "Барбер"), ("Злата", "Кравець", "Майстриня манікюру"), ("Юлія", "Остапчук", "Колористка"),
            ("Гліб", "Сорока", "Масажист"), ("Поліна", "Вербова", "Візажистка"), ("Аліна", "Рибак", "Майстриня брів"),
        ],
        clients=[
            ("Тетяна", "Марчук"), ("Ігор", "Паламар"), ("Соломія", "Дячук"), ("Денис", "Гордієнко"), ("Віра", "Лозинська"),
            ("Назар", "Федорів"), ("Катерина", "Білик"), ("Артем", "Ярош"), ("Людмила", "Стецюк"), ("Богдан", "Климчук"),
        ],
        booking_clients=[("Еліна", "Мороз"), ("Остап", "Гнатюк"), ("Ніна", "Заболотна")],
        newcomer=("Марта", "Скиба"),
        starter=("Лариса", "Онищук"),
        contacts=[
            ("Валерія", "Дубина"), ("Григорій", "Панчук"), ("Євгенія", "Литвин"), ("Кирило", "Савчук"), ("Лідія", "Хоменко"),
            ("Руслан", "Ващенко"), ("Яна", "Коломієць"),
        ],
        services=[
            Service("Волосся", "Жіноча стрижка", 60, 900), Service("Волосся", "Чоловіча стрижка", 30, 600),
            Service("Волосся", "Фарбування", 120, 2600), Service("Нігті", "Манікюр", 60, 650),
            Service("Нігті", "Покриття гель-лаком", 75, 850), Service("Нігті", "Педикюр", 60, 950),
        ],
    ),
    "pl": Sample(
        business="Studio Kosmyk",
        link="studio-kosmyk",
        second_business="Salon Olcha",
        first_business="Pracownia Pasemko",
        currency="PLN",
        owner=("Weronika", "Sobczak", "Fryzjerka"),
        team=[
            ("Kamil", "Urban", "Barber"), ("Natalia", "Górecka", "Stylistka paznokci"), ("Justyna", "Pawlik", "Kolorystka"),
            ("Bartosz", "Sikora", "Masażysta"), ("Oliwia", "Kubiak", "Wizażystka"), ("Helena", "Wrona", "Stylistka brwi"),
        ],
        clients=[
            ("Dorota", "Malec"), ("Igor", "Banaś"), ("Marcelina", "Stępień"), ("Szymon", "Rogala"), ("Iwona", "Pietras"),
            ("Łukasz", "Gajda"), ("Aleksandra", "Bielecka"), ("Hubert", "Cieślak"), ("Grażyna", "Filipek"), ("Dawid", "Olszak"),
        ],
        booking_clients=[("Klara", "Mazurek"), ("Marek", "Wilczyński"), ("Lidia", "Sroka")],
        newcomer=("Beata", "Janik"),
        starter=("Sylwia", "Zawada"),
        contacts=[
            ("Celina", "Bujak"), ("Edyta", "Krawiec"), ("Filip", "Drozd"), ("Jacek", "Lipka"), ("Ludwika", "Maj"),
            ("Norbert", "Wilk"), ("Teresa", "Żak"),
        ],
        services=[
            Service("Włosy", "Strzyżenie damskie", 60, 140), Service("Włosy", "Strzyżenie męskie", 30, 80),
            Service("Włosy", "Koloryzacja", 120, 320), Service("Paznokcie", "Manicure", 60, 110),
            Service("Paznokcie", "Manicure hybrydowy", 75, 150), Service("Paznokcie", "Pedicure", 60, 160),
        ],
    ),
}
