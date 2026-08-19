const c = String.raw;

export const categoryMeta = {
  java: { title: "Java Core", short: "Java", icon: "{}", color: "#ff7448", description: "Классы, методы, типы, условия и наследование." },
  fabric: { title: "Fabric & архитектура", short: "Fabric", icon: "Fx", color: "#7867e8", description: "Entrypoint, lifecycle, модули и настройки." },
  movement: { title: "Movement", short: "Move", icon: "⇧", color: "#19a878", description: "Input, Sprint и коррекция движения." },
  render: { title: "Render 2D", short: "Render", icon: "◫", color: "#ecaa24", description: "Builder API, HUD, тени, blur и цвета." },
  fonts: { title: "Шрифты MSDF", short: "Fonts", icon: "Aa", color: "#de4d86", description: "Атлас, glyph, kerning и свой шрифт." },
  mixins: { title: "Mixins & packets", short: "Mixin", icon: "@", color: "#448bd7", description: "Inject, Accessor, события и пакеты." },
  combat: { title: "Combat & KillAura", short: "Combat", icon: "⚔", color: "#e04444", description: "Цели, cooldown, критические удары и ротации." },
  shaders: { title: "Shaders & эффекты", short: "GLSL", icon: "✦", color: "#2a98a8", description: "Framebuffer, uniforms, glow и Motion Blur." },
  product: { title: "Качество клиента", short: "Ship", icon: "✓", color: "#6c7b42", description: "Локализация, тестирование и релиз." }
};

const snippets = {
  module: c`public abstract class Module {
    private final String name;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) this.onEnable();
        else this.onDisable();
    }

    protected void onTick(MinecraftClient client) {
    }
}`,
  sprint: c`public final class SprintModule extends Module {
    public SprintModule() {
        super("Sprint",
            "Automatically keeps sprint active while moving.",
            Category.MOVEMENT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || player.input == null) {
            return;
        }
        if (!PunchAuraModule.shouldSuppressSprint()
                && canSprint(player)
                && !player.isSprinting()) {
            player.setSprinting(true);
        }
    }
}`,
  setting: c`public abstract class Setting<T> {
    private final String name;
    private final BooleanSupplier visibility;
    private T value;

    public final T value() {
        return this.value;
    }

    public void set(T value) {
        this.value = Objects.requireNonNull(value, "value");
    }
}`,
  render: c`Render2D.rectangle()
    .size(width, height)
    .radius(8.0f)
    .color(background)
    .build()
    .render(matrix, x, y);`,
  font: c`MsdfFont font = MsdfFont.builder()
    .name("Biko")
    .data("biko")
    .atlas("biko")
    .build();

float titleWidth = font.getWidth("Sharno", 12.0f);`,
  mixin: c`@Mixin(Keyboard.class)
public final class KeyboardMixin {
    @Inject(method = "onKey", at = @At("TAIL"))
    private void sharno$handleModuleKey(
            long window, int keyCode, int scanCode,
            int action, int modifiers, CallbackInfo ci) {
        // Передаём физическое нажатие в ModuleManager.
    }
}`,
  auraTarget: c`Comparator<LivingEntity> comparator = switch (priority.value()) {
    case "Distance" -> Comparator.comparingDouble(
        entity -> nearestPoint(player, entity)
            .squaredDistanceTo(player.getEyePos()));
    case "Health" -> Comparator.comparingDouble(LivingEntity::getHealth);
    case "Angle" -> Comparator.comparingDouble(
        entity -> angleTo(player, entity));
    case "None" -> (first, second) -> 0;
    default -> throw new IllegalStateException();
};`,
  auraAttack: c`private boolean shouldAttack(
        MinecraftClient client,
        ClientPlayerEntity player) {
    if (target == null || System.currentTimeMillis() < nextAttackAt) {
        return false;
    }
    if (player.getAttackCooldownProgress(1.5F)
            < attackCooldown(player)) {
        return false;
    }
    if (raycast.value()
            && !isRotationOnTarget(client, player, target)) {
        return false;
    }
    return canCritical(player);
}`,
  rotation: c`Vec3d direction = aim.subtract(player.getEyePos());
float wantedYaw = MathHelper.wrapDegrees(
    (float) Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0F
);
float wantedPitch = (float) -Math.toDegrees(
    Math.atan2(direction.y, direction.horizontalLength())
);

velocityYaw += MathHelper.wrapDegrees(wantedYaw - currentYaw) * 0.095F;
velocityPitch += (wantedPitch - currentPitch) * 0.075F;`,
  packet: c`@Inject(method = "sendMovementPackets", at = @At("HEAD"))
private void sharno$sendAuraRotation(CallbackInfo ci) {
    PunchRotationController controller =
        PunchRotationController.instance();
    if (!controller.isRotating()
            || !PunchAuraModule.hasVisualRotation()) {
        return;
    }
    // На сервер уходит yaw/pitch активной ротации.
}`,
  shader: c`uniform sampler2D Sampler0;
uniform vec2 Resolution;
uniform float Radius;

void main() {
    vec2 uv = gl_FragCoord.xy / Resolution;
    vec4 source = texture(Sampler0, uv);
    fragColor = source;
}`,
  translation: c`{
  "module.sharno.sprint": "Спринт",
  "module.sharno.sprint.description": "Автоматически поддерживает бег",
  "setting.sharno.blur": "Размытие"
}`
};

const lesson = (value) => ({
  sourcePath: "",
  difficulty: "База",
  xp: 80,
  estimated: "8 мин",
  terms: [],
  checkpoints: [],
  ...value
});

