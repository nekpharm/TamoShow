package com.example.data

import com.example.R
import com.example.model.EventMoment
import com.example.model.EventStatus
import com.example.model.FightCardItem
import com.example.model.MatchStat
import com.example.model.MomentType
import com.example.model.Side
import com.example.model.SportCategory
import com.example.model.SportEvent

object SportsCatalog {

    val events: List<SportEvent> = listOf(
        SportEvent(
            id = "ucl_bar_bay",
            category = SportCategory.FOOTBALL,
            status = EventStatus.LIVE,
            competition = "Лига чемпионов",
            stage = "1/4 финала · Первый матч",
            dateGroup = "Сегодня",
            startTime = "22:00 МСК",
            venue = "Олимпийский стадион, Барселона",
            homeName = "Барселона",
            homeShort = "БАР",
            homeMeta = "4-3-3 · Хозяева",
            awayName = "Бавария",
            awayShort = "БАВ",
            awayMeta = "4-2-3-1 · Гости",
            scoreOrStatus = "2 : 1",
            homeScore = "2",
            awayScore = "1",
            clockLabel = "67'",
            viewerCount = "142 тыс.",
            isTitleEvent = true,
            weightOrRounds = "90 мин · 2-й тайм",
            coverRes = R.drawable.img_football_hero_1798474927199,
            summaryNote = "Высокий темп с первых минут. Барселона контролирует центр поля и активно нагружает правый фланг.",
            replayOutcome = "2:1",
            moments = listOf(
                EventMoment(
                    id = "m1",
                    timeLabel = "1'",
                    progress = 0.02f,
                    type = MomentType.WHISTLE,
                    title = "Стартовый свисток",
                    description = "Матч начался на заполненной арене в Барселоне.",
                    side = Side.NEUTRAL
                ),
                EventMoment(
                    id = "m2",
                    timeLabel = "14'",
                    progress = 0.21f,
                    type = MomentType.GOAL,
                    title = "ГОЛ · Барселона",
                    description = "Быстрая стеночка в штрафной и точный удар в дальний нижний угол.",
                    side = Side.HOME
                ),
                EventMoment(
                    id = "m3",
                    timeLabel = "29'",
                    progress = 0.42f,
                    type = MomentType.YELLOW_CARD,
                    title = "Предупреждение · Бавария",
                    description = "Срыв перспективной контратаки в центральном круге.",
                    side = Side.AWAY
                ),
                EventMoment(
                    id = "m4",
                    timeLabel = "38'",
                    progress = 0.56f,
                    type = MomentType.GOAL,
                    title = "ГОЛ · Бавария",
                    description = "Подача с углового и мощный удар головой под перекладину.",
                    side = Side.AWAY
                ),
                EventMoment(
                    id = "m5",
                    timeLabel = "58'",
                    progress = 0.84f,
                    type = MomentType.GOAL,
                    title = "ГОЛ · Барселона",
                    description = "Дальний кручёный удар из-за пределов штрафной площади.",
                    side = Side.HOME
                ),
                EventMoment(
                    id = "m6",
                    timeLabel = "64'",
                    progress = 0.94f,
                    type = MomentType.CHANCE,
                    title = "Опасный момент",
                    description = "Вратарь гостей вытаскивает мяч из ближней девятки.",
                    side = Side.HOME
                )
            ),
            stats = listOf(
                MatchStat("Владение мячом", "59%", "41%", 0.59f),
                MatchStat("Удары (в створ)", "14 (6)", "9 (4)", 0.61f),
                MatchStat("Точность передач", "89%", "83%", 0.52f),
                MatchStat("Угловые", "7", "4", 0.64f),
                MatchStat("Фолы", "8", "12", 0.40f)
            )
        ),
        SportEvent(
            id = "ufc_324_main",
            category = SportCategory.MMA,
            status = EventStatus.LIVE,
            competition = "UFC 324",
            stage = "Главный бой вечера",
            dateGroup = "Сегодня",
            startTime = "23:30 МСК",
            venue = "Арена Этихад, Абу-Даби",
            homeName = "Ислам Махачев",
            homeShort = "МАХ",
            homeMeta = "27-1 · Чемпион",
            awayName = "Арман Царукян",
            awayShort = "ЦАР",
            awayMeta = "22-3 · Претендент №1",
            scoreOrStatus = "Раунд 3 из 5",
            homeScore = "Р3",
            awayScore = "03:42",
            clockLabel = "Р3 · 03:42",
            viewerCount = "218 тыс.",
            isTitleEvent = true,
            weightOrRounds = "Лёгкий вес · 5×5 мин",
            coverRes = R.drawable.img_mma_hero_1798474927595,
            summaryNote = "Титульный реванш в лёгком весе. Техничная работа в стойке и постоянная борьба за контроль у сетки.",
            replayOutcome = "Идёт 3-й раунд",
            moments = listOf(
                EventMoment(
                    id = "u1",
                    timeLabel = "Р1 00:00",
                    progress = 0.03f,
                    type = MomentType.WHISTLE,
                    title = "Начало боя",
                    description = "Бойцы встретились в центре октагона, активная разведка ногами.",
                    side = Side.NEUTRAL
                ),
                EventMoment(
                    id = "u2",
                    timeLabel = "Р1 02:18",
                    progress = 0.25f,
                    type = MomentType.TAKEDOWN,
                    title = "Перевод в партер",
                    description = "Чёткий проход в две ноги с выходом на контроль корпуса.",
                    side = Side.HOME
                ),
                EventMoment(
                    id = "u3",
                    timeLabel = "Р1 05:00",
                    progress = 0.41f,
                    type = MomentType.ROUND_END,
                    title = "Конец 1-го раунда",
                    description = "Чемпион забрал концовку за счёт контроля спины.",
                    side = Side.NEUTRAL
                ),
                EventMoment(
                    id = "u4",
                    timeLabel = "Р2 01:44",
                    progress = 0.62f,
                    type = MomentType.STRIKE_SERIES,
                    title = "Серия в стойке",
                    description = "Царукян точно попадает двойкой и добавляет мидл-кик.",
                    side = Side.AWAY
                ),
                EventMoment(
                    id = "u5",
                    timeLabel = "Р2 03:55",
                    progress = 0.78f,
                    type = MomentType.KNOCKDOWN,
                    title = "Тяжёлое попадание",
                    description = "Встречный левый прямой потрясает соперника у клетки.",
                    side = Side.HOME
                ),
                EventMoment(
                    id = "u6",
                    timeLabel = "Р3 01:12",
                    progress = 0.92f,
                    type = MomentType.SUBMISSION,
                    title = "Попытка удушающего",
                    description = "Выход на захват со спины, претендент сумел защититься.",
                    side = Side.HOME
                )
            ),
            stats = listOf(
                MatchStat("Значимые удары", "46", "39", 0.54f),
                MatchStat("Тейкдауны", "3 / 5", "1 / 4", 0.75f),
                MatchStat("Контроль (мин)", "04:18", "01:42", 0.72f),
                MatchStat("Точность ударов", "58%", "51%", 0.53f),
                MatchStat("Попытки приёмов", "2", "0", 1.0f)
            ),
            fightCard = listOf(
                FightCardItem("Главный бой", "Махачев — Царукян 2", "Лёгкий вес · Титул", "ИДЁТ"),
                FightCardItem("Со-главный бой", "Евлоев — Аллен", "Полулёгкий вес", "ЗАВЕРШЁН"),
                FightCardItem("Основной кард", "Павлович — Алмейда", "Тяжёлый вес", "ЗАВЕРШЁН"),
                FightCardItem("Прелимы", "Копылов — Эрнандес", "Средний вес", "ЗАВЕРШЁН")
            )
        ),
        SportEvent(
            id = "box_bivol_beter",
            category = SportCategory.BOXING,
            status = EventStatus.LIVE,
            competition = "Титульный вечер бокса",
            stage = "Абсолютный чемпион мира",
            dateGroup = "Сегодня",
            startTime = "23:00 МСК",
            venue = "Кингдом Арена",
            homeName = "Дмитрий Бивол",
            homeShort = "БИВ",
            homeMeta = "24-1 · Техника / джеб",
            awayName = "Артур Бетербиев",
            awayShort = "БЕТ",
            awayMeta = "21-1 · Панчер",
            scoreOrStatus = "Раунд 8 из 12",
            homeScore = "Р8",
            awayScore = "02:14",
            clockLabel = "Р8 · 02:14",
            viewerCount = "186 тыс.",
            isTitleEvent = true,
            weightOrRounds = "Полутяжёлый · 12×3 мин",
            coverRes = R.drawable.img_boxing_card_1798474928171,
            summaryNote = "Шахматная партия в ринге: серийная скорость и передвижения Бивола против давления и тяжёлых акцентированных атак Бетербиева.",
            replayOutcome = "Идёт 8-й раунд",
            moments = listOf(
                EventMoment(
                    id = "b1",
                    timeLabel = "Р1 00:00",
                    progress = 0.05f,
                    type = MomentType.WHISTLE,
                    title = "Первый гонг",
                    description = "Осторожное начало, контроль дистанции джебом.",
                    side = Side.NEUTRAL
                ),
                EventMoment(
                    id = "b2",
                    timeLabel = "Р4 02:05",
                    progress = 0.38f,
                    type = MomentType.STRIKE_SERIES,
                    title = "Точная серия Бивола",
                    description = "Четырёх-ударная комбинация навстречу с уходом в сторону.",
                    side = Side.HOME
                ),
                EventMoment(
                    id = "b3",
                    timeLabel = "Р6 01:30",
                    progress = 0.65f,
                    type = MomentType.STRIKE_SERIES,
                    title = "Прессинг по корпусу",
                    description = "Бетербиев зажимает соперника у канатов и работает по этажам.",
                    side = Side.AWAY
                ),
                EventMoment(
                    id = "b4",
                    timeLabel = "Р8 00:48",
                    progress = 0.88f,
                    type = MomentType.CHANCE,
                    title = "Обмен на средней дистанции",
                    description = "Оба боксёра обмениваются чистыми попаданиями перед паузой.",
                    side = Side.NEUTRAL
                )
            ),
            stats = listOf(
                MatchStat("Всего попаданий", "112", "98", 0.53f),
                MatchStat("Джебы (точно)", "64", "34", 0.65f),
                MatchStat("Силовые удары", "48", "64", 0.43f),
                MatchStat("Точность", "36%", "31%", 0.54f),
                MatchStat("Раунды (оценка ТВ)", "4", "3", 0.57f)
            ),
            fightCard = listOf(
                FightCardItem("Главное событие", "Бивол — Бетербиев 3", "До 79.4 кг · Все пояса", "ИДЁТ"),
                FightCardItem("Титульный бой", "Батыргазиев — Крус", "До 59 кг", "ЗАВЕРШЁН"),
                FightCardItem("Рейтинговый бой", "Мехонцев — Диас", "До 90.7 кг", "ЗАВЕРШЁН")
            )
        ),
        SportEvent(
            id = "rpl_zen_spa",
            category = SportCategory.FOOTBALL,
            status = EventStatus.LIVE,
            competition = "РПЛ · 24 тур",
            stage = "Центральный матч тура",
            dateGroup = "Сегодня",
            startTime = "19:30 МСК",
            venue = "Газпром Арена, Санкт-Петербург",
            homeName = "Зенит",
            homeShort = "ЗЕН",
            homeMeta = "4-3-3 · 1 место",
            awayName = "Спартак",
            awayShort = "СПА",
            awayMeta = "4-2-3-1 · 3 место",
            scoreOrStatus = "1 : 1",
            homeScore = "1",
            awayScore = "1",
            clockLabel = "52'",
            viewerCount = "98 тыс.",
            isTitleEvent = false,
            weightOrRounds = "90 мин · 2-й тайм",
            coverRes = R.drawable.img_stadium_empty_1798474929459,
            summaryNote = "Напряжённое дерби двух столиц с высоким прессингом и серией стандартов у обеих штрафных.",
            replayOutcome = "1:1",
            moments = listOf(
                EventMoment(
                    id = "r1",
                    timeLabel = "19'",
                    progress = 0.28f,
                    type = MomentType.GOAL,
                    title = "ГОЛ · Спартак",
                    description = "Выход один на один после разрезающей передачи через центр.",
                    side = Side.AWAY
                ),
                EventMoment(
                    id = "r2",
                    timeLabel = "41'",
                    progress = 0.61f,
                    type = MomentType.GOAL,
                    title = "ГОЛ · Зенит",
                    description = "Точный удар слета после скидки с дальнего фланга.",
                    side = Side.HOME
                )
            ),
            stats = listOf(
                MatchStat("Владение мячом", "55%", "45%", 0.55f),
                MatchStat("Удары (в створ)", "9 (3)", "7 (3)", 0.56f),
                MatchStat("Фолы", "11", "10", 0.52f),
                MatchStat("Угловые", "5", "3", 0.62f)
            )
        ),
        SportEvent(
            id = "epl_ars_liv",
            category = SportCategory.FOOTBALL,
            status = EventStatus.UPCOMING,
            competition = "АПЛ · 31 тур",
            stage = "Борьба за чемпионство",
            dateGroup = "Завтра",
            startTime = "18:30 МСК",
            venue = "Эмирейтс, Лондон",
            homeName = "Арсенал",
            homeShort = "АРС",
            homeMeta = "Лондон · 2 место",
            awayName = "Ливерпуль",
            awayShort = "ЛИВ",
            awayMeta = "Ливерпуль · 1 место",
            scoreOrStatus = "18:30 МСК",
            homeScore = "-",
            awayScore = "-",
            clockLabel = "Завтра",
            viewerCount = "24 тыс. ждут",
            isTitleEvent = true,
            weightOrRounds = "90 мин · Без рекламы",
            coverRes = R.drawable.img_football_hero_1798474927199,
            summaryNote = "Чистый прямой эфир с альтернативной звуковой дорожкой стадиона и тактической камерой сверху.",
            moments = emptyList(),
            stats = listOf(
                MatchStat("Победы в последних 5", "4", "4", 0.50f),
                MatchStat("Голы за сезон", "68", "72", 0.49f),
                MatchStat("Сухие матчи", "14", "13", 0.52f)
            )
        ),
        SportEvent(
            id = "aca_185_main",
            category = SportCategory.MMA,
            status = EventStatus.UPCOMING,
            competition = "ACA 185",
            stage = "Финал Гран-при",
            dateGroup = "Завтра",
            startTime = "21:00 МСК",
            venue = "ЦСКА Арена, Москва",
            homeName = "Магомедрасул Гасанов",
            homeShort = "ГАС",
            homeMeta = "21-2 · Чемпион",
            awayName = "Шамиль Абдулаев",
            awayShort = "АБД",
            awayMeta = "15-1 · Финалист",
            scoreOrStatus = "21:00 МСК",
            homeScore = "-",
            awayScore = "-",
            clockLabel = "Завтра",
            viewerCount = "16 тыс. ждут",
            isTitleEvent = true,
            weightOrRounds = "Средний вес · 5×5 мин",
            coverRes = R.drawable.img_mma_hero_1798474927595,
            summaryNote = "Решающий поединок сезона в среднем весе. Полный кард турнира без рекламных вставок между раундами.",
            moments = emptyList(),
            stats = listOf(
                MatchStat("Победы нокаутом", "6", "7", 0.46f),
                MatchStat("Победы сабмишеном", "3", "4", 0.43f),
                MatchStat("Размах рук (см)", "193", "189", 0.51f)
            ),
            fightCard = listOf(
                FightCardItem("Главный бой", "Гасанов — Абдулаев", "Средний вес · 5 раундов", "21:00 МСК"),
                FightCardItem("Со-главный бой", "Гончаров — Вахаев 2", "Тяжёлый вес · 5 раундов", "20:20 МСК"),
                FightCardItem("Основной кард", "Резников — Багов", "Лёгкий вес · 3 раунда", "19:45 МСК")
            )
        ),
        SportEvent(
            id = "box_heavy_night",
            category = SportCategory.BOXING,
            status = EventStatus.UPCOMING,
            competition = "Вечер супертяжей",
            stage = "Претендентский поединок",
            dateGroup = "Выходные",
            startTime = "22:30 МСК",
            venue = "Уэмбли Арена, Лондон",
            homeName = "Александр Усик",
            homeShort = "УСИ",
            homeMeta = "23-0 · Левша",
            awayName = "Джозеф Паркер",
            awayShort = "ПАР",
            awayMeta = "36-3 · Ортодокс",
            scoreOrStatus = "22:30 МСК",
            homeScore = "-",
            awayScore = "-",
            clockLabel = "Сб · 22:30",
            viewerCount = "31 тыс. ждут",
            isTitleEvent = true,
            weightOrRounds = "Тяжёлый вес · 12×3 мин",
            coverRes = R.drawable.img_boxing_card_1798474928171,
            summaryNote = "Чистая трансляция в 1080p60: показ выходов боксёров, работа углов между раундами и полный разбор судейских записок.",
            moments = emptyList(),
            stats = listOf(
                MatchStat("Рост (см)", "191", "193", 0.49f),
                MatchStat("Размах рук (см)", "198", "193", 0.51f),
                MatchStat("Победы досрочно", "14", "24", 0.37f)
            )
        ),
        SportEvent(
            id = "laliga_rma_atm",
            category = SportCategory.FOOTBALL,
            status = EventStatus.REPLAY,
            competition = "Ла Лига",
            stage = "Мадридское дерби · Повтор",
            dateGroup = "Выходные",
            startTime = "Запись · 1:52",
            venue = "Сантьяго Бернабеу, Мадрид",
            homeName = "Реал Мадрид",
            homeShort = "РМА",
            homeMeta = "Полный матч",
            awayName = "Атлетико",
            awayShort = "АТМ",
            awayMeta = "1080p60 · Без спойлеров",
            scoreOrStatus = "3 : 2",
            homeScore = "3",
            awayScore = "2",
            clockLabel = "ЗАПИСЬ",
            viewerCount = "54 тыс. просм.",
            isTitleEvent = false,
            weightOrRounds = "Полная запись · 112 мин",
            coverRes = R.drawable.img_stadium_empty_1798474929459,
            summaryNote = "Драматичная концовка дерби. Включите режим «Без спойлеров», чтобы смотреть запись с интригой до финального свистка.",
            replayOutcome = "3:2",
            moments = listOf(
                EventMoment("l1", "12'", 0.14f, MomentType.GOAL, "ГОЛ · Атлетико", "Точная контратака через левый фланг.", Side.AWAY),
                EventMoment("l2", "33'", 0.36f, MomentType.GOAL, "ГОЛ · Реал Мадрид", "Удар со штрафного над стенкой.", Side.HOME),
                EventMoment("l3", "59'", 0.62f, MomentType.GOAL, "ГОЛ · Атлетико", "Добивание после отскока от штанги.", Side.AWAY),
                EventMoment("l4", "74'", 0.78f, MomentType.GOAL, "ГОЛ · Реал Мадрид", "Быстрый проход по лицевой линии.", Side.HOME),
                EventMoment("l5", "90+2'", 0.96f, MomentType.GOAL, "ГОЛ · Реал Мадрид", "Победный мяч в компенсированное время.", Side.HOME)
            ),
            stats = listOf(
                MatchStat("Владение мячом", "61%", "39%", 0.61f),
                MatchStat("Удары (в створ)", "18 (8)", "10 (5)", 0.64f),
                MatchStat("Угловые", "8", "3", 0.73f)
            )
        ),
        SportEvent(
            id = "mma_replay_yan",
            category = SportCategory.MMA,
            status = EventStatus.REPLAY,
            competition = "Архив боёв · ММА",
            stage = "Классика 5 раундов",
            dateGroup = "Выходные",
            startTime = "Запись · 31 мин",
            venue = "Сингапур Индор",
            homeName = "Пётр Ян",
            homeShort = "ЯН",
            homeMeta = "Бокс и защита",
            awayName = "Кори Сэндхаген",
            awayShort = "СЭН",
            awayMeta = "Кикбоксинг",
            scoreOrStatus = "5 раундов",
            homeScore = "5",
            awayScore = "Р",
            clockLabel = "ЗАПИСЬ",
            viewerCount = "77 тыс. просм.",
            isTitleEvent = false,
            weightOrRounds = "Легчайший вес · Полный бой",
            coverRes = R.drawable.img_mma_hero_1798474927595,
            summaryNote = "Эталонный поединок в стойке на протяжении 25 минут: футворк, работа вторым номером и чистые комбинации.",
            replayOutcome = "Победа Яна (единогл.)",
            moments = listOf(
                EventMoment("y1", "Р1 03:10", 0.18f, MomentType.STRIKE_SERIES, "Прессинг Сэндхагена", "Колено в прыжке и серия лоу-киков.", Side.AWAY),
                EventMoment("y2", "Р3 04:02", 0.58f, MomentType.KNOCKDOWN, "Бэкфист и нокдаун", "Мощнейший удар с разворота от Петра Яна.", Side.HOME),
                EventMoment("y3", "Р5 05:00", 0.96f, MomentType.ROUND_END, "Финальный гонг", "Зрелищная концовка чемпионских раундов.", Side.NEUTRAL)
            ),
            stats = listOf(
                MatchStat("Значимые удары", "148", "128", 0.54f),
                MatchStat("Нокдауны", "1", "0", 1.0f),
                MatchStat("Точность", "59%", "44%", 0.57f)
            )
        )
    )
}
