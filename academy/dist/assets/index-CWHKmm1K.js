(function(){const e=document.createElement("link").relList;if(e&&e.supports&&e.supports("modulepreload"))return;for(const s of document.querySelectorAll('link[rel="modulepreload"]'))i(s);new MutationObserver(s=>{for(const r of s)if(r.type==="childList")for(const p of r.addedNodes)p.tagName==="LINK"&&p.rel==="modulepreload"&&i(p)}).observe(document,{childList:!0,subtree:!0});function a(s){const r={};return s.integrity&&(r.integrity=s.integrity),s.referrerPolicy&&(r.referrerPolicy=s.referrerPolicy),s.crossOrigin==="use-credentials"?r.credentials="include":s.crossOrigin==="anonymous"?r.credentials="omit":r.credentials="same-origin",r}function i(s){if(s.ep)return;s.ep=!0;const r=a(s);fetch(s.href,r)}})();const n=String.raw,f={java:{title:"Java Core",short:"Java",icon:"{}",color:"#ff7448",description:"Классы, методы, типы, условия и наследование."},fabric:{title:"Fabric & архитектура",short:"Fabric",icon:"Fx",color:"#7867e8",description:"Entrypoint, lifecycle, модули и настройки."},movement:{title:"Movement",short:"Move",icon:"⇧",color:"#19a878",description:"Input, Sprint и коррекция движения."},render:{title:"Render 2D",short:"Render",icon:"◫",color:"#ecaa24",description:"Builder API, HUD, тени, blur и цвета."},fonts:{title:"Шрифты MSDF",short:"Fonts",icon:"Aa",color:"#de4d86",description:"Атлас, glyph, kerning и свой шрифт."},mixins:{title:"Mixins & packets",short:"Mixin",icon:"@",color:"#448bd7",description:"Inject, Accessor, события и пакеты."},combat:{title:"Combat & KillAura",short:"Combat",icon:"⚔",color:"#e04444",description:"Цели, cooldown, критические удары и ротации."},shaders:{title:"Shaders & эффекты",short:"GLSL",icon:"✦",color:"#2a98a8",description:"Framebuffer, uniforms, glow и Motion Blur."},product:{title:"Качество клиента",short:"Ship",icon:"✓",color:"#6c7b42",description:"Локализация, тестирование и релиз."}},d={module:n`public abstract class Module {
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
}`,sprint:n`public final class SprintModule extends Module {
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
}`,setting:n`public abstract class Setting<T> {
    private final String name;
    private final BooleanSupplier visibility;
    private T value;

    public final T value() {
        return this.value;
    }

    public void set(T value) {
        this.value = Objects.requireNonNull(value, "value");
    }
}`,render:n`Render2D.rectangle()
    .size(width, height)
    .radius(8.0f)
    .color(background)
    .build()
    .render(matrix, x, y);`,font:n`MsdfFont font = MsdfFont.builder()
    .name("Biko")
    .data("biko")
    .atlas("biko")
    .build();

float titleWidth = font.getWidth("Sharno", 12.0f);`,mixin:n`@Mixin(Keyboard.class)
public final class KeyboardMixin {
    @Inject(method = "onKey", at = @At("TAIL"))
    private void sharno$handleModuleKey(
            long window, int keyCode, int scanCode,
            int action, int modifiers, CallbackInfo ci) {
        // Передаём физическое нажатие в ModuleManager.
    }
}`,auraTarget:n`Comparator<LivingEntity> comparator = switch (priority.value()) {
    case "Distance" -> Comparator.comparingDouble(
        entity -> nearestPoint(player, entity)
            .squaredDistanceTo(player.getEyePos()));
    case "Health" -> Comparator.comparingDouble(LivingEntity::getHealth);
    case "Angle" -> Comparator.comparingDouble(
        entity -> angleTo(player, entity));
    case "None" -> (first, second) -> 0;
    default -> throw new IllegalStateException();
};`,auraAttack:n`private boolean shouldAttack(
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
}`,rotation:n`Vec3d direction = aim.subtract(player.getEyePos());
float wantedYaw = MathHelper.wrapDegrees(
    (float) Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0F
);
float wantedPitch = (float) -Math.toDegrees(
    Math.atan2(direction.y, direction.horizontalLength())
);

velocityYaw += MathHelper.wrapDegrees(wantedYaw - currentYaw) * 0.095F;
velocityPitch += (wantedPitch - currentPitch) * 0.075F;`,packet:n`@Inject(method = "sendMovementPackets", at = @At("HEAD"))
private void sharno$sendAuraRotation(CallbackInfo ci) {
    PunchRotationController controller =
        PunchRotationController.instance();
    if (!controller.isRotating()
            || !PunchAuraModule.hasVisualRotation()) {
        return;
    }
    // На сервер уходит yaw/pitch активной ротации.
}`,shader:n`uniform sampler2D Sampler0;
uniform vec2 Resolution;
uniform float Radius;

void main() {
    vec2 uv = gl_FragCoord.xy / Resolution;
    vec4 source = texture(Sampler0, uv);
    fragColor = source;
}`,translation:n`{
  "module.sharno.sprint": "Спринт",
  "module.sharno.sprint.description": "Автоматически поддерживает бег",
  "setting.sharno.blur": "Размытие"
}`},o=t=>({sourcePath:"",difficulty:"База",xp:80,estimated:"8 мин",terms:[],checkpoints:[],...t}),h=(t,e,a,i,s)=>({type:"code",title:t,prompt:e,starter:a,checks:i,solution:s}),v=(t,e,a=70,i="Запиши рез��льтат...")=>({type:"field",title:t,prompt:e,minLength:a,placeholder:i}),w=(t,e,a,i)=>({type:"quiz",title:t,prompt:e,options:a,answer:i}),c=[o({id:"java-language-map",level:1,category:"java",title:"Карта языка Java",subtitle:"class, object, method, field и модификаторы",sourcePath:"src/main/java/com/sharno/module/Module.java",code:d.module,theory:["Класс — описание состояния и поведения. Объект — конкретный экземпляр класса. Module является базовым классом, SprintModule — конкретной р��ализацией.","Поле хранит состояние объекта, метод выполняет действие. private скрывает детали, public открывает контракт, protected разрешает работу наследникам.","int хранит целые числа, float/double — дробные, boolean — true/false, String — текст. Setting<T> применяет тип T к значению настройки."],terms:["class","object","method","field","public","private"],checkpoints:[{q:"Что является объектом?",options:["Описание класса","Экземпляр класса","Только main"],answer:1},{q:"Где доступен private-метод?",options:["Во всём проекте","Только в своём классе","Только в mixin"],answer:1}],task:h("Собери безопасный метод","Создай private-метод canRun, который возвращает boolean true.",`// Напиши метод здесь
`,[{kind:"contains",value:"private",message:"Нужен private."},{kind:"regex",value:"boolean\\s+canRun\\s*\\(",message:"Метод canRun должен возвращать boolean."},{kind:"regex",value:"return\\s+true\\s*;",message:"Верни true."}],n`private boolean canRun() {
    return true;
}`)}),o({id:"java-branches",level:2,category:"java",title:"Условия и ранний return",subtitle:"Безопасные проверки Minecraft-состояния",sourcePath:"src/main/java/com/sharno/module/impl/movement/SprintModule.java",code:d.sprint,theory:["if выполняет блок при истинном условии. В клиентском коде полезен ранний return: сначала отсекаются невозможные состояния, затем читается основной сценарий.","player == null и world == null возможны в меню, при входе на сервер и выходе из мира.","Операторы && и || замыкаются: правая часть вычисляется только при необходимости."],checkpoints:[{q:"Зачем п��оверять player == null?",options:["Для FPS","Чтобы избежать NullPointerException","Для Gradle"],answer:1}],task:h("Защити tick","Добавь ранний return, если client.player равен null.",n`protected void onTick(MinecraftClient client) {
    // проверка здесь
    ClientPlayerEntity player = client.player;
}`,[{kind:"regex",value:"if\\s*\\(\\s*client\\.player\\s*==\\s*null\\s*\\)",message:"Проверь client.player == null."},{kind:"regex",value:"return\\s*;",message:"Останови метод через return."}],n`protected void onTick(MinecraftClient client) {
    if (client.player == null) return;
    ClientPlayerEntity player = client.player;
}`)}),o({id:"java-inheritance",level:3,category:"java",title:"Наследование и override",subtitle:"Как Module задаёт единый lifecycle",sourcePath:"src/main/java/com/sharno/module/impl/movement/SprintModule.java",code:d.sprint,theory:["extends связывает подкласс с базовым классом. SprintModule получает enabled, keyBind и tick из Module, но определяет onTick.","@Override заставляет компилятор проверить сигнатуру родительского метода.","super(...) вызывает конструктор родителя и передаёт имя, описание и категорию."],checkpoints:[{q:"Что проверяет @Override?",options:["Цвет","Родительскую сигнатуру","Mixin JSON"],answer:1}],task:h("Скелет модуля","Объяви final DemoModule extends Module и вызови super с Category.MISC.",n`public final class DemoModule {
    public DemoModule() {
    }
}`,[{kind:"regex",value:"class\\s+DemoModule\\s+extends\\s+Module",message:"Наследуйся от Module."},{kind:"regex",value:"super\\s*\\([^;]*Category\\.MISC[^;]*\\)",message:"Передай Category.MISC."}],n`public final class DemoModule extends Module {
    public DemoModule() {
        super("Demo", "Учебный модуль.", Category.MISC);
    }
}`)}),o({id:"java-generics",level:4,category:"java",title:"Generics на настройках",subtitle:"Почему Setting<Boolean> не принимает String",sourcePath:"src/main/java/com/sharno/module/setting/Setting.java",code:d.setting,theory:["Generic T — параметр типа. Setting<Boolean> хранит Boolean, NumberSetting — Double, ModeSetting — String.",'Компилятор не позволит booleanSetting.set("yes"). Ошибка ловится до запуска игры.',"BooleanSupplier отвечает за динамическую видимость настройки."],checkpoints:[{q:"Что означает T?",options:["Тик","Параметр типа","Текстура"],answer:1}],task:h("Типизированная настройка","Создай BooleanSetting Safe sprint со значением true.","private final BooleanSetting safeSprint =",[{kind:"contains",value:"new BooleanSetting",message:"Создай BooleanSetting."},{kind:"regex",value:'"Safe sprint"\\s*,\\s*true',message:"Передай имя и true."}],n`private final BooleanSetting safeSprint =
    new BooleanSetting("Safe sprint", true);`)}),o({id:"fabric-entrypoint",level:5,category:"fabric",title:"Entrypoint Fabric",subtitle:"Где начинается жизнь клиента",sourcePath:"src/main/java/com/sharno/SharnoClient.java",code:n`public final class SharnoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MODULES.register(new PunchAuraModule());
        MODULES.register(new SprintModule());
        MODULES.register(new FullbrightModule());
    }
}`,theory:["ClientModInitializer вызывается Fabric Loader после загрузки клиента.","fabric.mod.json связывает идентификатор ��ода с полным именем entrypoint-класса.","Регистрация в одном ModuleManager даёт GUI и hotkeys единый источник данных."],checkpoints:[{q:"Кто вызывает onInitializeClient?",options:["Игрок","Fabric Loader","Aura"],answer:1}],task:h("Зарегистрируй модуль","Добавь DemoModule в MODULES.",n`public void onInitializeClient() {
}`,[{kind:"regex",value:"MODULES\\.register\\s*\\(\\s*new\\s+DemoModule",message:"Используй MODULES.register(new DemoModule())."}],n`public void onInitializeClient() {
    MODULES.register(new DemoModule());
}`)}),o({id:"module-lifecycle",level:6,category:"fabric",title:"Жизненный цикл модуля",subtitle:"enable, disable, preTick и tick",sourcePath:"src/main/java/com/sharno/module/Module.java",code:d.module,theory:["setEnabled вызывает onEnable/onDisable ровно при смене состояния. Здесь сбрасывают таймеры.","preTick вызывается на START_CLIENT_TICK, tick — на END_CLIENT_TICK.","Публичные tick/preTick final, поэтому модуль не обходит проверку enabled."],checkpoints:[{q:"Где сбрасывать временное состояние?",options:["onEnable/onDisable","getName","shader"],answer:0}],task:w("Выбери фазу","Когда Aura готовит ротаци�� до обычного movement packet?",["После мира","В preTick","В GUI"],1)}),o({id:"settings-system",level:7,category:"fabric",title:"Система настроек",subtitle:"Boolean, Mode, Number, Color и Group",sourcePath:"src/main/java/com/sharno/module/setting/NumberSetting.java",code:n`private final NumberSetting range =
    new NumberSetting("Attack range", 3.0D, 0.0D, 6.0D, 0.05D);

private final ModeSetting priority =
    new ModeSetting("Priority", "Distance",
        "Distance", "Health", "Angle", "None");`,theory:["Настройка отделяет данные модуля от ClickGUI. GUI читает общий settings().","NumberSetting ограничивает min/max и шаг. ModeSetting принимает только известный mode.","GroupSetting разделяет большую Aura на Targets, Rotation и Combat."],checkpoints:[{q:"Зачем NumberSetting step?",options:["Цвет","Дискретное изменение","Packet"],answer:1}],task:h("Диапазон скорости","Создай Speed: 1.0, min 0.1, max 2.0, step 0.1.","private final NumberSetting speed =",[{kind:"contains",value:"new NumberSetting",message:"Используй NumberSetting."},{kind:"regex",value:'"Speed"\\s*,\\s*1\\.0D?\\s*,\\s*0\\.1D?\\s*,\\s*2\\.0D?\\s*,\\s*0\\.1D?',message:"Проверь параметры."}],n`private final NumberSetting speed =
    new NumberSetting("Speed", 1.0D, 0.1D, 2.0D, 0.1D);`)}),o({id:"sprint-first-module",level:8,category:"movement",title:"Sprint: первый игровой модуль",subtitle:"От идеи до проверки в мире",difficulty:"Практика",sourcePath:"src/main/java/com/sharno/module/impl/movement/SprintModule.java",code:d.sprint,theory:["Sprint проверяет input, еду, коллизии, воду, sneak и использование предмета.","Aura временно запрещает автоматический sprint через shouldSuppressSprint().","Проверь одиночный мир: движение, стену, воду и использование еды."],checkpoints:[{q:"Почему hunger > 6?",options:["Vanilla survival sprint","Рендер","GCD"],answer:0}],task:v("Проверь в игре","Включи Sprint и опиши обычный бег, использование еды и столкновение со стеной.",70,`Обычный бег: ...
Еда: ...
Стена: ...`)}),o({id:"movement-input",level:9,category:"movement",title:"Input и направление",subtitle:"forward, sideways и velocity",sourcePath:"src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java",code:n`float forward = player.input.movementForward;
float sideways = player.input.movementSideways;
if (forward == 0.0F && sideways == 0.0F) {
    return;
}`,theory:["Input хранит намерение пользователя, velocity — фактическое движение.","movementForward и movementSideways нужны для коррекции при silent rotation.","Не изменяй input без причины: несколько модулей читают его в одном тике."],checkpoints:[{q:"Input — это…",options:["Намерение управления","Серверная позиция","Текстура"],answer:0}],task:h("Остановись без input","Добавь return, если forward и sideways равны нулю.",n`float forward = player.input.movementForward;
float sideways = player.input.movementSideways;`,[{kind:"regex",value:"forward\\s*==\\s*0\\.0F\\s*&&\\s*sideways\\s*==\\s*0\\.0F",message:"Проверь обе оси."},{kind:"regex",value:"return\\s*;",message:"Добавь return."}],n`if (forward == 0.0F && sideways == 0.0F) {
    return;
}`)}),o({id:"movement-correction",level:10,category:"movement",title:"Коррекция движения",subtitle:"Сохраняем вектор при silent yaw",difficulty:"Средне",sourcePath:"src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java",code:n`for (float f = -1.0F; f <= 1.0F; f++) {
    for (float s = -1.0F; s <= 1.0F; s++) {
        if (f == 0.0F && s == 0.0F) continue;
        float difference = Math.abs(MathHelper.wrapDegrees(
            (float) (targetAngle - candidateAngle)
        ));
    }
}`,theory:["Серверный yaw может отличаться от камеры, и привычный forward станет движением под другим углом.","Алгоритм перебирает восемь направлений и выбирает минимальную разницу углов.","wrapDegrees корректно обрабатывает переход через 360°."],checkpoints:[{q:"Зачем wrapDegrees?",options:["Цвет","Кратчайшая разница углов","Inventory"],answer:1}],task:v("Объясни алгоритм","Почему перебор восьми направлений сохраняет исходный вектор движения?",90)}),o({id:"render-builder",level:11,category:"render",title:"Builder API рендера",subtitle:"Render2D.rectangle(), состояние и build()",sourcePath:"src/main/java/com/sharno/render/Render2D.java",code:d.render,theory:["Builder собирает параметры примитива по шагам и заменяет длинный метод из многих аргументов.","Render2D — фабрика Rectangle, Border, Text, Texture и Blur builders.","После build() renderer получает matrix и позицию."],checkpoints:[{q:"Что делает build()?",options:["Запускает игру","Создаёт renderer","Компилирует Gradle"],answer:1}],task:h("Карточка HUD","Собери rectangle size(width,height) с radius 6.",n`Render2D.rectangle()
    // параметры
    .build();`,[{kind:"regex",value:"\\.size\\s*\\(\\s*width\\s*,\\s*height",message:"Добавь size(width, height)."},{kind:"regex",value:"\\.radius\\s*\\(\\s*6",message:"Добавь radius(6)."}],n`Render2D.rectangle()
    .size(width, height)
    .radius(6.0f)
    .build();`)}),o({id:"render-shadow",level:12,category:"render",title:"Тень, glow и blur",subtitle:"Эффект повторяет геометрию элемента",sourcePath:"src/main/java/com/sharno/render/builder/impl/BlurBuilder.java",code:n`Render2D.blur()
    .size(width, height)
    .radius(10.0f)
    .strength(0.85f)
    .build()
    .render(matrix, x, y);

// Затем основной прямоугольник и текст.`,theory:["Статья YouGame показывает drawShadow с теми же x, y, width и height, что у HUD.","В Sharno используй существующие BlurBuilder и BorderBuilder, а не чужую сигнатуру.","Порядок: тень/blur → фон → текст."],checkpoints:[{q:"Что рисовать первым?",options:["Текст","Тень/blur","Tooltip"],answer:1}],task:v("Визуальная проверка","Добавь тень к тестовой карточке и проверь края, radius и читаемость.",70)}),o({id:"render-colors",level:13,category:"render",title:"Цвет и альфа",subtitle:"ARGB, прозрачность и контраст",sourcePath:"src/main/java/com/sharno/render/builder/state/QuadColorState.java",code:n`int alpha = 220;
int red = 24;
int green = 27;
int blue = 31;
int argb = (alpha << 24) | (red << 16) | (green << 8) | blue;`,theory:["ARGB упаковывает четыре байта в int. Alpha 0 прозрачна, 255 непрозрачна.","UI требует контраста текста, фона и hover/active.","QuadColorState позволяет передать несколько угловых цветов."],checkpoints:[{q:"Что задаёт alpha?",options:["Прозрачность","Ширину","Yaw"],answer:0}],task:h("Полупрозрачный фон","Собери ARGB с alpha 180 и RGB 20,24,30.","int color =",[{kind:"contains",value:"180 << 24",message:"Упакуй alpha."},{kind:"contains",value:"20 << 16",message:"Упакуй red."},{kind:"contains",value:"24 << 8",message:"Упакуй green."}],"int color = (180 << 24) | (20 << 16) | (24 << 8) | 30;")}),o({id:"font-atlas",level:14,category:"fonts",title:"Что такое MSDF-атлас",subtitle:"Glyph, UV и метрики",sourcePath:"src/main/java/com/sharno/render/font/MsdfFont.java",code:d.font,theory:["Атлас объединяет glyph в одну texture. JSON описывает области и метрики.","MSDF хранит расстояние до контура в цветовых каналах и даёт чёткий край на разных размерах.","canRender проверяет наличие unicode glyph до рендера."],checkpoints:[{q:"Что связывает JSON?",options:["Glyph и область атласа","Сервер и клиент","Aura и Sprint"],answer:0}],task:w("Найди причину квадрата","Русская буква пустая. Что проверить первым?",["Attack speed","Unicode glyph в JSON/атласе","Sprint"],1)}),o({id:"font-builder",level:15,category:"fonts",title:"Добавляем свой шрифт",subtitle:"От TTF до assets/sharno/fonts",difficulty:"Практика",sourcePath:"src/main/java/com/sharno/render/font/MsdfFont.java",code:d.font,theory:["Builder.data/atlas ожидают assets/sharno/fonts/<name>.json и .png.","name — метаданные; data и atlas должны совпасть с файлами.","Проверяй ��атиницу, кириллицу, цифры, знаки и kerning на размерах 8/14/24."],checkpoints:[{q:"Куда положить biko.png?",options:["assets/sharno/fonts","Корень диска","src/test"],answer:0}],task:v("Проверь шрифт в игре","Выведи «Sharno: Привет 123!» на размерах 8/14/24 и опиши чёткость и glyph.",90)}),o({id:"font-kerning",level:16,category:"fonts",title:"Kerning и ширина",subtitle:"Почему AV уже, чем A + V",sourcePath:"src/main/java/com/sharno/render/font/MsdfFont.java",code:n`Map<Integer, Float> kerning = this.kernings.get(prevChar);
if (kerning != null) {
    width += kerning.getOrDefault(currentChar, 0.0f) * size;
}
width += glyph.getWidth(size);`,theory:["Kerning корректирует расстояние конкретной пары glyph.","getWidth и applyGlyphs обязаны применять одинаковую логику.","Иначе центрирование и clipping будут ошибаться."],checkpoints:[{q:"Kerning относится к…",options:["Паре glyph","Packet","Категории"],answer:0}],task:v("Тест метрик","Сравни getWidth для AV, AA и «Привет», затем проверь центрирование.",60)}),o({id:"mixin-basics",level:17,category:"mixins",title:"Основы Mixin",subtitle:"Inject и точки входа",sourcePath:"src/main/java/com/sharno/mixin/KeyboardMixin.java",code:d.mixin,theory:["Mixin меняет загруженный Minecraft-класс без редактирования jar.","@Inject задаёт method и @At. CallbackInfo отменяет выполнение только при cancellable.","Префикс sharno$ снижает риск конфликтов."],checkpoints:[{q:"Что указывает @At?",options:["Точку внедрения","Категорию","Java-версию"],answer:0}],task:h("Inject в конец","Напиши @Inject для tick в TAIL.","// аннотация",[{kind:"regex",value:'@Inject\\s*\\(\\s*method\\s*=\\s*"tick"[^)]*@At\\s*\\(\\s*"TAIL"',message:"Укажи tick и TAIL."}],'@Inject(method = "tick", at = @At("TAIL"))')}),o({id:"mixin-accessor",level:18,category:"mixins",title:"Accessor и private-поля",subtitle:"Connection без reflection",sourcePath:"src/main/java/com/sharno/mixin/ClientCommonNetworkHandlerAccessor.java",code:n`@Mixin(ClientCommonNetworkHandler.class)
public interface ClientCommonNetworkHandlerAccessor {
    @Accessor("connection")
    ClientConnection sharno$getConnection();
}`,theory:["Accessor — типобезопасный мост к private-полю целевого класса.","Он лучше reflection и проверяется mappings при сборке.","Accessor обязательно регистрируется в sharno.mixins.json."],checkpoints:[{q:"Где регистрируется accessor?",options:["Mixin JSON","Lang JSON","Shader JSON"],answer:0}],task:w("Безопасное обновление","После смены версии accessor не компилируется. Первый шаг?",["Удалить проверку","Проверить Yarn mappings и имя поля","Sleep"],1)}),o({id:"packet-flow",level:19,category:"mixins",title:"Жизнь packet",subtitle:"Client → connection → server",difficulty:"Средне",sourcePath:"src/main/java/com/sharno/mixin/ClientPlayerEntityMixin.java",code:d.packet,theory:["PlayerMoveC2SPacket сообщает позицию, look и ground-state.","Silent rotation может менять packet, не меняя камеру.","Дублирующиеся пакеты создают трафик и риск рассинхронизации."],checkpoints:[{q:"C2S означает…",options:["Client to Server","Color to Shader","Class to String"],answer:0}],task:v("Проследи поток","Опиши путь SpookyTimeRotation → controller → mixin → packet → F5 renderer.",110)}),o({id:"aura-targets",level:20,category:"combat",title:"KillAura: выбор цели",subtitle:"Фильтр раньше сортировки",sourcePath:"src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java",code:d.auraTarget,theory:["Aura исключает себя, мёртвых, armor stands и сущности вне aim range.","Сортировка не заменяет фильтрацию: ближайшая сущность может быть неподходящей.","Distance, Health и Angle реализованы как Comparator."],checkpoints:[{q:"Что выполняется первым?",options:["Атака","Фильтрация целей","Шрифт"],answer:1}],task:h("Приоритет здоровья","Напиши Comparator по getHealth.","Comparator<LivingEntity> comparator =",[{kind:"contains",value:"Comparator.comparingDouble",message:"Используй comparingDouble."},{kind:"contains",value:"LivingEntity::getHealth",message:"Передай getHealth."}],"Comparator<LivingEntity> comparator = Comparator.comparingDouble(LivingEntity::getHealth);")}),o({id:"aura-attack",level:21,category:"combat",title:"KillAura: окно атаки",subtitle:"Cooldown, range, raycast и critical gate",difficulty:"Сложно",sourcePath:"src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java",code:d.auraAttack,theory:["Атака разрешается после nextAttackAt и восстановления vanilla cooldown.","Raycast проверяет пересечение активной ротации с bounding box цели.","Critical gate учитывает ground, fallDistance, скорость Y, воду, lava, эффекты и elytra."],checkpoints:[{q:"Что делает raycast?",options:["Пересечение луча и цели","Шрифт","Jar"],answer:0}],task:v("Матрица тестов Aura","Проверь ground, падение, воду, еду, стену и разные range. Запиши каждый результат.",150,`Ground: ...
Падение: ...
Вода: ...`)}),o({id:"aura-rotations",level:22,category:"combat",title:"SpookyTime: математика",subtitle:"atan2, delta, velocity, GCD и prediction",difficulty:"Эксперт",sourcePath:"src/main/java/com/sharno/module/impl/combat/PunchSpookyTimeRotation.java",code:d.rotation,theory:["Yaw вычисляется через atan2(z,x) − 90°, pitch — atan2(y,horizontalLength).","velocityYaw/velocityPitch дают инерцию: ошибка ускоряет, damping стабилизирует.","YouGame показывает альтернативу с distanceFactor и TPS. Сравнивай идеи, не вставляй код вслепую."],checkpoints:[{q:"Зачем atan2?",options:["Угол с учётом квадранта","Texture","Hunger"],answer:0},{q:"Damping делает…",options:["Gradle","Гасит угловую скорость","Сервер"],answer:1}],task:v("Лаборатория коэффициентов","На копии измени 0.095 и 0.82 по одному. Опиши overshoot, захват и дрожание.",130)}),o({id:"aura-f5",level:23,category:"combat",title:"Server look и F5",subtitle:"Одна ротация — два потребителя",difficulty:"Сложно",sourcePath:"src/main/java/com/sharno/mixin/LivingEntityRendererMixin.java",code:n`state.yawDegrees = MathHelper.wrapDegrees(
    PunchAuraModule.visualYaw() - state.bodyYaw
);
state.pitch = PunchAuraModule.visualPitch();`,theory:["Controller хранит ротацию, packet mixin отправляет её серверу, renderer mixin применяет к модели.","yawDegrees — относительный поворот головы к bodyYaw.","При потере цели состояние очищается или плавно возвращается."],checkpoints:[{q:"Зачем вычитать bodyYaw?",options:["Относительный поворот головы","Cooldown","Atlas"],answer:0}],task:v("Проверь F5","Проверь цель сбоку, сверху, снизу, потерю цели и clientLook on/off.",120)}),o({id:"framebuffer",level:24,category:"shaders",title:"Framebuffer и GlowESP",subtitle:"Сущности в отдельной texture",difficulty:"Сложно",sourcePath:"src/main/java/com/sharno/module/impl/render/GlowEspModule.java",code:n`public boolean matches(Entity entity, PlayerEntity localPlayer,
        TargetsModule targets) {
    return this.enabled()
        && targets != null
        && targets.matches(entity, localPlayer);
}`,theory:["Framebuffer — отдельная цель рендера. Capture → blur → composite.","Размер должен следовать окну; старые GL-ресурсы освобождаются.","Текущий GlowESP использует vanilla silhouette; framebuffer — следующий уровень."],checkpoints:[{q:"Зачем framebuffer?",options:["Обработать выбранный слой","Настройки","Java"],answer:0}],task:v("Спроектируй проходы","Опиши capture, blur, composite и resize.",110)}),o({id:"glsl-uniforms",level:25,category:"shaders",title:"GLSL и uniforms",subtitle:"Данные Java внутри fragment shader",sourcePath:"src/main/resources/assets/sharno/shaders/core/blur.fsh",code:d.shader,theory:["uniform одинаков для всех пикселей draw call и передаётся из Java.","vec2/vec3/vec4 — векторы, swizzle .xy/.rgb выбирает компоненты.","ShaderToy/GLSL Sandbox требуют адаптации mainImage, iResolution, iTime и версии GLSL."],checkpoints:[{q:"Uniform меняется…",options:["Сам для пикселя","Из Java между draw calls","Gradle"],answer:1}],task:h("Сила эффекта","Объяви uniform float Strength и умножь source.a на Strength.",n`uniform sampler2D Sampler0;
void main() {
    vec4 source = texture(Sampler0, uv);
}`,[{kind:"regex",value:"uniform\\s+float\\s+Strength\\s*;",message:"Объяви Strength."},{kind:"regex",value:"source\\.a\\s*\\*=\\s*Strength",message:"Умножь alpha."}],n`uniform float Strength;
void main() {
    vec4 source = texture(Sampler0, uv);
    source.a *= Strength;
}`)}),o({id:"motion-blur",level:26,category:"shaders",title:"Motion Blur",subtitle:"Предыдущая и текущая матрицы",difficulty:"Эксперт",sourcePath:"src/main/resources/assets/sharno/shaders/core/texture.fsh",code:n`captureCurrentMatrices();
shader.setPrevious(prevModelView, prevProjection, prevCamera);
renderMotionBlur();
prevModelView = new Matrix4f(currentModelView);
prevProjection = new Matrix4f(currentProjection);`,theory:["Motion Blur сравнивает текущую и предыдущую camera/projection transform.","Матрицы копируются в конце кадра; ссылка вместо копии разрушает сравнение.","YouGame даёт схему HEAD/RETURN для 1.21.4, но signatures сверяются с Yarn."],checkpoints:[{q:"Почему new Matrix4f(current)?",options:["Снимок значения","Язык","Attack"],answer:0}],task:v("План реализации","Какие поля, два inject и проверки мира/resize/perspective нужны?",130)}),o({id:"localization",level:27,category:"product",title:"Локализация",subtitle:"Translation key вместо текста в Java",sourcePath:"src/main/resources/assets/sharno/lang/ru_ru.json",code:d.translation,theory:["Fabric lang JSON связывает стабильный ключ и перевод.","simple-translations 1.6 использует json-utils; 1.5 добавила JSON5/HJson и массивы блоков.","Vanilla lang достаточно для малого клиента; библиотека нужна для расширенного форматирования."],checkpoints:[{q:"Что хранить в Java?",options:["Translation key","Только русский","Скриншот"],answer:0}],task:h("Три ключа","Добавь ключи Aura, описания и Range.",`{
}`,[{kind:"contains",value:'"module.sharno.aura"',message:"Добавь имя Aura."},{kind:"contains",value:'"module.sharno.aura.description"',message:"Добавь описание."},{kind:"contains",value:'"setting.sharno.range"',message:"Добавь Range."}],n`{
  "module.sharno.aura": "Аура",
  "module.sharno.aura.description": "Автоматически атакует цель",
  "setting.sharno.range": "Дистанция"
}`)}),o({id:"module-tags",level:28,category:"product",title:"Теги модулей",subtitle:"Experimental, Visual и Server-specific",sourcePath:"src/main/java/com/sharno/module/Module.java",code:n`public enum ModuleTag {
    EXPERIMENTAL,
    VISUAL,
    SERVER_SPECIFIC
}`,theory:["Enum Tag делает набор значений конечным и типобезопасным.","Теги предупреждают пользователя о назначении и ограничениях.","GUI отображает tag, но логика не зависит от цвета badge."],checkpoints:[{q:"Почему enum лучше String?",options:["Компилятор проверяет значения","GPU","Packets"],answer:0}],task:h("Два тега","Объяви ModuleTag с EXPERIMENTAL и VISUAL.",n`public enum ModuleTag {
}`,[{kind:"contains",value:"EXPERIMENTAL",message:"Добавь EXPERIMENTAL."},{kind:"contains",value:"VISUAL",message:"Добавь VISUAL."}],n`public enum ModuleTag {
    EXPERIMENTAL,
    VISUAL
}`)}),o({id:"testing-build",level:29,category:"product",title:"Сборка и игровая проверка",subtitle:"compileJava не заменяет мир",difficulty:"Практика",sourcePath:"build.gradle",code:n`gradlew.bat clean build
gradlew.bat runClient`,theory:["compileJava проверяет типы; build обрабатывает ресурсы и создаёт remapped jar.","Игра проверяет timing, render state, input и packet flow.","Матрица: меню/мир, F5/first person, enable/disable, смена мира, resize."],checkpoints:[{q:"Что не доказывает compileJava?",options:["Компиляцию","Корректность в игре","Типы"],answer:1}],task:v("Чек-лист релиза","Запиши clean build и минимум пять игровых проверок.",130)}),o({id:"capstone",level:30,category:"product",title:"Финальный проект",subtitle:"TargetInfo HUD по архитектуре Sharno",difficulty:"Финал",xp:240,estimated:"45–90 мин",sourcePath:"src/main/java/com/sharno/gui/ClickGuiScreen.java",code:n`public final class TargetHudModule extends Module {
    private final BooleanSetting blur =
        add(new BooleanSetting("Blur", true));

    public void render(DrawContext context, float tickDelta) {
        // Render2D + MsdfFont.
    }
}`,theory:["Финал объединяет Module, Setting, Render2D, MsdfFont, target и тестирование.","Начни с прямоугольника, имени и health; добавляй animation и blur по одному.","Используй узкий read-only accessor target, а не reflection."],checkpoints:[{q:"Как развивать HUD?",options:["Сразу 500 строк","Маленькими слоями","Без null-check"],answer:1}],task:v("Защита проекта","Опиши source target, state, settings, render order, animation и восемь тестов.",190)})],q=[["java","Массивы и List","Коллекция модулей и безопасный обход."],["java","Record и immutable state","Rotation как маленькое неизменяемое значение."],["fabric","Category и GUI","Фильтрация ModuleManager по enum."],["fabric","Key bindings","PRESS, screen state и повторное переключение."],["movement","Velocity и input","Намерение против фактического движения."],["movement","Sprint reset","STOP_SPRINTING перед атакой."],["render","Scissor и clipping","Ограничение списка панелью."],["render","Анимации ClickGUI","Punch и Sharno easing."],["fonts","Fallback font","Запасной atlas для glyph."],["fonts","Thickness MSDF","Threshold и край символа."],["mixins","TAIL против HEAD","Выбор точки по готовности данных."],["mixins","Mixin JSON аудит","Package, class и client section."],["combat","Bounding Box","Center против nearest point."],["combat","Shield breaker","Hotbar/inventory swap и восстановление."],["shaders","Перенос ShaderToy","iResolution, iTime и mainImage."],["shaders","Чёрный экран","Sampler, blend, uniform и viewport."],["product","Иконка окна","Window mixin и version-specific mappings."],["product","Документация модуля","Контракт, ограничения и тест-матрица."]];q.forEach(([t,e,a],i)=>{c.push(o({id:`lab-${i+31}`,level:i+31,category:t,title:e,subtitle:a,difficulty:i>11?"Сложно":"Практика",xp:60,estimated:"6–12 мин",sourcePath:t==="combat"?"src/main/java/com/sharno/module/impl/combat/PunchAuraModule.java":t==="fonts"?"src/main/java/com/sharno/render/font/MsdfFont.java":t==="render"?"src/main/java/com/sharno/gui/ClickGuiScreen.java":"src/main/java/com/sharno/SharnoClient.java",code:t==="combat"?d.auraAttack:t==="fonts"?d.font:t==="render"?d.render:d.module,theory:[a,"Найди соответствующий класс в проекте, прочитай публичный контракт и зависимости от Minecraft/Yarn.","Сформулируй одно безопасное изменение, собери проект и проверь один наблюдаемый результат."],task:v("Мини-исследование","Запиши класс, входы/выходы, изменение и результат в игре.",90)}))});const F=[["Java Core: термины","https://yougame.biz/threads/317515/","YouGame","Уровни 1–4","public/private, object, method, типы, if, switch, return, this и super."],["Тени для HUD","https://yougame.biz/threads/321768/","YouGame","Уровень 12","Тень повторяет геометрию HUD-элемента."],["GlowESP и Framebuffer","https://yougame.biz/threads/325211/","YouGame","Уровень 24","Capture сущностей, blur и composite."],["Система языков","https://yougame.biz/threads/334309/","YouGame","Уровень 27","Ключи, загрузка и форматирование переводов."],["simple-translations releases","https://github.com/Ferra13671/simple-translations/releases","GitHub","Уровень 27","1.6: json-utils; 1.5: JSON5/HJson и массивы блоков."],["Теги для модулей","https://yougame.biz/threads/333718/","YouGame","Уровень 28","Enum-теги и server-specific функции."],["Уведомление Mojang","https://yougame.biz/threads/337300/","YouGame","Библиотека","Version-specific ClientPacketListener; не копировать между mappings."],["Shader в main menu","https://yougame.biz/threads/315377/","YouGame","Уровень 25","Адаптация resolution и uniform GLSL Sandbox."],["Иконка и название окна","https://yougame.biz/threads/377171/","YouGame","Лаборатория","WindowMixin новой версии; signatures требуют проверки."],["Motion Blur 1.21.4","https://yougame.biz/threads/375800/","YouGame","Уровень 26","Предыдущие matrices и WorldRenderer HEAD/RETURN."],["KillAura SpookyTime","https://yougame.biz/threads/373949/","YouGame","Уровень 22","Distance/TPS factors, smoothing и GCD для сравнения."],["Перенос shaders 1.21.4+","https://yougame.biz/threads/386471/","YouGame","Уровень 25","Uniforms, vectors, GLSL и ShaderToy pipeline."],["Claude через сторонний proxy","https://yougame.biz/threads/376161/","Исключено","Не используется","Не относится к Minecraft-архитектуре и описывает обход платного API."]].map(([t,e,a,i,s])=>({title:t,url:e,kind:a,usedIn:i,note:s})),G=t=>c.find(e=>e.id===t)||c[0],R=document.querySelector("#app"),P="sharno-academy-progress-v1",C={completed:[],drafts:{},activeLesson:c[0].id,streak:1,lastVisit:new Date().toISOString().slice(0,10)};let u=N(),b=location.hash.slice(1)||"map",M="",y="all";function N(){try{const t=JSON.parse(localStorage.getItem(P)||"{}"),e=new Date().toISOString().slice(0,10),a=new Date(Date.now()-864e5).toISOString().slice(0,10),i=t.lastVisit===a?(t.streak||0)+1:t.lastVisit===e&&t.streak||1;return{...C,...t,streak:i,lastVisit:e}}catch{return{...C}}}function k(){localStorage.setItem(P,JSON.stringify(u))}function l(t=""){return String(t).replaceAll("&","&amp;").replaceAll("<","&lt;").replaceAll(">","&gt;").replaceAll('"',"&quot;")}function A(){const t=new Set(u.completed),e=c.filter(a=>t.has(a.id)).reduce((a,i)=>a+i.xp,0);return{count:t.size,percent:Math.round(t.size/c.length*100),xp:e,rank:e<500?"Новичок":e<1500?"Моддер":e<3e3?"Клиентщик":"Архитектор"}}function z(t){return t===0||u.completed.includes(c[t-1].id)||u.completed.includes(c[t].id)}function $(t){location.hash=t}function S(t){const e=A();R.innerHTML=`
    <div class="app-shell">
      <header class="topbar">
        <button class="brand" data-route="map" aria-label="На карту курса">
          <span class="brand-cube"><i></i><i></i><i></i></span>
          <span>Sharno <b>Academy</b></span>
        </button>
        <nav class="topnav" aria-label="Основная навигация">
          <button class="${b==="map"?"active":""}" data-route="map">Карта</button>
          <button class="${b==="catalog"?"active":""}" data-route="catalog">Каталог</button>
          <button class="${b==="sources"?"active":""}" data-route="sources">Источники</button>
        </nav>
        <div class="profile">
          <span class="streak" title="Серия дней">🔥 ${u.streak}</span>
          <span class="xp">${e.xp} XP</span>
          <span class="avatar">A</span>
        </div>
      </header>
      <aside class="sidebar">
        <div class="side-progress">
          <div class="side-progress-label"><span>${e.rank}</span><b>${e.percent}%</b></div>
          <div class="progress-track"><i style="width:${e.percent}%"></i></div>
          <small>${e.count} из ${c.length} уровней</small>
        </div>
        <div class="side-title">Направления</div>
        <div class="side-categories">
          ${Object.entries(f).map(([a,i])=>{const s=c.filter(p=>p.category===a),r=s.filter(p=>u.completed.includes(p.id)).length;return`<button data-filter="${a}" style="--cat:${i.color}">
              <span class="side-icon">${i.icon}</span>
              <span><b>${i.short}</b><small>${r}/${s.length}</small></span>
            </button>`}).join("")}
        </div>
      </aside>
      <main class="main-content">${t}</main>
    </div>`}function B(){const t=A(),e=Math.max(0,c.findIndex(a=>a.id===u.activeLesson));S(`
    <section class="hero">
      <div>
        <span class="eyebrow">Fabric 1.21.4 · Java 21 · твой исходный код</span>
        <h1>Научись создавать<br><em>Minecraft-клиент</em></h1>
        <p>От первого класса и Sprint до MSDF-шрифтов, packet rotation, KillAura, GlowESP и собственного HUD.</p>
        <div class="hero-actions">
          <button class="primary" data-open="${c[e].id}">Продолжить обучение <span>→</span></button>
          <button class="secondary" data-route="catalog">Все ${c.length} уровней</button>
        </div>
      </div>
      <div class="hero-visual" aria-hidden="true">
        <div class="world-grid"></div>
        <div class="pixel-sun"></div>
        <div class="block block-one"><i></i><i></i><i></i></div>
        <div class="block block-two"><i></i><i></i><i></i></div>
        <div class="code-float"><span>public class</span><b>Module</b><small>{ onTick(); }</small></div>
      </div>
    </section>
    <section class="dashboard">
      <article class="stat-card">
        <span>Твой прогресс</span><b>${t.percent}%</b>
        <div class="progress-track large"><i style="width:${t.percent}%"></i></div>
        <small>${t.count} уровней завершено</small>
      </article>
      <article class="stat-card"><span>Опыт</span><b>${t.xp} <small>XP</small></b><p>${t.rank}</p></article>
      <article class="stat-card"><span>Серия</span><b>${u.streak} <small>дн.</small></b><p>Возвращайся завтра</p></article>
      <article class="stat-card"><span>Практика</span><b>${c.filter(a=>a.task).length}</b><p>задач и игровых тестов</p></article>
    </section>
    <section class="path-section">
      <div class="section-heading">
        <div><span class="eyebrow">Учебный маршрут</span><h2>Карта уровней</h2></div>
        <p>Каждый урок использует реальные классы проекта. Проходи по порядку или открой уровень для просмотра.</p>
      </div>
      <div class="learning-path">
        ${c.slice(0,30).map((a,i)=>{const s=f[a.category],r=u.completed.includes(a.id);return`<div class="path-row ${i%2?"reverse":""}">
            <div class="path-copy">
              <span>${s.title}</span>
              <h3>${l(a.title)}</h3>
              <p>${l(a.subtitle)}</p>
            </div>
            <button class="level-node ${r?"done":""} ${z(i)?"":"locked"}"
              style="--cat:${s.color}" data-open="${a.id}" aria-label="Уровень ${a.level}: ${l(a.title)}">
              <span>${r?"✓":a.level}</span>
              <small>${a.xp} XP</small>
            </button>
            <div class="path-art" style="--cat:${s.color}">
              <b>${s.icon}</b><i></i><i></i>
            </div>
          </div>`}).join("")}
      </div>
      <div class="labs-banner">
        <div><span class="eyebrow">После основной кампании</span><h3>18 исследовательских лабораторий</h3>
        <p>Scissor, fallback fonts, shield breaker, ShaderToy, диагностика чёрного экрана и другие темы.</p></div>
        <button class="secondary light" data-route="catalog">Открыть лаборатории →</button>
      </div>
    </section>
  `)}function D(){const t=c.filter(a=>{const i=y==="all"||a.category===y,s=`${a.title} ${a.subtitle} ${f[a.category].title}`.toLowerCase();return i&&s.includes(M.toLowerCase())});S(`
    <section class="page-head">
      <span class="eyebrow">Полная программа</span>
      <h1>Каталог уроков</h1>
      <p>Основная кампания и лаборатории по реальным файлам Sharno.</p>
    </section>
    <section class="catalog-tools">
      <label class="search"><span>⌕</span><input id="catalog-search" value="${l(M)}" placeholder="Поиск: Sprint, fonts, mixin..." /></label>
      <div class="filter-chips">
        <button data-filter="all" class="${y==="all"?"active":""}">Все</button>
        ${Object.entries(f).map(([a,i])=>`<button data-filter="${a}" class="${y===a?"active":""}" style="--cat:${i.color}">${i.short}</button>`).join("")}
      </div>
    </section>
    <section class="lesson-grid">
      ${t.map(a=>{const i=f[a.category],s=u.completed.includes(a.id);return`<article class="lesson-card" style="--cat:${i.color}">
          <div class="lesson-card-top"><span>${i.icon}</span><small>Уровень ${a.level}</small>${s?"<i>✓</i>":""}</div>
          <h3>${l(a.title)}</h3>
          <p>${l(a.subtitle)}</p>
          <div class="lesson-meta"><span>${a.difficulty}</span><span>${a.estimated}</span><b>+${a.xp} XP</b></div>
          <button data-open="${a.id}">${s?"Повторить":"Открыть"} <span>→</span></button>
        </article>`}).join("")||'<div class="empty-state"><b>Ничего не найдено</b><p>Измени запрос или категорию.</p></div>'}
    </section>
  `),document.querySelector("#catalog-search")?.addEventListener("input",a=>{M=a.target.value,D(),x(),document.querySelector("#catalog-search")?.focus()})}function O(){S(`
    <section class="page-head">
      <span class="eyebrow">Проверенная библиотека</span>
      <h1>Источники и совместимость</h1>
      <p>Ссылки предоставлены владельцем проекта. Перед использованием конкретной идеи проверь доступность темы, версию Minecraft и mappings; код Sharno остаётся главным эталоном.</p>
    </section>
    <section class="compat-note">
      <span>!</span><div><b>Правило совместимости</b><p>Не копируй class/method names между Forge, Mojmap и Yarn. Сначала найди эквивалент в текущих mappings, затем собери проект.</p></div>
    </section>
    <section class="source-list">
      ${F.map(t=>`<article class="${t.kind==="Исключено"?"excluded":""}">
        <span class="source-kind">${t.kind}</span>
        <div><h3>${l(t.title)}</h3><p>${l(t.note)}</p><small>Использование: ${t.usedIn}</small></div>
        <a href="${t.url}" target="_blank" rel="noreferrer">Открыть ↗</a>
      </article>`).join("")}
    </section>
  `)}function E(t,e="Код из проекта"){return`<div class="code-card">
    <div class="code-head"><span>${e}</span><button data-copy>Копировать</button></div>
    <pre><code>${l(t)}</code></pre>
  </div>`}function H(t){const e=t.task,a=u.drafts[t.id]||e.starter||"";return e.type==="quiz"?`<div class="practice-card">
      <span class="practice-label">Контрольный вопрос</span>
      <h2>${l(e.title)}</h2><p>${l(e.prompt)}</p>
      <div class="answer-list">${e.options.map((i,s)=>`<label><input type="radio" name="task-answer" value="${s}"><span>${l(i)}</span></label>`).join("")}</div>
      <button class="primary" id="check-task">Проверить ответ</button>
      <div class="task-result" id="task-result"></div>
    </div>`:e.type==="field"?`<div class="practice-card">
      <span class="practice-label">Практика в игре</span>
      <h2>${l(e.title)}</h2><p>${l(e.prompt)}</p>
      <textarea id="task-editor" class="field-editor" placeholder="${l(e.placeholder)}">${l(a)}</textarea>
      <div class="editor-footer"><small>Минимум ${e.minLength} символов</small><button class="primary" id="check-task">Сохранить отчёт</button></div>
      <div class="task-result" id="task-result"></div>
    </div>`:`<div class="practice-card">
    <span class="practice-label">Задача с автопроверкой</span>
    <h2>${l(e.title)}</h2><p>${l(e.prompt)}</p>
    <div class="editor-shell">
      <div class="editor-top"><span>Solution.java</span><small>локальная проверка структуры</small></div>
      <textarea id="task-editor" spellcheck="false">${l(a)}</textarea>
    </div>
    <div class="editor-footer">
      <button class="hint-button" id="show-solution">Показать решение</button>
      <button class="primary" id="check-task">Проверить код</button>
    </div>
    <div class="task-result" id="task-result"></div>
    <div id="solution-box" class="solution-box" hidden>${E(e.solution,"Эталонное решение")}</div>
  </div>`}function L(t){const e=G(t);u.activeLesson=e.id,k();const a=c.findIndex(m=>m.id===e.id),i=f[e.category],s=u.completed.includes(e.id),r=c.filter(m=>m.category===e.category),p=r.filter(m=>u.completed.includes(m.id)).length;S(`
    <section class="lesson-page" style="--cat:${i.color}">
      <div class="lesson-breadcrumb"><button data-route="catalog">Каталог</button><span>/</span><b>${i.title}</b></div>
      <div class="lesson-titlebar">
        <div><span class="lesson-level">Уровень ${e.level}</span><h1>${l(e.title)}</h1><p>${l(e.subtitle)}</p></div>
        <div class="lesson-facts"><span>${e.difficulty}</span><span>${e.estimated}</span><b>+${e.xp} XP</b></div>
      </div>
      <div class="lesson-layout">
        <article class="lesson-body">
          <section>
            <span class="eyebrow">Теория</span>
            ${e.theory.map((m,g)=>`<div class="theory-point"><span>${g+1}</span><p>${l(m)}</p></div>`).join("")}
            ${e.terms.length?`<div class="term-row">${e.terms.map(m=>`<code>${m}</code>`).join("")}</div>`:""}
          </section>
          <section>
            <div class="source-path"><span>Файл проекта</span><code>${l(e.sourcePath)}</code></div>
            ${E(e.code)}
          </section>
          ${e.checkpoints.length?`<section class="checkpoint-card"><span class="eyebrow">Проверь понимание</span>
            ${e.checkpoints.map((m,g)=>`<div class="mini-question" data-answer="${m.answer}">
              <b>${g+1}. ${l(m.q)}</b>
              <div>${m.options.map((T,I)=>`<button data-mini-answer="${I}">${l(T)}</button>`).join("")}</div>
            </div>`).join("")}
          </section>`:""}
          <section>${H(e)}</section>
          <div class="lesson-nav">
            <button class="secondary" ${a===0?"disabled":""} data-open="${c[Math.max(0,a-1)].id}">← Предыдущий</button>
            <button class="complete-button ${s?"done":""}" id="complete-lesson">${s?"✓ Уровень завершён":"Завершить уровень"}</button>
            <button class="secondary" ${a===c.length-1?"disabled":""} data-open="${c[Math.min(c.length-1,a+1)].id}">Следующий →</button>
          </div>
        </article>
        <aside class="lesson-toc">
          <div class="toc-icon">${i.icon}</div>
          <b>${i.title}</b><p>${i.description}</p>
          <div class="toc-progress"><span>Прогресс категории</span><b>${p}/${r.length}</b></div>
          <div class="progress-track"><i style="width:${Math.round(p/r.length*100)}%"></i></div>
          <small>Автопроверка проверяет структуру. Финальная истина — clean build и проверка в игре.</small>
        </aside>
      </div>
    </section>
  `),J(e)}function U(t){const e=t.task;let a=!1,i=[];if(e.type==="quiz"){const r=document.querySelector('input[name="task-answer"]:checked');a=!!r&&Number(r.value)===e.answer,i=[r?a?"Верно — логика выбрана правильно.":"Пока неверно. Вернись к теории.":"Выбери один вариант."]}else{const p=document.querySelector("#task-editor")?.value||"";if(u.drafts[t.id]=p,k(),e.type==="field")a=p.trim().length>=e.minLength,i=[a?"Отчёт сохранён. Практика зафиксирована.":`Нужно ещё ${Math.max(0,e.minLength-p.trim().length)} символов наблюдений.`];else{const m=e.checks.filter(g=>g.kind==="contains"?!p.includes(g.value):g.kind==="regex"?!new RegExp(g.value,"m").test(p):!1);a=m.length===0,i=a?["Все структурные проверки пройдены. Теперь проверь компиляцию."]:m.map(g=>g.message)}}const s=document.querySelector("#task-result");s&&(s.className=`task-result ${a?"success":"error"}`,s.innerHTML=`<b>${a?"Готово":"Есть что исправить"}</b>${i.map(r=>`<span>${l(r)}</span>`).join("")}`),a&&document.querySelector("#complete-lesson")?.classList.add("ready")}function J(t){document.querySelector("#check-task")?.addEventListener("click",()=>U(t)),document.querySelector("#show-solution")?.addEventListener("click",()=>{const e=document.querySelector("#solution-box");e&&(e.hidden=!e.hidden)}),document.querySelector("#task-editor")?.addEventListener("input",e=>{u.drafts[t.id]=e.target.value,k()}),document.querySelector("#complete-lesson")?.addEventListener("click",()=>{u.completed.includes(t.id)?u.completed=u.completed.filter(e=>e!==t.id):u.completed.push(t.id),k(),L(t.id),x()}),document.querySelectorAll(".mini-question").forEach(e=>{e.querySelectorAll("[data-mini-answer]").forEach(a=>a.addEventListener("click",()=>{e.querySelectorAll("button").forEach(s=>s.classList.remove("correct","wrong"));const i=Number(a.dataset.miniAnswer)===Number(e.dataset.answer);a.classList.add(i?"correct":"wrong"),i||e.querySelector(`[data-mini-answer="${e.dataset.answer}"]`)?.classList.add("correct")}))})}function x(){document.querySelectorAll("[data-route]").forEach(t=>t.addEventListener("click",()=>$(t.dataset.route))),document.querySelectorAll("[data-open]").forEach(t=>t.addEventListener("click",()=>$(`lesson/${t.dataset.open}`))),document.querySelectorAll("[data-filter]").forEach(t=>t.addEventListener("click",()=>{y=t.dataset.filter,b!=="catalog"?$("catalog"):j()})),document.querySelectorAll("[data-copy]").forEach(t=>t.addEventListener("click",async()=>{const e=t.closest(".code-card")?.querySelector("code")?.textContent||"";await navigator.clipboard.writeText(e),t.textContent="Скопировано",setTimeout(()=>{t.textContent="Копировать"},1200)}))}function j(){b=location.hash.slice(1)||"map",b.startsWith("lesson/")?L(b.split("/")[1]):b==="catalog"?D():b==="sources"?O():B(),x(),window.scrollTo({top:0,behavior:"instant"})}window.addEventListener("hashchange",j);j();
