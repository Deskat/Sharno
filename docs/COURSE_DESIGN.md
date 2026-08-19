# Sharno Academy — учебный сайт по этому проекту

Это спецификация контента для сайта в стиле большой уровневой платформы: короткая теория, код из текущего проекта, проверка понимания и практическая проверка в Minecraft. Это не копия JavaRush и не копия чужого текста — программа построена вокруг исходников Sharno для Fabric 1.21.4.

## Как проходит один уровень

Каждый уровень состоит из пяти блоков:

1. **Разобраться** — короткое объяснение одного понятия.
2. **Увидеть в проекте** — ссылка на реальный файл и небольшой фрагмент из него.
3. **Предсказать** — вопрос о том, что код сделает до запуска игры.
4. **Изменить** — локальное задание в конкретном файле.
5. **Проверить в игре** — наблюдаемый сценарий: включить модуль, нажать кнопку, атаковать стойку, посмотреть F5 или лог.

Первые уровни меняют безопасные константы и тексты. Уровни с пакетами, mixin и KillAura открываются только после базовых разделов. Для боевых заданий рекомендуется одиночный мир или собственный тестовый сервер.

## Уровни и категории

### Мир 1. Java и структура Sharno — уровни 1–12

1. **Package как адрес класса** — `package com.sharno...`, дерево `src/main/java`, импорт. Практика: найти пакет `SprintModule` и объяснить соответствие пути.
2. **Класс и объект** — `Sharno`, приватный конструктор, экземпляры модулей. Практика: создать безопасный класс `CourseMarker`.
3. **Поля и константы** — `MOD_ID`, `LOGGER`, `FULLBRIGHT_GAMMA`. Практика: отличить состояние объекта от `static final`.
4. **Конструктор** — создание `SprintModule`, вызов `super`. Практика: поменять описание модуля.
5. **Метод и параметры** — `tick(MinecraftClient client)`. Практика: написать метод, возвращающий `boolean`.
6. **Модификаторы доступа** — `public`, `protected`, `private`, package-private. Практика: объяснить доступ к `RotationResult`.
7. **Условия** — guard clauses в `SprintModule`. Игра: проверить, что спринт не включается в приседе.
8. **Циклы** — поиск топора и обход сущностей. Практика: найти границы хотбара `0..8`.
9. **Коллекции** — `List<Module>`, неизменяемое представление. Практика: отфильтровать модули категории.
10. **Enum** — `Category`, `AnimationStyle`. Практика: добавить значение только в учебном примере и проследить switch.
11. **Record** — `Rotation` и `RotationResult`. Практика: создать rotation и прочитать `yaw()`.
12. **Исключения и инварианты** — проверки `NumberSetting` и `ModeSetting`. Практика: предсказать ошибку неверного диапазона.

### Мир 2. Fabric и жизненный цикл клиента — уровни 13–24

13. **Метад��нные мода** — `fabric.mod.json`: id, entrypoint, depends.
14. **ClientModInitializer** — запуск `SharnoClient`.
15. **Регистрация модулей** — порядок в `ModuleManager`.
16. **START_CLIENT_TICK** — зачем Aura вращается до обычного пакета движения.
17. **END_CLIENT_TICK** — атака, Sprint и порядок исполнения.
18. **MinecraftClient** — проверки `world`, `player`, `interactionManager`.
19. **KeyBinding** — регистрация Right Shift.
20. **Keyboard mixin** — физическое нажатие против удержания.
21. **Enable/disable** — `onEnable`, `onDisable`, сброс состояния.
22. **Экран клиента** — `currentScreen`, открытие и закрытие ClickGUI.
23. **Ресурсы assets** — namespace `sharno`, шейдеры, иконки и font atlas.
24. **Сборка** — Java 21, Yarn, Loom; практика: `gradlew.bat clean build`.

### Мир 3. Модульная система и настройки — уровни 25–38

25. **Базовый Module** — имя, описание, категория.
26. **Шаблонный метод** — `tick` вызывает `onTick` только у включенного модуля.
27. **ModuleManager** — реестр как единый источник данных.
28. **Уникальность имени** — почему повторная регистрация запрещена.
29. **Setting<T>** — generic-значение и общий контракт.
30. **BooleanSetting** — toggle и состояние.
31. **NumberSetting** — clamp, шаг и `setProgress`.
32. **ModeSetting** — список разрешённых вариантов.
33. **ColorSetting** — ARGB и альфа-канал.
34. **GroupSetting** — вложенные настройки и раскрытие.
35. **Visibility supplier** — динамическое отображение опции.
36. **Key bind модуля** — `InputUtil.Key`, назначение и очистка.
37. **Категории ClickGUI** — COMBAT, MOVEMENT, RENDER, PLAYER, MISC.
38. **Мини-проект** — создать учебный модуль с boolean, number и mode и увидеть его в GUI.

### Мир 4. Render2D и визуалы — уровни 39–54

