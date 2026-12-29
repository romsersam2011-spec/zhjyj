package dev.astrix;

import java.util.List;

public record Module(String id, String category, String description, List<Opt> options) {
    public record Opt(String key, String label, int def, String... values) {}

    public static final String[] CATEGORIES = {"ПВП", "Прицел", "Удары", "Частицы", "HUD", "Мир", "Оптимизация"};
    private static final String[] PARTICLES = {"Звёзды", "Светлячки", "Ромбы", "Кольца", "Сердца", "Снежинки", "Бабочки", "Молнии", "Лепестки"};

    public static final Opt TARGET_STYLE = new Opt("target.style", "Дизайн", 0, "Pulse", "Компакт", "Минимал");
    public static final Opt TARGET_RANGE = new Opt("target.range", "Дальность", 1, "8", "16", "32");
    public static final Opt RING_STYLE = new Opt("ring.style", "Форма", 0, "Волна", "Корона", "Кометы", "Сфера", "Атом");
    public static final Opt CROSS_STYLE = new Opt("cross.style", "Вид", 0,
            "Плюс", "Точка", "Круг", "Квадрат", "Икс", "T-образный", "Уголок", "Плюс с точкой", "Ромб", "Треугольник", "Звезда", "Снежинка");
    public static final Opt CROSS_SIZE = new Opt("cross.size", "Размер", 1, "3", "5", "7", "9");
    public static final Opt CROSS_GAP = new Opt("cross.gap", "Зазор", 1, "0", "2", "4", "6");
    public static final Opt CROSS_DYNAMIC = new Opt("cross.dynamic", "Расширяется в движении", 0, "Да", "Нет");
    public static final Opt MARKER_STYLE = new Opt("marker.style", "Вид", 0, "Икс", "Кольцо", "Искры", "Квадрат");
    public static final Opt SWING_STYLE = new Opt("swing.style", "Анимация", 0,
            "Взмах", "Вращение", "Тычок", "Крест", "Разрез", "Молот", "Боковой", "Пульс");
    public static final Opt SWING_POWER = new Opt("swing.power", "Сила", 1, "Слабая", "Средняя", "Сильная");
    public static final Opt HIT_TYPE = new Opt("hit.type", "Частицы", 0, PARTICLES);
    public static final Opt HIT_COUNT = new Opt("hit.count", "Количество", 1, "10", "24", "48");
    public static final Opt TRAIL_TYPE = new Opt("trail.type", "Частицы", 0, PARTICLES);
    public static final Opt TRAIL_MODE = new Opt("trail.mode", "Когда", 0, "Всегда", "Только бег");
    public static final Opt JUMP_SIZE = new Opt("jump.size", "Размер", 1, "Малый", "Средний", "Большой");

    public static final Opt FX_STYLE = new Opt("fx.style", "Дизайн", 0, "Pulse", "Компакт");

    public static final Opt BG_STYLE = new Opt("bg.style", "Фон", 0, "Космос", "Туманность", "Аврора", "Закат", "Матрица", "Солнце");

    private static Opt color(String key) {
        return new Opt(key, "Цвет", 0, "Общий", "Фиолет", "Красный", "Синий", "Зелёный",
                "Оранжевый", "Розовый", "Белый", "Голубой", "Радуга", "Жемчуг", "Лёд", "Зефир", "Серебро");
    }
    public static final Opt TARGET_COLOR = color("target.color");
    public static final Opt RING_COLOR = color("ring.color");
    public static final Opt CROSS_COLOR = color("cross.color");
    public static final Opt MARKER_COLOR = color("marker.color");
    public static final Opt HIT_COLOR = color("hit.color");
    public static final Opt TRAIL_COLOR = color("trail.color");
    public static final Opt JUMP_COLOR = new Opt("jump.color", "Цвет", 7, "Общий", "Фиолет", "Красный", "Синий",
            "Зелёный", "Оранжевый", "Розовый", "Белый", "Голубой", "Радуга", "Жемчуг", "Лёд", "Зефир", "Серебро");
    public static final Opt KEYS_COLOR = color("keys.color");
    public static final Opt TOP_COLOR = color("top.color");
    public static final Opt FX_COLOR = color("fx.color");
    public static final Opt BAR_COLOR = color("bar.color");