const codeTask = (title, prompt, starter, checks, solution) => ({
  type: "code", title, prompt, starter, checks, solution
});
const fieldTask = (title, prompt, minLength = 70, placeholder = "Запиши рез��льтат...") => ({
  type: "field", title, prompt, minLength, placeholder
});
const quizTask = (title, prompt, options, answer) => ({
  type: "quiz", title, prompt, options, answer
});

export const lessons = [
  lesson({
    id: "java-language-map", level: 1, category: "java",
    title: "Карта языка Java", subtitle: "class, object, method, field и модификаторы",
    sourcePath: "src/main/java/com/sharno/module/Module.java", code: snippets.module,
    theory: [
      "Класс — описание состояния и поведения. Объект — конкретный экземпляр класса. Module является базовым классом, SprintModule — конкретной р��ализацией.",
      "Поле хранит состояние объекта, метод выполняет действие. private скрывает детали, public открывает контракт, protected разрешает работу наследникам.",
      "int хранит целые числа, float/double — дробные, boolean — true/false, String — текст. Setting<T> применяет тип T к значению настройки."
    ],
    terms: ["class", "object", "method", "field", "public", "private"],
    checkpoints: [
      { q: "Что является объектом?", options: ["Описание класса", "Экземпляр класса", "Только main"], answer: 1 },
      { q: "Где доступен private-метод?", options: ["Во всём проекте", "Только в своём классе", "Только в mixin"], answer: 1 }
    ],
    task: codeTask("Собери безопасный метод", "Создай private-метод canRun, который возвращает boolean true.", "// Напиши метод здесь\n", [
      { kind: "contains", value: "private", message: "Нужен private." },
      { kind: "regex", value: "boolean\\s+canRun\\s*\\(", message: "Метод canRun должен возвращать boolean." },
      { kind: "regex", value: "return\\s+true\\s*;", message: "Верни true." }
    ], c`private boolean canRun() {
    return true;
}`)
  }),
  lesson({
    id: "java-branches", level: 2, category: "java",
    title: "Условия и ранний return", subtitle: "Безопасные проверки Minecraft-состояния",
    sourcePath: "src/main/java/com/sharno/module/impl/movement/SprintModule.java", code: snippets.sprint,
    theory: [
      "if выполняет блок при истинном условии. В клиентском коде полезен ранний return: сначала отсекаются невозможные состояния, затем читается основной сценарий.",
      "player == null и world == null возможны в меню, при входе на сервер и выходе из мира.",
      "Операторы && и || замыкаются: правая часть вычисляется только при необходимости."
    ],
    checkpoints: [{ q: "Зачем п��оверять player == null?", options: ["Для FPS", "Чтобы избежать NullPointerException", "Для Gradle"], answer: 1 }],
    task: codeTask("Защити tick", "Добавь ранний return, если client.player равен null.", c`protected void onTick(MinecraftClient client) {
    // проверка здесь
    ClientPlayerEntity player = client.player;
}`, [
      { kind: "regex", value: "if\\s*\\(\\s*client\\.player\\s*==\\s*null\\s*\\)", message: "Проверь client.player == null." },
      { kind: "regex", value: "return\\s*;", message: "Останови метод через return." }
    ], c`protected void onTick(MinecraftClient client) {
    if (client.player == null) return;
    ClientPlayerEntity player = client.player;
}`)
  }),
  lesson({
    id: "java-inheritance", level: 3, category: "java",
    title: "Наследование и override", subtitle: "Как Module задаёт единый lifecycle",
    sourcePath: "src/main/java/com/sharno/module/impl/movement/SprintModule.java", code: snippets.sprint,
    theory: [
      "extends связывает подкласс с базовым классом. SprintModule получает enabled, keyBind и tick из Module, но определяет onTick.",
      "@Override заставляет компилятор проверить сигнатуру родительского метода.",
      "super(...) вызывает конструктор родителя и передаёт имя, описание и категорию."
    ],
    checkpoints: [{ q: "Что проверяет @Override?", options: ["Цвет", "Родительскую сигнатуру", "Mixin JSON"], answer: 1 }],
    task: codeTask("Скелет модуля", "Объяви final DemoModule extends Module и вызови super с Category.MISC.", c`public final class DemoModule {
    public DemoModule() {
    }
}`, [
      { kind: "regex", value: "class\\s+DemoModule\\s+extends\\s+Module", message: "Наследуйся от Module." },
      { kind: "regex", value: "super\\s*\\([^;]*Category\\.MISC[^;]*\\)", message: "Передай Category.MISC." }
    ], c`public final class DemoModule extends Module {
    public DemoModule() {
        super("Demo", "Учебный модуль.", Category.MISC);
    }
}`)
  }),
  lesson({
    id: "java-generics", level: 4, category: "java",
    title: "Generics на настройках", subtitle: "Почему Setting<Boolean> не принимает String",
    sourcePath: "src/main/java/com/sharno/module/setting/Setting.java", code: snippets.setting,
    theory: [
      "Generic T — параметр типа. Setting<Boolean> хранит Boolean, NumberSetting — Double, ModeSetting — String.",
      "Компилятор не позволит booleanSetting.set(\"yes\"). Ошибка ловится до запуска игры.",
      "BooleanSupplier отвечает за динамическую видимость настройки."
    ],
    checkpoints: [{ q: "Что означает T?", options: ["Тик", "Параметр типа", "Текстура"], answer: 1 }],
    task: codeTask("Типизированная настройка", "Создай BooleanSetting Safe sprint со значением true.", "private final BooleanSetting safeSprint =", [
      { kind: "contains", value: "new BooleanSetting", message: "Создай BooleanSetting." },
      { kind: "regex", value: "\"Safe sprint\"\\s*,\\s*true", message: "Передай имя и true." }
    ], c`private final BooleanSetting safeSprint =
    new BooleanSetting("Safe sprint", true);`)
  }),
  lesson({
    id: "fabric-entrypoint", level: 5, category: "fabric",
    title: "Entrypoint Fabric", subtitle: "Где начинается жизнь клиента",
    sourcePath: "src/main/java/com/sharno/SharnoClient.java",
    code: c`public final class SharnoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MODULES.register(new PunchAuraModule());
        MODULES.register(new SprintModule());
        MODULES.register(new FullbrightModule());
    }
}`,
    theory: [
      "ClientModInitializer вызывается Fabric Loader после загрузки клиента.",
      "fabric.mod.json связывает идентификатор ��ода с полным именем entrypoint-класса.",
      "Регистрация в одном ModuleManager даёт GUI и hotkeys единый источник данных."
    ],
    checkpoints: [{ q: "Кто вызывает onInitializeClient?", options: ["Игрок", "Fabric Loader", "Aura"], answer: 1 }],
    task: codeTask("Зарегистрируй модуль", "Добавь DemoModule в MODULES.", c`public void onInitializeClient() {
}`, [
      { kind: "regex", value: "MODULES\\.register\\s*\\(\\s*new\\s+DemoModule", message: "Используй MODULES.register(new DemoModule())." }
    ], c`public void onInitializeClient() {
    MODULES.register(new DemoModule());
}`)
  }),
  lesson({
    id: "module-lifecycle", level: 6, category: "fabric",
    title: "Жизненный цикл модуля", subtitle: "enable, disable, preTick и tick",
    sourcePath: "src/main/java/com/sharno/module/Module.java", code: snippets.module,
    theory: [
      "setEnabled вызывает onEnable/onDisable ровно при смене состояния. Здесь сбрасывают таймеры.",
      "preTick вызывается на START_CLIENT_TICK, tick — на END_CLIENT_TICK.",
      "Публичные tick/preTick final, поэтому модуль не обходит проверку enabled."
    ],
    checkpoints: [{ q: "Где сбрасывать временное состояние?", options: ["onEnable/onDisable", "getName", "shader"], answer: 0 }],
    task: quizTask("Выбери фазу", "Когда Aura готовит ротаци�� до обычного movement packet?", ["После мира", "В preTick", "В GUI"], 1)
  }),
  lesson({
    id: "settings-system", level: 7, category: "fabric",
    title: "Система настроек", subtitle: "Boolean, Mode, Number, Color и Group",
    sourcePath: "src/main/java/com/sharno/module/setting/NumberSetting.java",
    code: c`private final NumberSetting range =
    new NumberSetting("Attack range", 3.0D, 0.0D, 6.0D, 0.05D);

private final ModeSetting priority =
    new ModeSetting("Priority", "Distance",
        "Distance", "Health", "Angle", "None");`,
    theory: [
      "Настройка отделяет данные модуля от ClickGUI. GUI читает общий settings().",
      "NumberSetting ограничивает min/max и шаг. ModeSetting принимает только известный mode.",
      "GroupSetting разделяет большую Aura на Targets, Rotation и Combat."
    ],
    checkpoints: [{ q: "Зачем NumberSetting step?", options: ["Цвет", "Дискретное изменение", "Packet"], answer: 1 }],
    task: codeTask("Диапазон скорости", "Создай Speed: 1.0, min 0.1, max 2.0, step 0.1.", "private final NumberSetting speed =", [
      { kind: "contains", value: "new NumberSetting", message: "Используй NumberSetting." },
      { kind: "regex", value: "\"Speed\"\\s*,\\s*1\\.0D?\\s*,\\s*0\\.1D?\\s*,\\s*2\\.0D?\\s*,\\s*0\\.1D?", message: "Проверь параметры." }
    ], c`private final NumberSetting speed =
    new NumberSetting("Speed", 1.0D, 0.1D, 2.0D, 0.1D);`)
  }),
  lesson({
    id: "sprint-first-module", level: 8, category: "movement",
    title: "Sprint: первый игровой модуль", subtitle: "От идеи до проверки в мире",
    difficulty: "Практика", sourcePath: "src/main/java/com/sharno/module/impl/movement/SprintModule.java", code: snippets.sprint,
    theory: [
      "Sprint проверяет input, еду, коллизии, воду, sneak и использование предмета.",
      "Aura временно запрещает автоматический sprint через shouldSuppressSprint().",
      "Проверь одиночный мир: движение, стену, воду и использование еды."
    ],
    checkpoints: [{ q: "Почему hunger > 6?", options: ["Vanilla survival sprint", "Рендер", "GCD"], answer: 0 }],
    task: fieldTask("Проверь в игре", "Включи Sprint и опиши обычный бег, использование еды и столкновение со стеной.", 70, "Обычный бег: ...\nЕда: ...\nСтена: ...")
  }),
  lesson({
    id: "movement-input", level: 9, category: "movement",
    title: "Input и направление", subtitle: "forward, sideways и velocity",
    sourcePath: "src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java",
    code: c`float forward = player.input.movementForward;
float sideways = player.input.movementSideways;
if (forward == 0.0F && sideways == 0.0F) {
    return;
}`,
    theory: [
      "Input хранит намерение пользователя, velocity — фактическое движение.",
      "movementForward и movementSideways нужны для коррекции при silent rotation.",
      "Не изменяй input без причины: несколько модулей читают его в одном тике."
    ],
    checkpoints: [{ q: "Input — это…", options: ["Намерение управления", "Серверная позиция", "Текстура"], answer: 0 }],
    task: codeTask("Остановись без input", "Добавь return, если forward и sideways равны нулю.", c`float forward = player.input.movementForward;
float sideways = player.input.movementSideways;`, [
      { kind: "regex", value: "forward\\s*==\\s*0\\.0F\\s*&&\\s*sideways\\s*==\\s*0\\.0F", message: "Проверь обе оси." },
      { kind: "regex", value: "return\\s*;", message: "Добавь return." }
    ], c`if (forward == 0.0F && sideways == 0.0F) {
    return;
}`)
  }),
  lesson({
    id: "movement-correction", level: 10, category: "movement",
    title: "Коррекция движения", subtitle: "Сохраняем вектор при silent yaw",
    difficulty: "Средне", sourcePath: "src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java",
    code: c`for (float f = -1.0F; f <= 1.0F; f++) {
    for (float s = -1.0F; s <= 1.0F; s++) {
        if (f == 0.0F && s == 0.0F) continue;
        float difference = Math.abs(MathHelper.wrapDegrees(
            (float) (targetAngle - candidateAngle)
        ));
    }
}`,
    theory: [
      "Серверный yaw может отличаться от камеры, и привычный forward станет движением под другим углом.",
      "Алгоритм перебирает восемь направлений и выбирает минимальную разницу углов.",
      "wrapDegrees корректно обрабатывает переход через 360°."
    ],
    checkpoints: [{ q: "Зачем wrapDegrees?", options: ["Цвет", "Кратчайшая разница углов", "Inventory"], answer: 1 }],
    task: fieldTask("Объясни алгоритм", "Почему перебор восьми направлений сохраняет исходный вектор движения?", 90)
  }),
  lesson({
    id: "render-builder", level: 11, category: "render",
    title: "Builder API рендера", subtitle: "Render2D.rectangle(), состояние и build()",
    sourcePath: "src/main/java/com/sharno/render/Render2D.java", code: snippets.render,
    theory: [
      "Builder собирает параметры примитива по шагам и заменяет длинный метод из многих аргументов.",
      "Render2D — фабрика Rectangle, Border, Text, Texture и Blur builders.",
      "После build() renderer получает matrix и позицию."
    ],
    checkpoints: [{ q: "Что делает build()?", options: ["Запускает игру", "Создаёт renderer", "Компилирует Gradle"], answer: 1 }],
    task: codeTask("Карточка HUD", "Собери rectangle size(width,height) с radius 6.", c`Render2D.rectangle()
    // параметры
    .build();`, [
      { kind: "regex", value: "\\.size\\s*\\(\\s*width\\s*,\\s*height", message: "Добавь size(width, height)." },
      { kind: "regex", value: "\\.radius\\s*\\(\\s*6", message: "Добавь radius(6)." }
    ], c`Render2D.rectangle()
    .size(width, height)
    .radius(6.0f)
    .build();`)
  }),
  lesson({
    id: "render-shadow", level: 12, category: "render",
    title: "Тень, glow и blur", subtitle: "Эффект повторяет геометрию элемента",
    sourcePath: "src/main/java/com/sharno/render/builder/impl/BlurBuilder.java",
    code: c`Render2D.blur()
    .size(width, height)
    .radius(10.0f)
    .strength(0.85f)
    .build()
    .render(matrix, x, y);

// Затем основной прямоугольник и текст.`,
    theory: [
      "Статья YouGame показывает drawShadow с теми же x, y, width и height, что у HUD.",
      "В Sharno используй существующие BlurBuilder и BorderBuilder, а не чужую сигнатуру.",
      "Порядок: тень/blur → фон → текст."
    ],
    checkpoints: [{ q: "Что рисовать первым?", options: ["Текст", "Тень/blur", "Tooltip"], answer: 1 }],
    task: fieldTask("Визуальная проверка", "Добавь тень к тестовой карточке и проверь края, radius и читаемость.", 70)
  }),
  lesson({
    id: "render-colors", level: 13, category: "render",
    title: "Цвет и альфа", subtitle: "ARGB, прозрачность и контраст",
    sourcePath: "src/main/java/com/sharno/render/builder/state/QuadColorState.java",
    code: c`int alpha = 220;
int red = 24;
int green = 27;
int blue = 31;
int argb = (alpha << 24) | (red << 16) | (green << 8) | blue;`,
    theory: [
      "ARGB упаковывает четыре байта в int. Alpha 0 прозрачна, 255 непрозрачна.",
      "UI требует контраста текста, фона и hover/active.",
      "QuadColorState позволяет передать несколько угловых цветов."
    ],
    checkpoints: [{ q: "Что задаёт alpha?", options: ["Прозрачность", "Ширину", "Yaw"], answer: 0 }],
    task: codeTask("Полупрозрачный фон", "Собери ARGB с alpha 180 и RGB 20,24,30.", "int color =", [
      { kind: "contains", value: "180 << 24", message: "Упакуй alpha." },
      { kind: "contains", value: "20 << 16", message: "Упакуй red." },
      { kind: "contains", value: "24 << 8", message: "Упакуй green." }
    ], "int color = (180 << 24) | (20 << 16) | (24 << 8) | 30;")
  }),
  lesson({
    id: "font-atlas", level: 14, category: "fonts",
    title: "Что такое MSDF-атлас", subtitle: "Glyph, UV и метрики",
    sourcePath: "src/main/java/com/sharno/render/font/MsdfFont.java", code: snippets.font,
    theory: [
      "Атлас объединяет glyph в одну texture. JSON описывает области и метрики.",
      "MSDF хранит расстояние до контура в цветовых каналах и даёт чёткий край на разных размерах.",
      "canRender проверяет наличие unicode glyph до рендера."
    ],
    checkpoints: [{ q: "Что связывает JSON?", options: ["Glyph и область атласа", "Сервер и клиент", "Aura и Sprint"], answer: 0 }],
    task: quizTask("Найди причину квадрата", "Русская буква пустая. Что проверить первым?", ["Attack speed", "Unicode glyph в JSON/атласе", "Sprint"], 1)
  }),
  lesson({
    id: "font-builder", level: 15, category: "fonts",
    title: "Добавляем свой шрифт", subtitle: "От TTF до assets/sharno/fonts",
    difficulty: "Практика", sourcePath: "src/main/java/com/sharno/render/font/MsdfFont.java", code: snippets.font,
    theory: [
      "Builder.data/atlas ожидают assets/sharno/fonts/<name>.json и .png.",
      "name — метаданные; data и atlas должны совпасть с файлами.",
      "Проверяй ��атиницу, кириллицу, цифры, знаки и kerning на размерах 8/14/24."
    ],
    checkpoints: [{ q: "Куда положить biko.png?", options: ["assets/sharno/fonts", "Корень диска", "src/test"], answer: 0 }],
    task: fieldTask("Проверь шрифт в игре", "Выведи «Sharno: Привет 123!» на размерах 8/14/24 и опиши чёткость и glyph.", 90)
  }),
  lesson({
    id: "font-kerning", level: 16, category: "fonts",
    title: "Kerning и ширина", subtitle: "Почему AV уже, чем A + V",
    sourcePath: "src/main/java/com/sharno/render/font/MsdfFont.java",
    code: c`Map<Integer, Float> kerning = this.kernings.get(prevChar);
if (kerning != null) {
    width += kerning.getOrDefault(currentChar, 0.0f) * size;
}
width += glyph.getWidth(size);`,
    theory: [
      "Kerning корректирует расстояние конкретной пары glyph.",
      "getWidth и applyGlyphs обязаны применять одинаковую логику.",
      "Иначе центрирование и clipping будут ошибаться."
    ],
    checkpoints: [{ q: "Kerning относится к…", options: ["Паре glyph", "Packet", "Категории"], answer: 0 }],
    task: fieldTask("Тест метрик", "Сравни getWidth для AV, AA и «Привет», затем проверь центрирование.", 60)
  }),
  lesson({
    id: "mixin-basics", level: 17, category: "mixins",
    title: "Основы Mixin", subtitle: "Inject и точки входа",
    sourcePath: "src/main/java/com/sharno/mixin/KeyboardMixin.java", code: snippets.mixin,
    theory: [
      "Mixin меняет загруженный Minecraft-класс без редактирования jar.",
      "@Inject задаёт method и @At. CallbackInfo отменяет выполнение только при cancellable.",
      "Префикс sharno$ снижает риск конфликтов."
    ],
    checkpoints: [{ q: "Что указывает @At?", options: ["Точку внедрения", "Категорию", "Java-версию"], answer: 0 }],
    task: codeTask("Inject в конец", "Напиши @Inject для tick в TAIL.", "// аннотация", [
      { kind: "regex", value: "@Inject\\s*\\(\\s*method\\s*=\\s*\"tick\"[^)]*@At\\s*\\(\\s*\"TAIL\"", message: "Укажи tick и TAIL." }
    ], '@Inject(method = "tick", at = @At("TAIL"))')
  }),
  lesson({
    id: "mixin-accessor", level: 18, category: "mixins",
    title: "Accessor и private-поля", subtitle: "Connection без reflection",
    sourcePath: "src/main/java/com/sharno/mixin/ClientCommonNetworkHandlerAccessor.java",
    code: c`@Mixin(ClientCommonNetworkHandler.class)
public interface ClientCommonNetworkHandlerAccessor {
    @Accessor("connection")
    ClientConnection sharno$getConnection();
}`,
    theory: [
      "Accessor — типобезопасный мост к private-полю целевого класса.",
      "Он лучше reflection и проверяется mappings при сборке.",
      "Accessor обязательно регистрируется в sharno.mixins.json."
    ],
    checkpoints: [{ q: "Где регистрируется accessor?", options: ["Mixin JSON", "Lang JSON", "Shader JSON"], answer: 0 }],
    task: quizTask("Безопасное обновление", "После смены версии accessor не компилируется. Первый шаг?", ["Удалить проверку", "Проверить Yarn mappings и имя поля", "Sleep"], 1)
  }),
  lesson({
    id: "packet-flow", level: 19, category: "mixins",
    title: "Жизнь packet", subtitle: "Client → connection → server",
    difficulty: "Средне", sourcePath: "src/main/java/com/sharno/mixin/ClientPlayerEntityMixin.java", code: snippets.packet,
    theory: [
      "PlayerMoveC2SPacket сообщает позицию, look и ground-state.",
      "Silent rotation может менять packet, не меняя камеру.",
      "Дублирующиеся пакеты создают трафик и риск рассинхронизации."
    ],
    checkpoints: [{ q: "C2S означает…", options: ["Client to Server", "Color to Shader", "Class to String"], answer: 0 }],
    task: fieldTask("Проследи поток", "Опиши путь SpookyTimeRotation → controller → mixin → packet → F5 renderer.", 110)
  }),
  lesson({
    id: "aura-targets", level: 20, category: "combat",
    title: "KillAura: выбор цели", subtitle: "Фильтр раньше сортировки",
    sourcePath: "src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java", code: snippets.auraTarget,
    theory: [
      "Aura исключает себя, мёртвых, armor stands и сущности вне aim range.",
      "Сортировка не заменяет фильтрацию: ближайшая сущность может быть неподходящей.",
      "Distance, Health и Angle реализованы как Comparator."
    ],
    checkpoints: [{ q: "Что выполняется первым?", options: ["Атака", "Фильтрация целей", "Шрифт"], answer: 1 }],
    task: codeTask("Приоритет здоровья", "Напиши Comparator по getHealth.", "Comparator<LivingEntity> comparator =", [
      { kind: "contains", value: "Comparator.comparingDouble", message: "Используй comparingDouble." },
      { kind: "contains", value: "LivingEntity::getHealth", message: "Передай getHealth." }
    ], "Comparator<LivingEntity> comparator = Comparator.comparingDouble(LivingEntity::getHealth);")
  }),
  lesson({
    id: "aura-attack", level: 21, category: "combat",
    title: "KillAura: окно атаки", subtitle: "Cooldown, range, raycast и critical gate",
    difficulty: "Сложно", sourcePath: "src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java", code: snippets.auraAttack,
    theory: [
      "Атака разрешается после nextAttackAt и восстановления vanilla cooldown.",
      "Raycast проверяет пересечение активной ротации с bounding box цели.",
      "Critical gate учитывает ground, fallDistance, скорость Y, воду, lava, эффекты и elytra."
    ],
    checkpoints: [{ q: "Что делает raycast?", options: ["Пересечение луча и цели", "Шрифт", "Jar"], answer: 0 }],
    task: fieldTask("Матрица тестов Aura", "Проверь ground, падение, воду, еду, стену и разные range. Запиши каждый результат.", 150, "Ground: ...\nПадение: ...\nВода: ...")
  }),
  lesson({
    id: "aura-rotations", level: 22, category: "combat",
    title: "SpookyTime: математика", subtitle: "atan2, delta, velocity, GCD и prediction",
    difficulty: "Эксперт", sourcePath: "src/main/java/com/sharno/module/impl/combat/PunchSpookyTimeRotation.java", code: snippets.rotation,
    theory: [
      "Yaw вычисляется через atan2(z,x) − 90°, pitch — atan2(y,horizontalLength).",
      "velocityYaw/velocityPitch дают инерцию: ошибка ускоряет, damping стабилизирует.",
      "YouGame показывает альтернативу с distanceFactor и TPS. Сравнивай идеи, не вставляй код вслепую."
    ],
    checkpoints: [
      { q: "Зачем atan2?", options: ["Угол с учётом квадранта", "Texture", "Hunger"], answer: 0 },
      { q: "Damping делает…", options: ["Gradle", "Гасит угловую скорость", "Сервер"], answer: 1 }
    ],
    task: fieldTask("Лаборатория коэффициентов", "На копии измени 0.095 и 0.82 по одному. Опиши overshoot, захват и дрожание.", 130)
  }),
  lesson({
    id: "aura-f5", level: 23, category: "combat",
    title: "Server look и F5", subtitle: "Одна ротация — два потребителя",
    difficulty: "Сложно", sourcePath: "src/main/java/com/sharno/mixin/LivingEntityRendererMixin.java",
    code: c`state.yawDegrees = MathHelper.wrapDegrees(
    PunchAuraModule.visualYaw() - state.bodyYaw
);
state.pitch = PunchAuraModule.visualPitch();`,
    theory: [
      "Controller хранит ротацию, packet mixin отправляет её серверу, renderer mixin применяет к модели.",
      "yawDegrees — относительный поворот головы к bodyYaw.",
      "При потере цели состояние очищается или плавно возвращается."
    ],
    checkpoints: [{ q: "Зачем вычитать bodyYaw?", options: ["Относительный поворот головы", "Cooldown", "Atlas"], answer: 0 }],
    task: fieldTask("Проверь F5", "Проверь цель сбоку, сверху, снизу, потерю цели и clientLook on/off.", 120)
  }),
  lesson({
    id: "framebuffer", level: 24, category: "shaders",
    title: "Framebuffer и GlowESP", subtitle: "Сущности в отдельной texture",
    difficulty: "Сложно", sourcePath: "src/main/java/com/sharno/module/impl/render/GlowEspModule.java",
    code: c`public boolean matches(Entity entity, PlayerEntity localPlayer,
        TargetsModule targets) {
    return this.enabled()
        && targets != null
        && targets.matches(entity, localPlayer);
}`,
    theory: [
      "Framebuffer — отдельная цель рендера. Capture → blur → composite.",
      "Размер должен следовать окну; старые GL-ресурсы освобождаются.",
      "Текущий GlowESP использует vanilla silhouette; framebuffer — следующий уровень."
    ],
    checkpoints: [{ q: "Зачем framebuffer?", options: ["Обработать выбранный слой", "Настройки", "Java"], answer: 0 }],
    task: fieldTask("Спроектируй проходы", "Опиши capture, blur, composite и resize.", 110)
  }),
  lesson({
    id: "glsl-uniforms", level: 25, category: "shaders",
    title: "GLSL и uniforms", subtitle: "Данные Java внутри fragment shader",
    sourcePath: "src/main/resources/assets/sharno/shaders/core/blur.fsh", code: snippets.shader,
    theory: [
      "uniform одинаков для всех пикселей draw call и передаётся из Java.",
      "vec2/vec3/vec4 — векторы, swizzle .xy/.rgb выбирает компоненты.",
      "ShaderToy/GLSL Sandbox требуют адаптации mainImage, iResolution, iTime и версии GLSL."
    ],
    checkpoints: [{ q: "Uniform меняется…", options: ["Сам для пикселя", "Из Java между draw calls", "Gradle"], answer: 1 }],
    task: codeTask("Сила эффекта", "Объяви uniform float Strength и умножь source.a на Strength.", c`uniform sampler2D Sampler0;
void main() {
    vec4 source = texture(Sampler0, uv);
}`, [
      { kind: "regex", value: "uniform\\s+float\\s+Strength\\s*;", message: "Объяви Strength." },
      { kind: "regex", value: "source\\.a\\s*\\*=\\s*Strength", message: "Умножь alpha." }
    ], c`uniform float Strength;
void main() {
    vec4 source = texture(Sampler0, uv);
    source.a *= Strength;
}`)
  }),
  lesson({
    id: "motion-blur", level: 26, category: "shaders",
    title: "Motion Blur", subtitle: "Предыдущая и текущая матрицы",
    difficulty: "Эксперт", sourcePath: "src/main/resources/assets/sharno/shaders/core/texture.fsh",
    code: c`captureCurrentMatrices();
shader.setPrevious(prevModelView, prevProjection, prevCamera);
renderMotionBlur();
prevModelView = new Matrix4f(currentModelView);
prevProjection = new Matrix4f(currentProjection);`,
    theory: [
      "Motion Blur сравнивает текущую и предыдущую camera/projection transform.",
      "Матрицы копируются в конце кадра; ссылка вместо копии разрушает сравнение.",
      "YouGame даёт схему HEAD/RETURN для 1.21.4, но signatures сверяются с Yarn."
    ],
    checkpoints: [{ q: "Почему new Matrix4f(current)?", options: ["Снимок значения", "Язык", "Attack"], answer: 0 }],
    task: fieldTask("План реализации", "Какие поля, два inject и проверки мира/resize/perspective нужны?", 130)
  }),
  lesson({
    id: "localization", level: 27, category: "product",
    title: "Локализация", subtitle: "Translation key вместо текста в Java",
    sourcePath: "src/main/resources/assets/sharno/lang/ru_ru.json", code: snippets.translation,
    theory: [
      "Fabric lang JSON связывает стабильный ключ и перевод.",
      "simple-translations 1.6 использует json-utils; 1.5 добавила JSON5/HJson и массивы блоков.",
      "Vanilla lang достаточно для малого клиента; библиотека нужна для расширенного форматирования."
    ],
    checkpoints: [{ q: "Что хранить в Java?", options: ["Translation key", "Только русский", "Скриншот"], answer: 0 }],
    task: codeTask("Три ключа", "Добавь ключи Aura, описания и Range.", "{\n}", [
      { kind: "contains", value: "\"module.sharno.aura\"", message: "Добавь имя Aura." },
      { kind: "contains", value: "\"module.sharno.aura.description\"", message: "Добавь описание." },
      { kind: "contains", value: "\"setting.sharno.range\"", message: "Добавь Range." }
    ], c`{
  "module.sharno.aura": "Аура",
  "module.sharno.aura.description": "Автоматически атакует цель",
  "setting.sharno.range": "Дистанция"
}`)
  }),
  lesson({
    id: "module-tags", level: 28, category: "product",
    title: "Теги модулей", subtitle: "Experimental, Visual и Server-specific",
    sourcePath: "src/main/java/com/sharno/module/Module.java",
    code: c`public enum ModuleTag {
    EXPERIMENTAL,
    VISUAL,
    SERVER_SPECIFIC
}`,
    theory: [
      "Enum Tag делает набор значений конечным и типобезопасным.",
      "Теги предупреждают пользователя о назначении и ограничениях.",
      "GUI отображает tag, но логика не зависит от цвета badge."
    ],
    checkpoints: [{ q: "Почему enum лучше String?", options: ["Компилятор проверяет значения", "GPU", "Packets"], answer: 0 }],
    task: codeTask("Два тега", "Объяви ModuleTag с EXPERIMENTAL и VISUAL.", c`public enum ModuleTag {
}`, [
      { kind: "contains", value: "EXPERIMENTAL", message: "Добавь EXPERIMENTAL." },
      { kind: "contains", value: "VISUAL", message: "Добавь VISUAL." }
    ], c`public enum ModuleTag {
    EXPERIMENTAL,
    VISUAL
}`)
  }),
  lesson({
    id: "testing-build", level: 29, category: "product",
    title: "Сборка и игровая проверка", subtitle: "compileJava не заменяет мир",
    difficulty: "Практика", sourcePath: "build.gradle",
    code: c`gradlew.bat clean build
gradlew.bat runClient`,
    theory: [
      "compileJava проверяет типы; build обрабатывает ресурсы и создаёт remapped jar.",
      "Игра проверяет timing, render state, input и packet flow.",
      "Матрица: меню/мир, F5/first person, enable/disable, смена мира, resize."
    ],
    checkpoints: [{ q: "Что не доказывает compileJava?", options: ["Компиляцию", "Корректность в игре", "Типы"], answer: 1 }],
    task: fieldTask("Чек-лист релиза", "Запиши clean build и минимум пять игровых проверок.", 130)
  }),
  lesson({
    id: "capstone", level: 30, category: "product",
    title: "Финальный проект", subtitle: "TargetInfo HUD по архитектуре Sharno",
    difficulty: "Финал", xp: 240, estimated: "45–90 мин",
    sourcePath: "src/main/java/com/sharno/gui/ClickGuiScreen.java",
    code: c`public final class TargetHudModule extends Module {
    private final BooleanSetting blur =
        add(new BooleanSetting("Blur", true));

    public void render(DrawContext context, float tickDelta) {
        // Render2D + MsdfFont.
    }
}`,
    theory: [
      "Финал объединяет Module, Setting, Render2D, MsdfFont, target и тестирование.",
      "Начни с прямоугольника, имени и health; добавляй animation и blur по одному.",
      "Используй узкий read-only accessor target, а не reflection."
    ],
    checkpoints: [{ q: "Как развивать HUD?", options: ["Сразу 500 строк", "Маленькими слоями", "Без null-check"], answer: 1 }],
    task: fieldTask("Защита проекта", "Опиши source target, state, settings, render order, animation и восемь тестов.", 190)
  })
];