39. **Renderer2D** — единый контракт `render(matrix, x, y, z)`.
40. **Builder API** — `Render2D.rectangle()` и состояние строителя.
41. **SizeState** — ширина и высота примитива.
42. **QuadColorState** — один цвет и градиент из четырёх углов.
43. **QuadRadiusState** — независимые радиусы углов.
44. **Rectangle shader** — quad, uniforms и smoothness.
45. **Border shader** — внешняя и внутренняя граница.
46. **Blur** — копия кадра, радиус и прозрачность.
47. **TextureRenderer** — Identifier, UV и фильтрация.
48. **IconTextureRenderer** — иконки категорий.
49. **MatrixStack** — translate, scale, pivot.
50. **Z-coordinate** — порядок слоёв без случайного перекрытия.
51. **Scissor** — обрезка прокручиваемой области.
52. **GlowESP** — ванильный outline pass через `hasOutline`.
53. **Targets** — общий фильтр сущностей для виз��ального модуля.
54. **Мини-проект** — карточка статуса с фоном, рамкой, текстом и плавным появлением.

### Мир 5. Шрифты и MSDF — уровни 55–68

55. **Почему MSDF** — масштабирование контуров без обычного bitmap-размытия.
56. **TTF и atlas** — TTF сам по себе не является atlas для текущего `MsdfFont`.
57. **Структура JSON** — atlas, metrics, glyphs, kerning.
58. **FontData** — Gson mapping и `@SerializedName`.
59. **MsdfGlyph** — plane bounds против atlas bounds.
60. **Builder шрифта** — `.name().data().atlas().build()`.
61. **ResourceProvider** — чтение JSON из assets.
62. **Texture filtering** — bilinear filter для atlas.
63. **Kerning** — пары символов и advance.
64. **Измерение текста** — `getWidth` и согласованность с рендером.
65. **Отсутствующий glyph** — `canRender` и `hasRenderableGlyph`.
66. **TextBuilder** — size, thickness, smoothness, spacing.
67. **Outline текста** — отдельный цвет и толщина.
68. **Практика в GUI** — подключить новый заранее сгенерированный MSDF JSON+PNG и сравнить размеры заголовков.

### Мир 6. ClickGUI и анимации — уровни 69–82

69. **Screen** — `init`, `render`, input и `close`.
70. **Design-space** — независимые координаты и GUI scale.
71. **Hit testing** — перевод экранной мыши в локальные координаты.
72. **Карточки модулей** — layout в две колонки.
73. **Рекурсивные настройки** — измерение `GroupSetting`.
74. **Поиск** — нормализация строки и фильтрация модулей.
75. **Перетаскивание окна** — сохранение абсолютной позиции.
76. **Slider drag** — progress от позиции мыши.
77. **Назначение bind** — режим ожидания клавиши.
78. **Toggle animation** — сохранение текущего положения при быстром повторном клике.
79. **Sharno easing** — cubic open и linear close.
80. **Punch easing** — decelerate, shrink `0.55`, вертикальный lift.
81. **Category transition** — индикатор и два набора карточек.
82. **Проверка** — открыть/закрыть обе анимации, быстро сменить категории, проверить поиск и drag.

### Мир 7. Движение и Sprint — уровни 83–94

83. **Input state** — forward, sideways и `hasForwardMovement`.
84. **Условия спринта** — голод, присед, предмет, столкновение.
85. **Water state** — `isTouchingWater`, `isSubmergedInWater`, swimming.
86. **Set sprinting** — клиентское состояние и серверная команда.
87. **Aura suppression** — почему Sprint не должен сразу отменять reset.
88. **Sprint reset sequence** — stop, один tick ожидания, attack, release suppression.
89. **Направление движения** — forward/strafe в мировой угол.
90. **Free move-fix** — перебор девяти комбинаций ввода.
91. **Когда коррекцию пропустить** — vehicle, elytra, water, sneak.
92. **Практика** — проверить Sprint вперёд, в стену, при еде и на элитрах.
93. **Практика с Aura** — включить Sprint+KillAura и наблюдать reset перед ударом.
94. **Отладка** — временная строка состояния без изменения боевой логики.

### Мир 8. Геометрия ротаций — уровни 95–110

95. **Yaw и pitch** — системы координат Minecraft.
96. **Vec3d** — позиция глаз, центр box, direction.
97. **atan2** — перевод в нужные yaw/pitch.
98. **wrapDegrees** — кратчайшая дуга через ±180°.
99. **Pitch clamp** — диапазон обзора.
100. **Bounding Box** — hitbox и ближайшая точка.
101. **Prediction** — `prevX/Y/Z` и два тика движения цели.
102. **Velocity smoothing** — ускорение и затухание по двум осям.
103. **Hard acquire** — быстрый захват при большой ошибке.
104. **Aim-point jitter** — малая случайная точка внутри box.
105. **Sway** — медленная синусоида и плавающая амплитуда.
106. **Mouse GCD** — шаг чувствительности и квантование.
107. **Reaction delay** — задержка зависит от исходного угла.
108. **Attack pitch phase** — уход к −89° и возврат.
109. **Lost target** — hold 50 ms, return 500 ms.
110. **Практика F5** — цель спереди/сбоку, удар и потеря цели; голова должна повторять server rotation.