    public static final Opt ARMOR_LAYOUT = new Opt("armor.layout", "Расположение", 0, "Столбик", "В ряд");
    public static final Opt ARMOR_TEXT = new Opt("armor.text", "Прочность", 0, "Число", "Проценты");
    public static final Opt ARMOR_COLOR = color("armor.color");

    public static final Opt ZOOM_LEVEL = new Opt("zoom.level", "Приближение", 1, "2x", "4x", "6x", "8x");
    public static final Opt VM_X = new Opt("vm.x", "Вбок", 2, "-0.4", "-0.2", "0", "0.2", "0.4");
    public static final Opt VM_Y = new Opt("vm.y", "Высота", 2, "-0.4", "-0.2", "0", "0.2", "0.4");
    public static final Opt VM_Z = new Opt("vm.z", "Дальше", 2, "0.4", "0.2", "0", "-0.2", "-0.4");
    public static final Opt VM_SCALE = new Opt("vm.scale", "Размер", 2, "0.6", "0.8", "1", "1.2");
    public static final Opt SOUND = new Opt("sound.type", "Звук", 0, "Опыт", "Стрела", "Аметист", "Колокол");
    public static final Opt TIME = new Opt("time.value", "Время", 2, "Утро", "День", "Закат", "Ночь");

    public static final Opt OUTLINE_COLOR = color("outline.color");
    public static final Opt COMBAT_COLOR = color("combat.color");

    public static final Opt JUMP_STYLE = new Opt("jump.style", "Вид", 0, "Волна", "Двойная", "Спираль");
    public static final Opt TRAIL_SHAPE = new Opt("trail.shape", "Форма", 3, "Россыпь", "Следы", "Вихрь", "Отпечатки", "Лента");
    public static final Opt KILL_STYLE = new Opt("kill.style", "Эффект", 0, "Взрыв звёзд", "Столб света", "Душа", "Сердца", "Ударная волна", "Ангел", "Ниндзя");
    public static final Opt PANEL_ALPHA = new Opt("panel.alpha", "Фон панелей", 1, "Прозрачный", "Полупрозрачный", "Плотный", "Без фона");

    public static final Opt OUTLINE_STYLE = new Opt("outline.style", "Вид", 0, "Контур с заливкой", "Только контур", "Толстый контур");
    public static final Opt SKY_STYLE = new Opt("sky.style", "Небо", 3, "Млечный путь", "Туманность", "Планета с кольцами", "Реальное");
    public static final Opt SKY_QUALITY = new Opt("sky.quality", "Детализация", 0, "Высокая", "Средняя");

    public static final Opt DEATH_NAME = new Opt("death.name", "Название", 0, "изменить");
    public static final Opt DEATH_COLOR = new Opt("death.color", "Цвет", 2, "Общий", "Фиолет", "Красный", "Синий",
            "Зелёный", "Оранжевый", "Розовый", "Белый", "Голубой", "Радуга", "Жемчуг", "Лёд", "Зефир", "Серебро");
    public static final Opt DEATH_SIZE = new Opt("death.size", "Размер", 2, "0.5", "0.75", "1", "1.5", "2", "3");

    public static final Opt IMPACT_STYLE = new Opt("impact.style", "Вид", 3, "Разрез", "Искры", "Вспышка", "Всё сразу");

    private static Module m(String id, int cat, String text, Opt... o) {
        return new Module(id, CATEGORIES[cat], text, List.of(o));
    }