const labs = [
  ["java", "Массивы и List", "Коллекция модулей и безопасный обход."],
  ["java", "Record и immutable state", "Rotation как маленькое неизменяемое значение."],
  ["fabric", "Category и GUI", "Фильтрация ModuleManager по enum."],
  ["fabric", "Key bindings", "PRESS, screen state и повторное переключение."],
  ["movement", "Velocity и input", "Намерение против фактического движения."],
  ["movement", "Sprint reset", "STOP_SPRINTING перед атакой."],
  ["render", "Scissor и clipping", "Ограничение списка панелью."],
  ["render", "Анимации ClickGUI", "Punch и Sharno easing."],
  ["fonts", "Fallback font", "Запасной atlas для glyph."],
  ["fonts", "Thickness MSDF", "Threshold и край символа."],
  ["mixins", "TAIL против HEAD", "Выбор точки по готовности данных."],
  ["mixins", "Mixin JSON аудит", "Package, class и client section."],
  ["combat", "Bounding Box", "Center против nearest point."],
  ["combat", "Shield breaker", "Hotbar/inventory swap и восстановление."],
  ["shaders", "Перенос ShaderToy", "iResolution, iTime и mainImage."],
  ["shaders", "Чёрный экран", "Sampler, blend, uniform и viewport."],
  ["product", "Иконка окна", "Window mixin и version-specific mappings."],
  ["product", "Документация модуля", "Контракт, ограничения и тест-матрица."]
];