### Мир 9. KillAura целиком — уровни 111–132

111. **Pipeline Aura** — target → rotation → attack decision → attack → reset.
112. **Фильтр сущностей** — self, dead, armor stand, players, hostile, passive.
113. **Invisible** — отдельная настройка невидимых игроков.
114. **Aim range и attack range** — почему это разные дистанции.
115. **Elytra aim range** — дальнее сопровождение, обычная дистанция удара.
116. **Priority: Distance** — ближайшая точка box.
117. **Priority: Health** — `LivingEntity::getHealth`.
118. **Priority: Angle** — сумма ошибок yaw/pitch.
119. **Through walls** — `canSee` и block raycast.
120. **Entity raycast** — пересечение луча с bounding box.
121. **Cooldown** — `getAttackCooldownProgress(1.5F)` и пороги оружия.
122. **Only criticals / Smart criticals** — нормальный crit, исключающие состояния и безопасное ожидание.
123. **Water crit** — intent/contact окна и нисходящая фаза.
124. **Cobweb/ladder/lava/effects** — когда vanilla crit невозможен и Aura не должна зависнуть.
125. **No attack while using item** — ранний выход.
126. **Shield release** — `stopUsingItem` перед атакой.
127. **Shield break hotbar** — временный выбор топора и возврат слота.
128. **Shield break inventory** — SWAP, attack и обязательный `finally`.
129. **Attack timer** — 467 ms плюс cooldown progress.
130. **State reset** — disable, no world, dead player, lost target.
131. **Полная практика** — armor stand, игрок со щитом, моб, стена и F5.
132. **Ревью** — пройти чек-лист событий, ротаций, критов, sprint reset и inventory restore.

### Мир 10. Пакеты, mixin и финальные проекты — уровни 133–150

133. **Что такое пакет** — C2S и S2C, ответственность клиента и сервера.
134. **PlayerMoveC2SPacket** — position/look/onGround варианты.
135. **LookAndOnGround** — отправка server rotation до а��аки.
136. **UpdateSelectedSlot** — синхронизация выбранного слота.
137. **ClientCommand STOP_SPRINTING** — reset на сервере.
138. **CloseHandledScreen** — почему код инвентарного swap синхронизирует handler.
139. **Mixin** — целевой класс, injection point, callback.
140. **Accessor mixin** — доступ к соединению без reflection.
141. **HEAD против TAIL** — порядок и возможные побочные эффекты.
142. **LivingEntityRenderer mixin** — локальная модель в F5.
143. **MinecraftClient mixin** — outline выбранных целей.
144. **Mixin JSON** — обязательная регистр��ция каждого mixin.
145. **Безопасность пакетов** — не спамить, не дублировать обычное действие, всегда восстанавливать слот.
146. **Сценарий интеграционного теста** — одиночный мир, dummy, shield, вода, паутина, elytra.
147. **Финал A** — новый визуальный HUD на Render2D и MSDF.
148. **Финал B** — новый movement-модуль с настройками и игровым чек-листом.
149. **Финал C** — диагностический Aura overlay без изменения атаки.
150. **Выпускной аудит** — clean build, проверка mixin, ресурсов, GUI, Sprint и всех веток KillAura.

## Форматы проверок

- **Один ответ:** выбрать правильную роль класса или метода.
- **Несколько ответов:** собрать все guard conditions.
- **Порядок:** расставить события одного тика.
- **Заполнить пропуск:** одна строка из безопасного учебного фрагмента.
- **Исправить ошибку:** небольшой намеренно сломанный пример, не основной файл проекта.
- **Предсказать состояние:** значения yaw, enabled, slider progress или selected slot.
- **Проверить в игре:** чекбоксы с наблюдаемым результатом и полем заметки.
- **Ревью кода:** сравнить решение с эталонным фрагментом из текущей версии проекта.

## Карта исходников

- `com.sharno.SharnoClient` — точка сборки системы и tick-события.
- `com.sharno.module.Module` / `ModuleManager` — жизненный цикл и registry.
- `com.sharno.module.setting.*` — типизированные настройки.
- `com.sharno.render.*` — builder API, примитивы, MSDF, shaders.
- `com.sharno.gui.ClickGuiScreen` — layout, input и две анимации.
- `com.sharno.module.impl.movement.SprintModule` — движение и связь с Aura.
- `com.sharno.module.impl.combat.PunchAuraModule` — target/attack pipeline.
- `PunchSpookyTimeRotation` — ротация из Punch-main22.
- `PunchIdealHitLogic` — критические окна из Punch `IdealHitUtils`.
- `PunchRotationController` и mixin — server look и F5.

## Что не следует выдавать за факт

Материалы YouGame можно использовать как идеи для дополнительных чтений только после проверки доступности и авторства. Тексты закрытых страниц нельзя восстанавливать по названию или пересказывать как прочитанные. Ссылки на темы хранятся отдельно в `docs/REFERENCES.md`.