    public static final List<Module> ALL = List.of(
            m("Target HUD", 0, "HP игроков, мобов и животных", TARGET_STYLE, TARGET_RANGE, TARGET_COLOR),
            m("Target Ring", 0, "Кольцо вокруг цели", RING_STYLE, RING_COLOR),
            m("CPS", 0, "Клики за секунду"),
            m("Keystrokes", 0, "Нажатия WASD и пробела", KEYS_COLOR),
            m("Armor Status", 0, "Броня и прочность", ARMOR_LAYOUT, ARMOR_TEXT, ARMOR_COLOR),
            m("Potion Status", 0, "Эффекты с таймерами", FX_STYLE, FX_COLOR),
            m("Crosshair", 1, "Свой крестик", CROSS_STYLE, CROSS_SIZE, CROSS_GAP, CROSS_DYNAMIC, CROSS_COLOR),
            m("Hit Marker", 2, "Отметка удара у прицела", MARKER_STYLE, MARKER_COLOR),
            m("Swing Animation", 2, "Анимация взмаха рукой", SWING_STYLE, SWING_POWER),
            m("Hit Particles", 3, "Частицы при ударе", HIT_TYPE, HIT_COUNT, HIT_COLOR),
            m("Walk Trail", 3, "След при ходьбе", TRAIL_SHAPE, TRAIL_TYPE, TRAIL_MODE, TRAIL_COLOR),
            m("Jump Circle", 3, "Круг при прыжке и приземлении", JUMP_STYLE, JUMP_SIZE, JUMP_COLOR),
            m("Top HUD", 4, "Верхняя панель", TOP_COLOR),
            m("FPS", 4, "Кадры в секунду"),
            m("Ping", 4, "Задержка"),
            m("XYZ", 4, "Координаты"),
            m("Biome", 4, "Текущий биом"),
            m("Session Timer", 4, "Время с запуска"),
            m("Hotbar Glow", 4, "Плавная подсветка слота", BAR_COLOR),
            m("Inventory Doll", 4, "Персонаж в сундуках следит за курсором"),
            m("Zoom", 5, "Приближение на клавишу C, колесо меняет силу", ZOOM_LEVEL),
            m("Time Changer", 5, "Своё время суток", TIME),
            m("No Weather", 5, "Без дождя и грозы"),
            m("View Model", 2, "Положение и размер руки", VM_X, VM_Y, VM_Z, VM_SCALE),
            m("Hit Sound", 2, "Звук при ударе", SOUND),
            m("Kill Effect", 2, "Эффект, когда цель умерла", KILL_STYLE),
            m("Notifications", 4, "Броня ломается, зелье кончается"),
            m("Astrix Main Menu", 5, "Своё главное меню"),
            m("Block Outline", 5, "Подсветка блока под прицелом", OUTLINE_STYLE, OUTLINE_COLOR),
            m("Space Sky", 5, "Реалистичное небо или космос", SKY_STYLE, SKY_QUALITY),
            m("Combat Stats", 0, "Комбо, дистанция, тотемы, зелья", COMBAT_COLOR),
            m("Low HP Hearts", 4, "Ниже 30% HP сердца трясутся"),
            m("Hit Impact", 2, "Разрез, искры и вспышка при ударе", IMPACT_STYLE),
            m("Compass", 4, "Компас и стороны света"),
            m("Death Point", 4, "Метка на месте смерти", DEATH_NAME, DEATH_COLOR, DEATH_SIZE),
            m("Panel Style", 4, "Прозрачность панелей HUD", PANEL_ALPHA),
            m("Free Look", 5, "Держи левый Alt: осмотреть себя вокруг"),
            m("Clear Water", 5, "Прозрачная вода, когда ныряешь"),
            m("Background", 5, "Фон главного меню", BG_STYLE),
            m("FullBright", 5, "Светло в темноте"),
            m("No Hurt Cam", 5, "Камера не дёргается от урона"),
            m("No Fire", 5, "Убрать огонь с экрана"),
            m("No Darkness", 5, "Без темноты и слепоты"),
            m("No Nausea", 5, "Без эффекта тошноты"),
            m("No Clouds", 6, "Отключить облака"),
            m("No Entity Shadows", 6, "Отключить тени существ"),
            m("No VSync", 6, "Отключить вертикальную синхронизацию"),
            m("Fast Biomes", 6, "Без смешивания цветов биомов"),
            m("Near Entities", 6, "Рисовать существ только поблизости"),
            m("mod:sodium", 6, "Быстрый рендер"),
            m("mod:sodium-extra", 6, "Доп. настройки для Sodium"),
            m("mod:lithium", 6, "Оптимизация логики игры"),
            m("mod:ferritecore", 6, "Меньше расход памяти"),
            m("mod:immediatelyfast", 6, "Ускоряет интерфейс"));
}