labs.forEach(([category, title, note], index) => {
  lessons.push(lesson({
    id: `lab-${index + 31}`, level: index + 31, category, title, subtitle: note,
    difficulty: index > 11 ? "Сложно" : "Практика", xp: 60, estimated: "6–12 мин",
    sourcePath: category === "combat"
      ? "src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java"
      : category === "fonts"
        ? "src/main/java/com/sharno/render/font/MsdfFont.java"
        : category === "render"
          ? "src/main/java/com/sharno/gui/ClickGuiScreen.java"
          : "src/main/java/com/sharno/SharnoClient.java",
    code: category === "combat" ? snippets.auraAttack
      : category === "fonts" ? snippets.font
        : category === "render" ? snippets.render
          : snippets.module,
    theory: [
      note,
      "Найди соответствующий класс в проекте, прочитай публичный контракт и зависимости от Minecraft/Yarn.",
      "Сформулируй одно безопасное изменение, собери проект и проверь один наблюдаемый результат."
    ],
    task: fieldTask("Мини-исследование", "Запиши класс, входы/выходы, изменение и результат в игре.", 90)
  }));
});

export const sourceLibrary = [
  ["Java Core: термины", "https://yougame.biz/threads/317515/", "YouGame", "Уровни 1–4", "public/private, object, method, типы, if, switch, return, this и super."],
  ["Тени для HUD", "https://yougame.biz/threads/321768/", "YouGame", "Уровень 12", "Тень повторяет геометрию HUD-элемента."],
  ["GlowESP и Framebuffer", "https://yougame.biz/threads/325211/", "YouGame", "Уровень 24", "Capture сущностей, blur и composite."],
  ["Система языков", "https://yougame.biz/threads/334309/", "YouGame", "Уровень 27", "Ключи, загрузка и форматирование переводов."],
  ["simple-translations releases", "https://github.com/Ferra13671/simple-translations/releases", "GitHub", "Уровень 27", "1.6: json-utils; 1.5: JSON5/HJson и массивы блоков."],
  ["Теги для модулей", "https://yougame.biz/threads/333718/", "YouGame", "Уровень 28", "Enum-теги и server-specific функции."],
  ["Уведомление Mojang", "https://yougame.biz/threads/337300/", "YouGame", "Библиотека", "Version-specific ClientPacketListener; не копировать между mappings."],
  ["Shader в main menu", "https://yougame.biz/threads/315377/", "YouGame", "Уровень 25", "Адаптация resolution и uniform GLSL Sandbox."],
  ["Иконка и название окна", "https://yougame.biz/threads/377171/", "YouGame", "Лаборатория", "WindowMixin новой версии; signatures требуют проверки."],
  ["Motion Blur 1.21.4", "https://yougame.biz/threads/375800/", "YouGame", "Уровень 26", "Предыдущие matrices и WorldRenderer HEAD/RETURN."],
  ["KillAura SpookyTime", "https://yougame.biz/threads/373949/", "YouGame", "Уровень 22", "Distance/TPS factors, smoothing и GCD для сравнения."],
  ["Перенос shaders 1.21.4+", "https://yougame.biz/threads/386471/", "YouGame", "Уровень 25", "Uniforms, vectors, GLSL и ShaderToy pipeline."],
  ["Claude через сторонний proxy", "https://yougame.biz/threads/376161/", "Исключено", "Не используется", "Не относится к Minecraft-архитектуре и описывает обход платного API."]
].map(([title, url, kind, usedIn, note]) => ({ title, url, kind, usedIn, note }));

export const getLesson = (id) => lessons.find((item) => item.id === id) || lessons[0];
export const getCategoryLessons = (category) => lessons.filter((item) => item.category === category);
