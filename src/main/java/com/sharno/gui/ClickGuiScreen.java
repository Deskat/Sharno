package com.sharno.gui;

import com.sharno.SharnoClient;
import com.sharno.module.impl.render.ClickGuiModule;
import com.sharno.render.font.MsdfFont;
import com.sharno.render.Render2D;
import com.sharno.module.Category;
import com.sharno.module.Module;
import com.sharno.module.setting.BooleanSetting;
import com.sharno.module.setting.ColorSetting;
import com.sharno.module.setting.GroupSetting;
import java.util.HashMap;
import com.sharno.module.setting.ModeSetting;
import com.sharno.module.setting.NumberSetting;
import com.sharno.module.setting.Setting;
import com.sharno.render.builder.state.QuadRadiusState;
import com.sharno.render.primitive.IconTextureRenderer;
import com.sharno.render.primitive.TextureRenderer;
import com.sharno.render.builder.state.QuadColorState;
import com.sharno.render.builder.state.SizeState;
import com.sharno.Sharno;
import com.mojang.blaze3d.systems.RenderSystem;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;

/** Screenshot-inspired, data-driven ClickGUI rendered through Sharno's 2D renderer. */
public final class ClickGuiScreen extends Screen {

    private static final float DESIGN_WIDTH = 800.0f;
    private static final float DESIGN_HEIGHT = 450.0f;
    private static final float WINDOW_WIDTH = 724.0f;
    private static final float WINDOW_HEIGHT = 424.0f;
    private static final float SIDEBAR_WIDTH = 150.0f;
    private static final float HEADER_HEIGHT = 54.0f;
    private static final float CONTENT_PADDING = 18.0f;
    private static final float CARD_GAP = 12.0f;
    private static final float CARD_MIN_HEIGHT = 42.0f;
    private static final float MODULE_TITLE_SIZE = 17.5f;
    private static final float MODULE_TITLE_LEFT_PADDING = 14.0f;
    private static final float SETTING_HEIGHT = 34.0f;
    // Slightly larger setting type keeps the controls readable at the
    // deliberately compact GUI scale.
    private static final float SETTING_LABEL_SIZE = 12.6f;
    private static final float SETTING_VALUE_SIZE = 11.8f;
    private static final float MODE_CHIP_TEXT_SIZE = 9.7f;
    private static final float MODE_CHIP_HEIGHT = 17.0f;
    private static final float MODE_CHIP_GAP = 4.0f;
    private static final float GUI_SCALE = 0.54f;
    private static final float SEARCH_WIDTH = 118.0f;
    private static final float SEARCH_HEIGHT = 25.0f;
    private static final float SEARCH_TEXT_SIZE = 11.5f;
    private static final float CATEGORY_ICON_CENTER_X = 30.0f;
    private static final long SHARNO_OPEN_DURATION_MS = 240L;
    private static final long SHARNO_CLOSE_DURATION_MS = 120L;
    // Directly mirrors Punch's DecelerateAnimation duration.
    private static final long PUNCH_ANIMATION_DURATION_MS = 450L;
    private static final long CATEGORY_TRANSITION_MS = 260L;
    private static final long SETTINGS_EXPANSION_MS = 180L;
    private static final long MODULE_TOGGLE_ANIMATION_MS = 170L;
    private static final float CATEGORY_ROW_STEP = 41.0f;
    private static final float CARD_TRANSITION_SPLIT = 0.40f;
    private static final float CLOSED_SCALE = 0.90f;
    private static final float GUI_BLUR_RADIUS = 13.0f;

    // Screen instances are recreated each time Right Shift opens the GUI.
    // Keep the last absolute GUI-space position outside the instance so the
    // next screen opens exactly where the user left it.
    // ...
    private static Float savedWindowScreenX;
    private static Float savedWindowScreenY;
    private static Category savedCategory = Category.COMBAT;
    private void loadConfig() {
        if (configLoaded) return;
        configLoaded = true;

        File configFile = new File(MinecraftClient.getInstance().runDirectory, "config/sharno-clickgui.json");
        if (!configFile.exists()) return;

        try (FileReader reader = new FileReader(configFile)) {
            Gson gson = new Gson();
            SaveData data = gson.fromJson(reader, SaveData.class);
            if (data != null) {
                // Восстанавливаем позицию окна
                savedWindowScreenX = data.windowX;
                savedWindowScreenY = data.windowY;

                // Восстанавливаем категорию
                if (data.category != null) {
                    try {
                        savedCategory = Category.valueOf(data.category);
                        this.selectedCategory = savedCategory;
                        this.previousCategory = savedCategory;
                        this.categoryIndicatorFrom = savedCategory.ordinal();
                        this.categoryIndicatorTo = savedCategory.ordinal();
                    } catch (IllegalArgumentException ignored) {}
                }

                // Очищаем и восстанавливаем раскрытые модули
                loadedExpandedModules.clear();
                if (data.expandedModules != null) {
                    loadedExpandedModules.addAll(data.expandedModules);
                }

                // НОВОЕ: Применяем состояния модулей (включен/выключен)
                if (data.moduleStates != null) {
                    for (Map.Entry<String, Boolean> entry : data.moduleStates.entrySet()) {
                        Module module = findModule(entry.getKey());
                        if (module != null && module.enabled() != entry.getValue()) {
                            module.toggle();
                        }
                    }
                }

                // НОВОЕ: Применяем значения всех настроек
                if (data.settingValues != null) {
                    for (Map.Entry<String, Map<String, Object>> entry : data.settingValues.entrySet()) {
                        Module module = findModule(entry.getKey());
                        if (module == null) continue;
                        for (Map.Entry<String, Object> settingEntry : entry.getValue().entrySet()) {
                            Setting<?> setting = findSetting(module, settingEntry.getKey());
                            if (setting == null) continue;
                            Object value = settingEntry.getValue();
                            try {
                                if (setting instanceof BooleanSetting bs && value instanceof Boolean b) {
                                    bs.set(b);
                                } else if (setting instanceof NumberSetting ns && value instanceof Number n) {
                                    ns.set(n.doubleValue());
                                } else if (setting instanceof ModeSetting ms && value instanceof String s) {
                                    ms.set(s);
                                } else if (setting instanceof ColorSetting cs && value instanceof Number n) {
                                    cs.set(n.intValue());
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                }

                // Инициализируем states для всех сохранённых раскрытых модулей
                for (String moduleName : loadedExpandedModules) {
                    Module module = findModule(moduleName);
                    if (module != null) {
                        ExpansionState state = new ExpansionState();
                        state.expanded = true;
                        state.from = 1.0f;
                        state.startedAt = 0;
                        settingsExpansion.put(module, state);
                    }
                }
            }
        } catch (Exception e) {
            // Игнорируем ошибки чтения
        }
    }

    private Module findModule(String name) {
        for (Module module : SharnoClient.modules().modules()) {
            if (module.name().equals(name)) return module;
        }
        return null;
    }

    private Setting<?> findSetting(Module module, String name) {
        for (Setting<?> setting : module.settings()) {
            if (setting.name().equals(name)) return setting;
        }
        return null;
    }

    private void saveConfig() {
        File configFile = new File(MinecraftClient.getInstance().runDirectory, "config/sharno-clickgui.json");
        try {
            if (configFile.getParentFile() != null) {
                configFile.getParentFile().mkdirs();
            }

            SaveData data = new SaveData();
            data.windowX = savedWindowScreenX;
            data.windowY = savedWindowScreenY;
            data.category = savedCategory.name();

            // Собираем раскрытые модули ТОЛЬКО из карты settingsExpansion
            Set<String> allExpanded = new HashSet<>();
            for (Map.Entry<Module, ExpansionState> entry : settingsExpansion.entrySet()) {
                if (entry.getValue().expanded) {
                    allExpanded.add(entry.getKey().name());
                }
            }
            data.expandedModules = new java.util.ArrayList<>(allExpanded);

            // НОВОЕ: Сохраняем состояния всех модулей
            Map<String, Boolean> moduleStates = new HashMap<>();
            for (Module module : SharnoClient.modules().modules()) {
                moduleStates.put(module.name(), module.enabled());
            }
            data.moduleStates = moduleStates;

            // НОВОЕ: Сохраняем значения всех настроек
            Map<String, Map<String, Object>> settingValues = new HashMap<>();
            for (Module module : SharnoClient.modules().modules()) {
                Map<String, Object> moduleSettings = new HashMap<>();
                for (Setting<?> setting : module.settings()) {
                    if (!setting.visible()) continue;
                    Object value = null;
                    if (setting instanceof BooleanSetting bs) value = bs.value();
                    else if (setting instanceof NumberSetting ns) value = ns.value();
                    else if (setting instanceof ModeSetting ms) value = ms.value();
                    else if (setting instanceof ColorSetting cs) value = cs.value();
                    if (value != null) {
                        moduleSettings.put(setting.name(), value);
                    }
                }
                if (!moduleSettings.isEmpty()) {
                    settingValues.put(module.name(), moduleSettings);
                }
            }
            data.settingValues = settingValues;

            try (FileWriter writer = new FileWriter(configFile)) {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                gson.toJson(data, writer);
            }
        } catch (Exception e) {
            // Игнорируем ошибки записи
        }
    }

    // Список имен модулей, которые должны быть раскрыты при старте
    private static final Set<String> loadedExpandedModules = new HashSet<>();
    private static boolean configLoaded = false;

    // Класс для структуры JSON файла
    private static class SaveData {
        public Float windowX;
        public Float windowY;
        public String category;
        public java.util.List<String> expandedModules;

        // НОВОЕ: состояния модулей (включен/выключен)
        public java.util.Map<String, Boolean> moduleStates;
        // НОВОЕ: значения всех настроек
        public java.util.Map<String, java.util.Map<String, Object>> settingValues;
    }

    private static MsdfFont originalFont;
    private static final Map<GuiIcon, AbstractTexture> ICON_TEXTURES = new EnumMap<>(GuiIcon.class);
    private static final Map<GuiIcon, Boolean> FILTERED_ICON_TEXTURES = new EnumMap<>(GuiIcon.class);

    // Делаем карты состояний статическими, чтобы они не сбрасывались при пересоздании экрана
    private static final Map<Module, ExpansionState> settingsExpansion = new IdentityHashMap<>();
    private static final Map<Module, ToggleAnimationState> moduleToggleAnimations = new IdentityHashMap<>();

    private final List<CardLayout> cards = new ArrayList<>();

    // Инициализируем начальными сохраненными значениями
    private Category selectedCategory = savedCategory;
    private Category previousCategory = savedCategory;
    private long categoryTransitionStartedAt;
    private int categoryTransitionDirection = 1;
    private float categoryIndicatorFrom = savedCategory.ordinal();
    private float categoryIndicatorTo = savedCategory.ordinal();

    private NumberSetting draggingSlider;
    private Module bindingModule;
    private TextFieldWidget searchField;
    private String searchText = "";
    private boolean normalizingSearchText;
    private float draggingSliderX;
    private float draggingSliderWidth;
    private float scroll;
    private float maxScroll;

    private float scale;
    private float originX;
    private float originY;
    private float windowX;
    private float windowY;
    private float windowOffsetX;
    private float windowOffsetY;
    private boolean draggingWindow;
    private float windowDragOffsetScreenX;
    private float windowDragOffsetScreenY;
    private boolean restoredWindowPosition;
    private boolean closing;
    private long animationStartedAt;

    public ClickGuiScreen() {
        super(Text.literal("Sharno ClickGUI"));
        this.animationStartedAt = System.currentTimeMillis();
        this.loadConfig();
    }

    @Override
    protected void init() {
        this.searchField = new TextFieldWidget(this.textRenderer, 0, 0, 100, 18, Text.literal("Search modules"));
        this.searchField.setMaxLength(64);
        this.searchField.setDrawsBackground(false);
        this.searchField.setText(this.searchText);
        this.searchField.setPlaceholder(Text.empty());
        this.searchField.setChangedListener(value -> {
            String normalized = toEnglishKeyboardText(value);
            if (!this.normalizingSearchText && !normalized.equals(value)) {
                int cursor = Math.min(this.searchField.getCursor(), normalized.length());
                this.normalizingSearchText = true;
                this.searchField.setText(normalized);
                this.searchField.setCursor(cursor, false);
                this.normalizingSearchText = false;
                return;
            }
            this.searchText = normalized;
            this.scroll = 0.0f;
        });
        this.addSelectableChild(this.searchField);
    }

    /**
     * The project's original Biko MSDF font is used for English ClickGUI labels.
     * It contains Latin glyphs only, so all labels are intentionally English.
     */
    private MsdfFont originalFont() {
        if (originalFont == null) {
            originalFont = MsdfFont.builder()
                .name("Biko")
                .data("biko")
                .atlas("biko")
                .build();
        }
        return originalFont;
    }

    private void drawText(DrawContext context, Matrix4f matrix, String text, float x, float y,
                          float size, int color) {
        Render2D.text()
            .font(this.originalFont())
            .text(text)
            .size(size)
            .thickness(0.05f)
            .spacing(0.0f)
            .smoothness(0.5f)
            .color(color)
            .build()
            .render(matrix, x, y, 0.56f);
    }

    private float textWidth(String text, float size) {
        return this.originalFont().getWidth(text, size);
    }

    private float textLineHeight(String text, float size) {
        return this.originalFont().getMetrics().lineHeight() * size;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.updateTransform();

        float animation = this.animationProgress();
        if (this.closing && this.closingAnimationFinished()) {
            super.close();
            return;
        }

        MatrixStack matrices = context.getMatrices();
        float blurStrength = this.blurStrength();
        float backdropAmount = animation * blurStrength;
        if (backdropAmount > 0.001f) {
            // Copy the already-rendered world and blend the blurred copy back
            // over the whole screen before drawing the GUI itself.  The color
            // alpha controls the blend amount, so 0.5 is visibly transparent
            // while 1.0 retains the full current ClickGUI backdrop effect.
            ClickGuiTheme.blur(this.width, this.height, 0.0f,
                    GUI_BLUR_RADIUS * blurStrength, withOpacity(0xFFFFFFFF, backdropAmount))
                .render(matrices.peek().getPositionMatrix(), 0.0f, 0.0f, -0.1f);
        }
        ClickGuiTheme.rectangle(this.width, this.height, 0.0f, withOpacity(0x24000000, backdropAmount))
            .render(matrices.peek().getPositionMatrix(), 0.0f, 0.0f, 0.0f);
        matrices.push();
        matrices.translate(this.originX, this.originY, 0.0f);
        matrices.scale(this.scale, this.scale, 1.0f);
        float animatedScale = this.animatedWindowScale(animation);
        float animatedOffsetY = this.animatedWindowOffsetY(animation);
        float pivotX = this.windowX + WINDOW_WIDTH / 2.0f;
        float pivotY = this.windowY + WINDOW_HEIGHT / 2.0f;
        matrices.translate(0.0f, animatedOffsetY, 0.0f);
        matrices.translate(pivotX, pivotY, 0.0f);
        matrices.scale(animatedScale, animatedScale, 1.0f);
        matrices.translate(-pivotX, -pivotY, 0.0f);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float unscaledMouseX = (mouseX - this.originX) / this.scale;
        float unscaledMouseY = (mouseY - this.originY) / this.scale - animatedOffsetY;
        float localMouseX = pivotX + (unscaledMouseX - pivotX) / animatedScale;
        float localMouseY = pivotY + (unscaledMouseY - pivotY) / animatedScale;
        this.renderWindow(matrix, context, localMouseX, localMouseY);
        matrices.pop();
    }

    private void renderWindow(Matrix4f matrix, DrawContext context, float mouseX, float mouseY) {
        float x = this.windowX;
        float y = this.windowY;

        // One shared silhouette owns the right side and both lower corners.
        // Header/sidebar are painted over it, so independently antialiased
        // panels can no longer leave a crack along the outer right edge.
        ClickGuiTheme.rectangle(WINDOW_WIDTH, WINDOW_HEIGHT, 13.0f, ClickGuiTheme.CONTENT)
            .render(matrix, x, y, 0.05f);
        this.renderHeader(matrix, context, x + SIDEBAR_WIDTH, y);
        this.renderContent(matrix, context, x + SIDEBAR_WIDTH,
            y + HEADER_HEIGHT, mouseX, mouseY);
        this.renderSidebar(matrix, context, x, y, mouseX, mouseY);
        this.renderPanelDividers(matrix, x, y);
    }

    private void renderSidebar(Matrix4f matrix, DrawContext context, float x, float y, float mouseX, float mouseY) {
        ClickGuiTheme.rectangle(SIDEBAR_WIDTH + 1.0f, WINDOW_HEIGHT,
                new QuadRadiusState(13.0f, 13.0f, 0.0f, 0.0f), ClickGuiTheme.SIDEBAR)
            .render(matrix, x, y, 0.1f);
        this.renderMark(context, matrix, x + 75.0f, y + 35.0f);

        float categoryY = y + 73.0f;
        Category[] categories = Category.values();

        // The selected surface is one continuously moving pill. Keeping it
        // independent from the individual rows avoids the old "jump" when a
        // category changes and also makes rapid consecutive clicks smooth.
        for (int index = 0; index < categories.length; index++) {
            float itemY = categoryY + index * CATEGORY_ROW_STEP;
            boolean hovered = inside(mouseX, mouseY, x + 12.0f, itemY, SIDEBAR_WIDTH - 24.0f, 34.0f);
            if (hovered && categories[index] != this.selectedCategory) {
                ClickGuiTheme.rectangle(SIDEBAR_WIDTH - 24.0f, 34.0f, 7.0f, 0x493C4853)
                    .render(matrix, x + 12.0f, itemY, 0.29f);
            }
        }
        float indicatorY = categoryY + this.animatedCategoryIndex() * CATEGORY_ROW_STEP;
        ClickGuiTheme.rectangle(SIDEBAR_WIDTH - 24.0f, 34.0f, 7.0f, ClickGuiTheme.SELECTED)
            .render(matrix, x + 12.0f, indicatorY, 0.3f);

        for (int index = 0; index < categories.length; index++) {
            Category category = categories[index];
            float itemY = categoryY + index * CATEGORY_ROW_STEP;
            float selectedAmount = this.categorySelectionAmount(category);

            // Give the glyph a little more breathing room from the sidebar's
            // left edge and keep the label gap balanced.
            float iconX = x + CATEGORY_ICON_CENTER_X;
            float iconY = itemY + 17.0f;
            if (selectedAmount > 0.001f) {
                ClickGuiTheme.rectangle(27.0f, 27.0f, 6.0f,
                        withOpacity(ClickGuiTheme.ACCENT_DARK, selectedAmount))
                    .render(matrix, iconX - 13.5f, iconY - 13.5f, 0.4f);
            }
            int foreground = mixColor(ClickGuiTheme.MUTED, ClickGuiTheme.TEXT, selectedAmount);
            this.renderCategoryIcon(matrix, category, iconX, iconY,
                foreground);
            this.drawText(context, matrix, category.title(), x + 50.0f, itemY + 9.0f, 14.0f, foreground);
        }

        float accountY = y + WINDOW_HEIGHT - 54.0f;
        ClickGuiTheme.rectangle(SIDEBAR_WIDTH - 24.0f, 42.0f, 8.0f, 0xF015181B)
            .render(matrix, x + 12.0f, accountY, 0.3f);
        this.renderPlayerHead(context, matrix, x + 20.0f, accountY + 7.5f, 27.0f);
        this.drawText(context, matrix, username(), x + 54.0f, accountY + 8.0f, 12.0f, ClickGuiTheme.TEXT);
        this.drawText(context, matrix, "Free", x + 54.0f, accountY + 23.0f, 10.0f, ClickGuiTheme.ACCENT);
    }

    private void renderHeader(Matrix4f matrix, DrawContext context, float x, float y) {
        float headerWidth = WINDOW_WIDTH - SIDEBAR_WIDTH;
        // Extend underneath the content by one design pixel. The content is
        // rendered next and keeps the boundary at HEADER_HEIGHT, but its
        // antialiased top row now blends over HEADER instead of empty space.
        ClickGuiTheme.rectangle(headerWidth, HEADER_HEIGHT + 1.25f,
                new QuadRadiusState(0.0f, 0.0f, 0.0f, 13.0f), ClickGuiTheme.HEADER)
            .render(matrix, x, y, 0.2f);

        float transition = this.categoryTransitionProgress();
        if (transition < 1.0f && this.previousCategory != this.selectedCategory) {
            float outgoing = 1.0f - smoothstep(clamp(transition / 0.46f, 0.0f, 1.0f));
            float incoming = smoothstep(clamp((transition - 0.38f) / 0.62f, 0.0f, 1.0f));
            this.renderHeaderCategory(matrix, context, this.previousCategory, x, y,
                outgoing, -3.0f * smoothstep(transition));
            this.renderHeaderCategory(matrix, context, this.selectedCategory, x, y,
                incoming, 3.0f * (1.0f - easeOutCubic(transition)));
        } else {
            this.renderHeaderCategory(matrix, context, this.selectedCategory, x, y, 1.0f, 0.0f);
        }

        float searchX = x + headerWidth - SEARCH_WIDTH - 48.0f;
        float searchY = y + (HEADER_HEIGHT - SEARCH_HEIGHT) / 2.0f;
        boolean searchFocused = this.searchField != null && this.searchField.isFocused();
        ClickGuiTheme.rectangle(SEARCH_WIDTH, SEARCH_HEIGHT, 6.0f, ClickGuiTheme.SEARCH)
            .render(matrix, searchX, searchY, 0.35f);
        this.renderIcon(matrix, GuiIcon.SEARCH, searchX + 4.5f, searchY + 5.0f, 15.0f, ClickGuiTheme.MUTED);
        String shown = this.searchText.isEmpty() ? "Search" : this.searchText;
        float shownSize = this.searchText.isEmpty() ? 10.5f : SEARCH_TEXT_SIZE;
        int shownColor = this.searchText.isEmpty() ? ClickGuiTheme.DIM : ClickGuiTheme.TEXT;
        if (searchFocused && this.searchField != null && !this.searchField.getSelectedText().isEmpty()) {
            int cursor = this.searchField.getCursor();
            String selected = this.searchField.getSelectedText();
            int selectionStart = this.searchText.indexOf(selected);
            if (selectionStart < 0 || cursor < selectionStart || cursor > selectionStart + selected.length()) {
                selectionStart = Math.max(0, cursor - selected.length());
            }
            int selectionEnd = Math.min(this.searchText.length(), selectionStart + selected.length());
            float selectionX = searchX + 24.0f
                + this.textWidth(this.searchText.substring(0, selectionStart), SEARCH_TEXT_SIZE);
            float selectionWidth = this.textWidth(
                this.searchText.substring(selectionStart, selectionEnd), SEARCH_TEXT_SIZE);
            ClickGuiTheme.rectangle(Math.max(1.0f, selectionWidth), 14.0f, 2.0f, 0xA34D7E9C)
                .render(matrix, selectionX, searchY + 5.5f, 0.42f);
        }
        this.drawText(context, matrix, shown, searchX + 24.0f,
            searchY + (this.searchText.isEmpty() ? 7.0f : 6.0f), shownSize, shownColor);
        if (searchFocused && (System.currentTimeMillis() / 500L) % 2L == 0L) {
            int cursor = this.searchField == null ? this.searchText.length() : this.searchField.getCursor();
            float cursorX = searchX + 24.0f
                + this.textWidth(this.searchText.substring(0, Math.min(cursor, this.searchText.length())),
                    SEARCH_TEXT_SIZE)
                + 1.0f;
            ClickGuiTheme.rectangle(1.0f, 13.0f, 0.0f, ClickGuiTheme.ACCENT)
                .render(matrix, cursorX, searchY + 6.0f, 0.5f);
        }

        this.renderIcon(matrix, GuiIcon.CLOSE, x + headerWidth - 32.0f, y + 17.0f, 20.0f, ClickGuiTheme.MUTED);
    }

    private void renderHeaderCategory(Matrix4f matrix, DrawContext context, Category category, float x, float y,
                                      float opacity, float offsetY) {
        if (opacity <= 0.001f) {
            return;
        }
        this.renderCategoryIcon(matrix, category, x + 25.0f, y + 27.0f + offsetY,
            withOpacity(ClickGuiTheme.MUTED, opacity));
        this.drawText(context, matrix, category.title(), x + 45.0f, y + 17.0f + offsetY,
            17.0f, withOpacity(ClickGuiTheme.TEXT, opacity));
    }

    private void renderContent(Matrix4f matrix, DrawContext context, float x, float y,
                               float mouseX, float mouseY) {
        float width = WINDOW_WIDTH - SIDEBAR_WIDTH;
        float height = WINDOW_HEIGHT - HEADER_HEIGHT;

        this.cards.clear();

        context.enableScissor(
            Math.round(x),
            Math.round(y),
            Math.round(x + width),
            Math.round(y + height)
        );

        float transition = this.categoryTransitionProgress();
        if (transition < 1.0f && this.previousCategory != this.selectedCategory) {
            // Draw only one category in each phase. The old implementation
            // rendered both full grids with a tiny horizontal offset, which
            // made their cards and labels visibly overlap.
            if (transition < CARD_TRANSITION_SPLIT) {
                float phase = clamp(transition / CARD_TRANSITION_SPLIT, 0.0f, 1.0f);
                float eased = smoothstep(phase);
                this.renderModuleGrid(matrix, context, this.previousCategory, x, y, width, height, mouseX, mouseY,
                    -6.0f * eased, 1.0f - eased, false);
            } else {
                float phase = clamp((transition - CARD_TRANSITION_SPLIT)
                    / (1.0f - CARD_TRANSITION_SPLIT), 0.0f, 1.0f);
                float eased = easeOutCubic(phase);
                this.renderModuleGrid(matrix, context, this.selectedCategory, x, y, width, height, mouseX, mouseY,
                    8.0f * (1.0f - eased), smoothstep(phase), true);
            }
        } else {
            this.renderModuleGrid(matrix, context, this.selectedCategory, x, y, width, height, mouseX, mouseY,
                0.0f, 1.0f, true);
        }

        context.disableScissor();
        this.renderScrollbar(matrix, x + width - 7.0f, y + 9.0f, height - 18.0f);
    }

    private void renderModuleGrid(Matrix4f matrix, DrawContext context, Category category, float x, float y,
                                  float width, float height, float mouseX, float mouseY,
                                  float offsetY, float opacity, boolean active) {
        float left = x + CONTENT_PADDING;
        float top = y + CONTENT_PADDING + offsetY - (active ? this.scroll : 0.0f);
        float columnWidth = (width - CONTENT_PADDING * 2.0f - CARD_GAP) / 2.0f;

        List<Module> modules = this.filteredModules(category);
        if (modules.isEmpty()) {
            if (active) {
                this.maxScroll = 0.0f;
                this.scroll = 0.0f;
            }
            this.renderEmptyState(matrix, context, category, x, y + offsetY, width, height, opacity);
            return;
        }

        float gridHeight = 0.0f;
        for (int rowStart = 0; rowStart < modules.size(); rowStart += 2) {
            int rowEnd = Math.min(rowStart + 2, modules.size());
            float rowHeight = 0.0f;
            for (int index = rowStart; index < rowEnd; index++) {
                rowHeight = Math.max(rowHeight, this.cardHeight(modules.get(index)));
            }

            for (int index = rowStart; index < rowEnd; index++) {
                Module module = modules.get(index);
                int column = index - rowStart;
                float cardX = left + column * (columnWidth + CARD_GAP);
                float cardY = top + gridHeight;
                float cardHeight = this.cardHeight(module);
                boolean interactive = active && this.categoryTransitionProgress() >= 1.0f;
                boolean hovered = interactive && inside(mouseX, mouseY, cardX, cardY, columnWidth, cardHeight);
                if (interactive) {
                    this.cards.add(new CardLayout(module, cardX, cardY, columnWidth, cardHeight));
                }
                this.renderModuleCard(matrix, context, module, cardX, cardY, columnWidth, cardHeight,
                    hovered, mouseX, mouseY, opacity);
            }
            gridHeight += rowHeight + CARD_GAP;
        }

        if (active) {
            float contentHeight = gridHeight - CARD_GAP + CONTENT_PADDING * 2.0f;
            this.maxScroll = Math.max(0.0f, contentHeight - height);
            this.scroll = clamp(this.scroll, 0.0f, this.maxScroll);
        }
    }

    private void renderPanelDividers(Matrix4f matrix, float x, float y) {
        float divider = 1.0f;
        float separatorX = x + SIDEBAR_WIDTH;
        float separatorY = y + HEADER_HEIGHT;

        // Both internal separators use exactly the same color and overlap at
        // their intersection, forming one continuous, intentional junction.
        ClickGuiTheme.rectangle(divider, WINDOW_HEIGHT - 1.5f, 0.0f, ClickGuiTheme.DIVIDER)
            .render(matrix, separatorX - divider / 2.0f, y + 0.75f, 0.72f);
        ClickGuiTheme.rectangle(WINDOW_WIDTH - SIDEBAR_WIDTH - 0.75f, divider,
                0.0f, ClickGuiTheme.DIVIDER)
            .render(matrix, separatorX, separatorY - divider / 2.0f, 0.72f);
    }

    private void renderEmptyState(Matrix4f matrix, DrawContext context, Category category, float x, float y,
                                  float width, float height, float opacity) {
        float centerX = x + width / 2.0f;
        float centerY = y + height / 2.0f - 16.0f;
        ClickGuiTheme.rectangle(54.0f, 54.0f, 14.0f, withOpacity(0x6C35424B, opacity))
            .render(matrix, centerX - 27.0f, centerY - 38.0f, 0.3f);
        ClickGuiTheme.rectangle(24.0f, 4.0f, 2.0f, withOpacity(ClickGuiTheme.DIM, opacity))
            .render(matrix, centerX - 12.0f, centerY - 13.0f, 0.4f);
        ClickGuiTheme.rectangle(4.0f, 24.0f, 2.0f, withOpacity(ClickGuiTheme.DIM, opacity))
            .render(matrix, centerX - 2.0f, centerY - 23.0f, 0.4f);

        String title = this.searchText.isBlank()
            ? "No " + category.title() + " modules"
            : "No modules found";
        this.centerText(context, matrix, title, centerX, centerY + 28.0f, 15.0f,
            withOpacity(ClickGuiTheme.TEXT, opacity));
        String subtitle = this.searchText.isBlank()
            ? "Registered modules will appear here automatically"
            : "Try another search query";
        this.centerText(context, matrix, subtitle, centerX,
            centerY + 51.0f, 11.0f, withOpacity(ClickGuiTheme.MUTED, opacity));
    }

    private void renderModuleCard(Matrix4f matrix, DrawContext context, Module module, float x, float y,
                                  float width, float height, boolean hovered,
                                  float mouseX, float mouseY, float opacity) {
        int cardColor = hovered ? ClickGuiTheme.CARD_HOVER : ClickGuiTheme.CARD;
        ClickGuiTheme.rectangle(width, height, 6.0f, withOpacity(cardColor, opacity))
            .render(matrix, x, y, 0.3f);
        float titleMaxWidth = Math.max(1.0f, width - 120.0f);
        String name = fitText(module.name(), MODULE_TITLE_SIZE, titleMaxWidth);
        float titleLineHeight = this.textLineHeight(name, MODULE_TITLE_SIZE);
        float titleX = x + MODULE_TITLE_LEFT_PADDING;
        float titleY = y + (CARD_MIN_HEIGHT - titleLineHeight) / 2.0f;
        this.drawText(context, matrix, name, titleX, titleY, MODULE_TITLE_SIZE,
            withOpacity(ClickGuiTheme.TEXT, opacity));
        this.renderBindLabel(context, matrix, module, x, y, width, opacity);
        this.renderSwitch(matrix, x + width - 43.0f, y + 13.0f, module, opacity);

        float expansion = this.settingsExpansion(module);
        if (expansion <= 0.001f) {
            return;
        }

        float settingY = y + CARD_MIN_HEIGHT + 8.0f;
        Matrix4f settingsMatrix = new Matrix4f(matrix)
            .translate(0.0f, settingY, 0.0f)
            .scale(1.0f, expansion, 1.0f)
            .translate(0.0f, -settingY, 0.0f);
        this.renderSettings(context, settingsMatrix, module.settings(), x + 14.0f, settingY, width - 28.0f,
            mouseX, mouseY, opacity * smoothstep(expansion));
    }

    private float renderSettings(DrawContext context, Matrix4f matrix, List<Setting<?>> settings, float x, float y, float width,
                                 float mouseX, float mouseY, float opacity) {
        float settingY = y;
        for (Setting<?> setting : settings) {
            if (!setting.visible()) {
                continue;
            }
            this.renderSetting(context, matrix, setting, x, settingY, width, mouseX, mouseY, opacity);
            settingY += this.settingHeight(setting, width);
            if (setting instanceof GroupSetting group && group.expanded()) {
                settingY = this.renderSettings(context, matrix, group.children(), x + 10.0f, settingY,
                    width - 10.0f, mouseX, mouseY, opacity);
            }
        }
        return settingY;
    }

    private void renderSetting(DrawContext context, Matrix4f matrix, Setting<?> setting, float x, float y, float width,
                               float mouseX, float mouseY, float opacity) {
        if (setting instanceof GroupSetting group) {
            ClickGuiTheme.rectangle(width, 21.0f, 5.0f, withOpacity(0xB01A2228, opacity))
                .render(matrix, x, y + 5.0f, 0.5f);
            this.drawText(context, matrix, group.name(), x + 8.0f, y + 9.0f,
                SETTING_LABEL_SIZE, withOpacity(ClickGuiTheme.TEXT, opacity));
            String arrow = group.expanded() ? "-" : "+";
            float arrowWidth = this.textWidth(arrow, SETTING_LABEL_SIZE);
            this.drawText(context, matrix, arrow, x + width - 10.0f - arrowWidth, y + 9.0f,
                SETTING_LABEL_SIZE, withOpacity(ClickGuiTheme.ACCENT, opacity));
            return;
        }
        if (setting instanceof BooleanSetting booleanSetting) {
            this.drawText(context, matrix, setting.name(), x, y + 7.0f,
                SETTING_LABEL_SIZE, withOpacity(ClickGuiTheme.MUTED, opacity));
            this.renderSmallSwitch(matrix, x + width - 29.0f, y + 7.0f,
                booleanSetting.value(), opacity);
        } else if (setting instanceof NumberSetting numberSetting) {
            this.drawText(context, matrix, setting.name(), x, y + 2.0f,
                SETTING_VALUE_SIZE, withOpacity(ClickGuiTheme.MUTED, opacity));
            String value = formatNumber(numberSetting.value());
            float valueWidth = this.textWidth(value, SETTING_VALUE_SIZE);
            this.drawText(context, matrix, value, x + width - valueWidth, y + 2.0f,
                SETTING_VALUE_SIZE, withOpacity(ClickGuiTheme.MUTED, opacity));
            float trackY = y + 21.0f;
            ClickGuiTheme.rectangle(width, 4.0f, 2.0f, withOpacity(ClickGuiTheme.TRACK, opacity))
                .render(matrix, x, trackY, 0.5f);
            float fill = (float) (width * numberSetting.progress());
            if (fill > 0.0f) {
                ClickGuiTheme.rectangle(fill, 4.0f, 2.0f, withOpacity(ClickGuiTheme.ACCENT, opacity))
                    .render(matrix, x, trackY, 0.6f);
            }
            ClickGuiTheme.rectangle(7.0f, 7.0f, 3.5f, withOpacity(0xFFE1E8ED, opacity))
                .render(matrix, x + fill - 3.5f, trackY - 1.5f, 0.7f);
        } else if (setting instanceof ModeSetting modeSetting) {
            this.drawText(context, matrix, setting.name(), x, y + 2.0f,
                SETTING_VALUE_SIZE, withOpacity(ClickGuiTheme.MUTED, opacity));
            this.renderModeChips(context, matrix, modeSetting, x, y + 14.0f, width, opacity);
        } else if (setting instanceof ColorSetting colorSetting) {
            this.drawText(context, matrix, setting.name(), x, y + 7.0f,
                SETTING_LABEL_SIZE, withOpacity(ClickGuiTheme.MUTED, opacity));
            ClickGuiTheme.rectangle(16.0f, 16.0f, 4.0f, withOpacity(colorSetting.value(), opacity))
                .render(matrix, x + width - 16.0f, y + 6.0f, 0.6f);
        }
    }

    /** Draws every mode as an individually selectable compact chip. */
    private void renderModeChips(DrawContext context, Matrix4f matrix, ModeSetting setting, float x, float y,
                                 float width, float opacity) {
        float chipX = x;
        float chipY = y;
        for (String mode : setting.modes()) {
            float chipWidth = this.modeChipWidth(mode);
            if (chipX > x && chipX + chipWidth > x + width) {
                chipX = x;
                chipY += MODE_CHIP_HEIGHT + MODE_CHIP_GAP;
            }

            boolean selected = mode.equals(setting.value());
            int background = selected ? ClickGuiTheme.ACCENT_DARK : 0xB03B4855;
            int foreground = selected ? ClickGuiTheme.TEXT : ClickGuiTheme.MUTED;
            ClickGuiTheme.rectangle(chipWidth, MODE_CHIP_HEIGHT, 4.5f, withOpacity(background, opacity))
                .render(matrix, chipX, chipY, 0.5f);
            this.drawText(context, matrix, mode, chipX + 5.0f, chipY + 4.0f,
                MODE_CHIP_TEXT_SIZE, withOpacity(foreground, opacity));
            chipX += chipWidth + MODE_CHIP_GAP;
        }
    }

    private String modeAt(ModeSetting setting, float x, float y, float width,
                          float mouseX, float mouseY) {
        float chipX = x;
        float chipY = y;
        for (String mode : setting.modes()) {
            float chipWidth = this.modeChipWidth(mode);
            if (chipX > x && chipX + chipWidth > x + width) {
                chipX = x;
                chipY += MODE_CHIP_HEIGHT + MODE_CHIP_GAP;
            }
            if (inside(mouseX, mouseY, chipX, chipY, chipWidth, MODE_CHIP_HEIGHT)) {
                return mode;
            }
            chipX += chipWidth + MODE_CHIP_GAP;
        }
        return null;
    }

    private float settingHeight(Setting<?> setting, float availableWidth) {
        if (!(setting instanceof ModeSetting modeSetting)) {
            return SETTING_HEIGHT;
        }

        float chipX = 0.0f;
        float chipY = 0.0f;
        for (String mode : modeSetting.modes()) {
            float chipWidth = this.modeChipWidth(mode);
            if (chipX > 0.0f && chipX + chipWidth > availableWidth) {
                chipX = 0.0f;
                chipY += MODE_CHIP_HEIGHT + MODE_CHIP_GAP;
            }
            chipX += chipWidth + MODE_CHIP_GAP;
        }
        return 14.0f + chipY + MODE_CHIP_HEIGHT + 5.0f;
    }

    private float modeChipWidth(String mode) {
        return this.textWidth(mode, MODE_CHIP_TEXT_SIZE) + 10.0f;
    }

    private void renderBindLabel(DrawContext context, Matrix4f matrix, Module module, float x, float y, float width,
                                 float opacity) {
        String bind = this.bindingModule == module ? "Press key" : this.bindName(module);
        if (bind.isEmpty()) {
            return;
        }
        int color = this.bindingModule == module ? ClickGuiTheme.ACCENT : ClickGuiTheme.DIM;
        float size = 10.5f;
        float bindWidth = this.textWidth(bind, size);
        float bindX = x + width - 51.0f - bindWidth;
        this.drawText(context, matrix, bind, bindX, y + 16.0f, size, withOpacity(color, opacity));
    }

    private void renderSwitch(Matrix4f matrix, float x, float y, Module module, float opacity) {
        float enabledAmount = this.moduleToggleProgress(module);
        int color = mixColor(ClickGuiTheme.SWITCH_OFF, ClickGuiTheme.ACCENT_DARK, enabledAmount);
        int thumbColor = mixColor(0xFFABB5BC, 0xFFEAF3F8, enabledAmount);
        ClickGuiTheme.rectangle(30.0f, 16.0f, 8.0f, withOpacity(color, opacity))
            .render(matrix, x, y, 0.5f);
        // The knob travels continuously between the two previous fixed
        // positions (x + 2 and x + 16), instead of jumping on a click.
        ClickGuiTheme.rectangle(12.0f, 12.0f, 6.0f, withOpacity(thumbColor, opacity))
            .render(matrix, x + 2.0f + 14.0f * enabledAmount, y + 2.0f, 0.6f);
    }

    private void renderSmallSwitch(Matrix4f matrix, float x, float y, boolean enabled, float opacity) {
        int color = enabled ? ClickGuiTheme.ACCENT_DARK : ClickGuiTheme.SWITCH_OFF;
        ClickGuiTheme.rectangle(29.0f, 15.0f, 7.5f, withOpacity(color, opacity))
            .render(matrix, x, y, 0.5f);
        ClickGuiTheme.rectangle(11.0f, 11.0f, 5.5f,
                withOpacity(enabled ? 0xFFEAF3F8 : 0xFFABB5BC, opacity))
            .render(matrix, x + (enabled ? 16.0f : 2.0f), y + 2.0f, 0.6f);
    }

    private void renderScrollbar(Matrix4f matrix, float x, float y, float height) {
        if (this.maxScroll <= 0.0f) {
            return;
        }
        float thumbHeight = Math.max(34.0f, height * (height / (height + this.maxScroll)));
        float progress = this.scroll / this.maxScroll;
        ClickGuiTheme.rectangle(3.0f, height, 1.5f, 0x663D4851).render(matrix, x, y, 0.6f);
        ClickGuiTheme.rectangle(3.0f, thumbHeight, 1.5f, 0xBB75818B)
            .render(matrix, x, y + (height - thumbHeight) * progress, 0.7f);
    }

    private void renderMark(DrawContext context, Matrix4f matrix, float centerX, float centerY) {
        this.drawText(context, matrix, "S", centerX - this.textWidth("S", 42.0f) / 2.0f + 1.2f,
            centerY - 18.8f, 42.0f, 0xA8356684);
        this.drawText(context, matrix, "S", centerX - this.textWidth("S", 42.0f) / 2.0f,
            centerY - 20.0f, 42.0f, ClickGuiTheme.ACCENT);
    }

    private void renderCategoryIcon(Matrix4f matrix, Category category, float centerX, float centerY, int color) {
        float size = category == Category.MOVEMENT ? 18.0f : 17.0f;
        float x = centerX - size / 2.0f;
        float y = centerY - size / 2.0f;
        switch (category) {
            case COMBAT -> this.renderIcon(matrix, GuiIcon.COMBAT, x, y, size, color);
            case MOVEMENT -> this.renderIcon(matrix, GuiIcon.MOVEMENT, x, y, size, color);
            case RENDER -> this.renderIcon(matrix, GuiIcon.RENDER, x, y, size, color);
            case PLAYER -> this.renderIcon(matrix, GuiIcon.PLAYER, x, y, size, color);
            case MISC -> this.renderIcon(matrix, GuiIcon.SETTINGS, x, y, size, color);
        }
    }

    private void renderIcon(Matrix4f matrix, GuiIcon icon, float x, float y, float size, int color) {
        AbstractTexture texture = ICON_TEXTURES.computeIfAbsent(icon, key ->
            MinecraftClient.getInstance().getTextureManager().getTexture(
                Identifier.of(Sharno.MOD_ID, "textures/gui/icons/" + key.fileName + ".png")
            )
        );
        if (FILTERED_ICON_TEXTURES.putIfAbsent(icon, Boolean.TRUE) == null) {
            RenderSystem.recordRenderCall(() -> texture.setFilter(true, false));
        }
        // The icon shader performs 4x4 sub-pixel supersampling. This emulates
        // the edge quality of a higher GUI scale while keeping the layout and
        // icon dimensions unchanged at Minecraft's 2x setting.
        new IconTextureRenderer(
            new SizeState(size, size),
            new QuadColorState(color),
            0.0f, 0.0f, 1.0f, 1.0f,
            texture.getGlId()
        ).render(matrix, x, y, 0.55f);
    }

    private void renderPlayerHead(DrawContext context, Matrix4f matrix, float x, float y, float size) {
        if (this.client == null || this.client.player == null) {
            ClickGuiTheme.rectangle(size, size, 6.0f, 0xFF24282C).render(matrix, x, y, 0.4f);
            this.drawText(context, matrix, initials(), x + 5.0f, y + 5.5f, 11.0f, ClickGuiTheme.TEXT);
            return;
        }

        Identifier skin = this.client.player.getSkinTextures().texture();
        AbstractTexture texture = this.client.getTextureManager().getTexture(skin);
        texture.setFilter(false, false);

        // Base head: pixels (8..16, 8..16) of a 64x64 skin.
        this.renderSkinLayer(matrix, texture, x, y, size, 8.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f);
        // Hat/overlay: pixels (40..48, 8..16), drawn slightly larger like vanilla.
        float overlay = 1.0f;
        this.renderSkinLayer(matrix, texture, x - overlay, y - overlay, size + overlay * 2.0f,
            40.0f / 64.0f, 8.0f / 64.0f, 8.0f / 64.0f);
    }

    private void renderSkinLayer(Matrix4f matrix, AbstractTexture texture, float x, float y, float size,
                                 float u, float v, float uvSize) {
        new TextureRenderer(
            new SizeState(size, size),
            new QuadRadiusState(5.0f),
            QuadColorState.WHITE,
            1.0f,
            u, v, uvSize, uvSize,
            texture.getGlId()
        ).render(matrix, x, y, 0.55f);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.closing) {
            return true;
        }
        float[] local = this.toLocalMouse(mouseX, mouseY);
        float localX = local[0];
        float localY = local[1];
        float x = this.windowX;
        float y = this.windowY;

        float searchX = x + WINDOW_WIDTH - SEARCH_WIDTH - 48.0f;
        float searchY = y + (HEADER_HEIGHT - SEARCH_HEIGHT) / 2.0f;
        if (button == 0 && inside(localX, localY, searchX, searchY, SEARCH_WIDTH, SEARCH_HEIGHT)) {
            if (this.searchField != null) {
                this.searchField.setFocused(true);
                this.setFocused(this.searchField);
                int cursor = this.searchIndexAt(localX - (searchX + 24.0f));
                this.searchField.setCursor(cursor, Screen.hasShiftDown());
            }
            return true;
        }
        if (button == 0 && this.searchField != null) {
            this.searchField.setFocused(false);
            if (this.getFocused() == this.searchField) {
                this.setFocused(null);
            }
        }

        if (button == 0 && inside(localX, localY,
            x + WINDOW_WIDTH - 42.0f, y + 10.0f, 34.0f, 34.0f)) {
            this.close();
            return true;
        }

        // The entire top strip is draggable, including the logo/S area. Search
        // and close were handled above and therefore remain interactive.
        if (button == 0 && inside(localX, localY, x, y, WINDOW_WIDTH, HEADER_HEIGHT)) {
            this.draggingWindow = true;
            this.windowDragOffsetScreenX = (float) mouseX - this.windowScreenX();
            this.windowDragOffsetScreenY = (float) mouseY - this.windowScreenY();
            return true;
        }

        if (button == 0) {
            float categoryY = y + 73.0f;
            Category[] categories = Category.values();
            for (int index = 0; index < categories.length; index++) {
                float itemY = categoryY + index * 41.0f;
                if (inside(localX, localY, x + 12.0f, itemY, SIDEBAR_WIDTH - 24.0f, 34.0f)) {
                    this.selectCategory(categories[index]);
                    return true;
                }
            }
        }

        for (CardLayout card : this.cards) {
            if (!inside(localX, localY, card.x, card.y, card.width, card.height)) {
                continue;
            }

            if (button == 2) {
                this.bindingModule = card.module;
                this.draggingSlider = null;
                return true;
            }

            if (button == 1 && inside(localX, localY, card.x, card.y, card.width, CARD_MIN_HEIGHT)) {
                this.toggleSettings(card.module);
                return true;
            }

            if (button == 0 && inside(localX, localY, card.x + card.width - 52.0f, card.y + 8.0f, 45.0f, 26.0f)) {
                card.module.toggle();
                return true;
            }

            if (button == 0 && this.settingsExpansion(card.module) >= 0.99f
                    && this.handleSettingClick(card.module.settings(), card.x + 14.0f,
                    card.y + CARD_MIN_HEIGHT + 8.0f, card.width - 28.0f, localX, localY)) {
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && this.draggingWindow) {
            float centeredX = (DESIGN_WIDTH - WINDOW_WIDTH) / 2.0f;
            float centeredY = (DESIGN_HEIGHT - WINDOW_HEIGHT) / 2.0f;

            // Work in framebuffer GUI coordinates. The old DESIGN_WIDTH/HEIGHT
            // clamp only covered the small virtual canvas around the centered
            // window and stopped dragging long before the Minecraft edges.
            float targetScreenX = (float) mouseX - this.windowDragOffsetScreenX;
            float targetScreenY = (float) mouseY - this.windowDragOffsetScreenY;
            float maxScreenX = Math.max(0.0f, this.width - WINDOW_WIDTH * this.scale);
            float maxScreenY = Math.max(0.0f, this.height - WINDOW_HEIGHT * this.scale);
            targetScreenX = clamp(targetScreenX, 0.0f, maxScreenX);
            targetScreenY = clamp(targetScreenY, 0.0f, maxScreenY);

            this.windowOffsetX = (targetScreenX - this.originX) / this.scale - centeredX;
            this.windowOffsetY = (targetScreenY - this.originY) / this.scale - centeredY;
            this.windowX = centeredX + this.windowOffsetX;
            this.windowY = centeredY + this.windowOffsetY;
            return true;
        }
        if (button == 0 && this.draggingSlider != null) {
            float localX = this.toLocalMouse(mouseX, mouseY)[0];
            this.updateSlider(localX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.draggingWindow) {
            this.draggingWindow = false;
            this.rememberWindowPosition();
            return true;
        }
        if (button == 0 && this.draggingSlider != null) {
            this.draggingSlider = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scroll = clamp(this.scroll - (float) verticalAmount * 24.0f, 0.0f, this.maxScroll);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.bindingModule != null) {
            if (keyCode == InputUtil.GLFW_KEY_ESCAPE) {
                this.bindingModule.clearKeyBind();
            } else {
                this.bindingModule.setKeyBind(InputUtil.fromKeyCode(keyCode, scanCode));
            }
            this.bindingModule = null;
            return true;
        }
        if (keyCode == InputUtil.GLFW_KEY_RIGHT_SHIFT) {
            this.close();
            return true;
        }
        if (this.searchField != null && this.searchField.isFocused()) {
            if (keyCode == InputUtil.GLFW_KEY_ESCAPE) {
                this.searchField.setFocused(false);
                this.setFocused(null);
                return true;
            }
            if (keyCode == InputUtil.GLFW_KEY_ENTER) {
                this.searchField.setFocused(false);
                this.setFocused(null);
                return true;
            }
            return this.searchField.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == InputUtil.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (this.searchField != null && this.searchField.isFocused()) {
            return this.searchField.charTyped(toEnglishKeyboardChar(chr), modifiers);
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void close() {
        if (!this.closing) {
            this.rememberWindowPosition();
            this.closing = true;
            this.animationStartedAt = System.currentTimeMillis();
            this.saveConfig();
            this.draggingWindow = false;
            this.draggingSlider = null;
            this.bindingModule = null;
        }
    }

    private void updateTransform() {
        float availableScale = Math.min(this.width / DESIGN_WIDTH, this.height / DESIGN_HEIGHT);
        this.scale = Math.min(GUI_SCALE, availableScale * 0.94f);
        this.originX = (this.width - DESIGN_WIDTH * this.scale) / 2.0f;
        this.originY = (this.height - DESIGN_HEIGHT * this.scale) / 2.0f;

        if (!this.restoredWindowPosition) {
            this.restoredWindowPosition = true;
            if (savedWindowScreenX != null && savedWindowScreenY != null) {
                float centeredX = (DESIGN_WIDTH - WINDOW_WIDTH) / 2.0f;
                float centeredY = (DESIGN_HEIGHT - WINDOW_HEIGHT) / 2.0f;
                float maxScreenX = Math.max(0.0f, this.width - WINDOW_WIDTH * this.scale);
                float maxScreenY = Math.max(0.0f, this.height - WINDOW_HEIGHT * this.scale);
                float restoredX = clamp(savedWindowScreenX, 0.0f, maxScreenX);
                float restoredY = clamp(savedWindowScreenY, 0.0f, maxScreenY);
                this.windowOffsetX = (restoredX - this.originX) / this.scale - centeredX;
                this.windowOffsetY = (restoredY - this.originY) / this.scale - centeredY;
            }
        }
        this.windowX = (DESIGN_WIDTH - WINDOW_WIDTH) / 2.0f + this.windowOffsetX;
        this.windowY = (DESIGN_HEIGHT - WINDOW_HEIGHT) / 2.0f + this.windowOffsetY;
    }

    private void rememberWindowPosition() {
        savedWindowScreenX = this.windowScreenX();
        savedWindowScreenY = this.windowScreenY();
    }

    private float animationProgress() {
        long elapsed = System.currentTimeMillis() - this.animationStartedAt;
        ClickGuiModule.AnimationStyle style = this.animationStyle();
        long duration = this.animationDuration(style, this.closing);
        float linear = clamp(elapsed / (float) duration, 0.0f, 1.0f);
        return this.closing
            ? this.closeAnimation(style, linear)
            : this.openAnimation(style, linear);
    }

    private boolean closingAnimationFinished() {
        if (!this.closing) {
            return false;
        }
        long elapsed = System.currentTimeMillis() - this.animationStartedAt;
        return elapsed >= this.animationDuration(this.animationStyle(), true);
    }

    private ClickGuiModule.AnimationStyle animationStyle() {
        ClickGuiModule module = SharnoClient.clickGuiModule();
        if (module == null) {
            return ClickGuiModule.AnimationStyle.SHARNO;
        }
        return this.closing ? module.closingAnimation() : module.openingAnimation();
    }

    private long animationDuration(ClickGuiModule.AnimationStyle style, boolean closing) {
        if (style == ClickGuiModule.AnimationStyle.PUNCH) {
            return PUNCH_ANIMATION_DURATION_MS;
        }
        return closing ? SHARNO_CLOSE_DURATION_MS : SHARNO_OPEN_DURATION_MS;
    }

    private float openAnimation(ClickGuiModule.AnimationStyle style, float progress) {
        if (style == ClickGuiModule.AnimationStyle.PUNCH) {
            // Punch: DecelerateAnimation.calculation(t) = 1 - (t - 1)^2.
            return 1.0f - (progress - 1.0f) * (progress - 1.0f);
        }
        return 1.0f - (float) Math.pow(1.0f - progress, 3.0f);
    }

    private float closeAnimation(ClickGuiModule.AnimationStyle style, float progress) {
        if (style == ClickGuiModule.AnimationStyle.PUNCH) {
            // The source animation reverses its decelerated output.
            return (1.0f - progress) * (1.0f - progress);
        }
        // Original Sharno closing animation: immediate linear response.
        return 1.0f - progress;
    }

    private float animatedWindowScale(float progress) {
        if (this.animationStyle() == ClickGuiModule.AnimationStyle.PUNCH) {
            // Punch Assembly begins at SHRINK = 0.55 and grows to full size.
            return 0.55f + progress * 0.45f;
        }
        return CLOSED_SCALE + progress * (1.0f - CLOSED_SCALE);
    }

    private float animatedWindowOffsetY(float progress) {
        if (this.animationStyle() == ClickGuiModule.AnimationStyle.PUNCH) {
            // Punch Assembly's lift starts the panel 26 design pixels below.
            return (1.0f - progress) * 26.0f;
        }
        return 0.0f;
    }

    private float categoryTransitionProgress() {
        long elapsed = System.currentTimeMillis() - this.categoryTransitionStartedAt;
        return clamp(elapsed / (float) CATEGORY_TRANSITION_MS, 0.0f, 1.0f);
    }

    private void selectCategory(Category category) {
        if (category == this.selectedCategory) {
            return;
        }

        savedCategory = category;

        // Start the next indicator motion exactly where the current one is,
        // including when the user changes categories before an animation ends.
        this.categoryIndicatorFrom = this.animatedCategoryIndex();
        this.categoryIndicatorTo = category.ordinal();
        this.previousCategory = this.selectedCategory;
        this.categoryTransitionDirection = Integer.compare(category.ordinal(), this.selectedCategory.ordinal());
        if (this.categoryTransitionDirection == 0) {
            this.categoryTransitionDirection = 1;
        }
        this.selectedCategory = category;
        this.categoryTransitionStartedAt = System.currentTimeMillis();
        this.scroll = 0.0f;
        this.maxScroll = 0.0f;
    }

    private float animatedCategoryIndex() {
        float progress = easeInOutCubic(this.categoryTransitionProgress());
        return lerp(this.categoryIndicatorFrom, this.categoryIndicatorTo, progress);
    }

    private float categorySelectionAmount(Category category) {
        float distance = Math.abs(category.ordinal() - this.animatedCategoryIndex());
        return smoothstep(clamp(1.0f - distance, 0.0f, 1.0f));
    }

    private float[] toLocalMouse(double mouseX, double mouseY) {
        float animation = this.animationProgress();
        float animatedScale = this.animatedWindowScale(animation);
        float animatedOffsetY = this.animatedWindowOffsetY(animation);
        float pivotX = this.windowX + WINDOW_WIDTH / 2.0f;
        float pivotY = this.windowY + WINDOW_HEIGHT / 2.0f;
        float unscaledX = (float) ((mouseX - this.originX) / this.scale);
        float unscaledY = (float) ((mouseY - this.originY) / this.scale) - animatedOffsetY;
        return new float[] {
            pivotX + (unscaledX - pivotX) / animatedScale,
            pivotY + (unscaledY - pivotY) / animatedScale
        };
    }

    private List<Module> filteredModules() {
        return this.filteredModules(this.selectedCategory);
    }

    private List<Module> filteredModules(Category category) {
        String query = this.searchText.trim().toLowerCase(Locale.ROOT);
        List<Module> source = query.isEmpty()
            ? SharnoClient.modules().in(category)
            : SharnoClient.modules().modules();
        return source.stream()
            .filter(module -> query.isEmpty()
                || module.name().toLowerCase(Locale.ROOT).contains(query)
                || module.description().toLowerCase(Locale.ROOT).contains(query))
            .toList();
    }

    private float cardHeight(Module module) {
        float settingsHeight = this.settingsHeight(module.settings(), this.cardSettingsWidth());
        return CARD_MIN_HEIGHT + (CARD_MIN_HEIGHT == 0.0f ? 0.0f : 8.0f + settingsHeight)
            * this.settingsExpansion(module);
    }

    private float cardSettingsWidth() {
        float contentWidth = WINDOW_WIDTH - SIDEBAR_WIDTH;
        float columnWidth = (contentWidth - CONTENT_PADDING * 2.0f - CARD_GAP) / 2.0f;
        return columnWidth - 28.0f;
    }

    private float settingsHeight(List<Setting<?>> settings, float width) {
        float height = 0.0f;
        for (Setting<?> setting : settings) {
            if (!setting.visible()) {
                continue;
            }
            height += this.settingHeight(setting, width);
            if (setting instanceof GroupSetting group && group.expanded()) {
                height += this.settingsHeight(group.children(), width - 10.0f);
            }
        }
        return height;
    }

    private boolean handleSettingClick(List<Setting<?>> settings, float x, float y, float width,
                                       float mouseX, float mouseY) {
        float settingY = y;
        for (Setting<?> setting : settings) {
            if (!setting.visible()) {
                continue;
            }
            float rowHeight = this.settingHeight(setting, width);
            if (inside(mouseX, mouseY, x, settingY, width, rowHeight)) {
                if (setting instanceof GroupSetting group) {
                    group.toggleExpanded();
                    return true;
                }
                if (setting instanceof BooleanSetting booleanSetting) {
                    booleanSetting.toggle();
                    return true;
                }
                if (setting instanceof ModeSetting modeSetting) {
                    String mode = this.modeAt(modeSetting, x, settingY + 14.0f, width, mouseX, mouseY);
                    if (mode != null) {
                        modeSetting.set(mode);
                    }
                    return true;
                }
                if (setting instanceof NumberSetting numberSetting) {
                    this.draggingSlider = numberSetting;
                    this.draggingSliderX = x;
                    this.draggingSliderWidth = width;
                    this.updateSlider(mouseX);
                    return true;
                }
            }
            settingY += rowHeight;
            if (setting instanceof GroupSetting group && group.expanded()) {
                if (this.handleSettingClick(group.children(), x + 10.0f, settingY, width - 10.0f, mouseX, mouseY)) {
                    return true;
                }
                settingY += this.settingsHeight(group.children(), width - 10.0f);
            }
        }
        return false;
    }

    private void toggleSettings(Module module) {
        // Убрали this.
        ExpansionState state = settingsExpansion.computeIfAbsent(module, ignored -> new ExpansionState());
        float current = this.settingsExpansion(module);
        state.from = current;
        state.expanded = !state.expanded;
        state.startedAt = System.currentTimeMillis();
        this.scroll = clamp(this.scroll, 0.0f, this.maxScroll);
    }

    private float settingsExpansion(Module module) {
        if (module.settings().stream().noneMatch(Setting::visible)) {
            return 0.0f;
        }
        ExpansionState state = settingsExpansion.get(module);

        // Если состояния нет в карте, проверяем, было ли оно сохранено как "открытое"
        if (state == null) {
            if (loadedExpandedModules.contains(module.name())) {
                state = new ExpansionState();
                state.expanded = true;
                state.from = 1.0f; // Начинаем сразу с полного открытия
                state.startedAt = 0; // Время "0" означает, что анимация уже давно завершилась
                settingsExpansion.put(module, state);
            } else {
                return 0.0f;
            }
        }

        float elapsed = (System.currentTimeMillis() - state.startedAt) / (float) SETTINGS_EXPANSION_MS;
        float progress = easeOutCubic(elapsed);
        return lerp(state.from, state.expanded ? 1.0f : 0.0f, progress);
    }

    /**
     * Returns the current visual switch position for a module.  It detects
     * changes to the module state, so switching by a key bind is animated in
     * exactly the same way as clicking the switch in the ClickGUI.
     */
    private float moduleToggleProgress(Module module) {
        long now = System.currentTimeMillis();
        float target = module.enabled() ? 1.0f : 0.0f;
        // Убрали this.
        ToggleAnimationState state = moduleToggleAnimations.computeIfAbsent(
                module, ignored -> new ToggleAnimationState()
        );

        if (!state.initialized) {
            // ...
            state.initialized = true;
            state.from = target;
            state.to = target;
            state.startedAt = now;
            return target;
        }

        float elapsed = clamp((now - state.startedAt) / (float) MODULE_TOGGLE_ANIMATION_MS, 0.0f, 1.0f);
        float current = lerp(state.from, state.to, easeInOutCubic(elapsed));
        if (Math.abs(state.to - target) > 0.0001f) {
            // Preserve the in-flight position if the module is toggled again
            // before the first movement reaches its destination.
            state.from = current;
            state.to = target;
            state.startedAt = now;
            return current;
        }
        return current;
    }

    private float blurStrength() {
        ClickGuiModule module = SharnoClient.clickGuiModule();
        return module == null ? 1.0f : clamp(module.blurStrength(), 0.0f, 1.0f);
    }

    private String bindName(Module module) {
        if (!module.hasKeyBind()) {
            return "";
        }
        String translationKey = module.keyBind().getTranslationKey();
        String prefix = "key.keyboard.";
        if (translationKey.startsWith(prefix)) {
            return translationKey.substring(prefix.length()).toUpperCase(Locale.ROOT);
        }
        String mousePrefix = "key.mouse.";
        if (translationKey.startsWith(mousePrefix)) {
            return "M" + translationKey.substring(mousePrefix.length());
        }
        return module.keyBind().getLocalizedText().getString();
    }

    private void updateSlider(float mouseX) {
        this.draggingSlider.setProgress((mouseX - this.draggingSliderX) / this.draggingSliderWidth);
    }

    private void centerText(DrawContext context, Matrix4f matrix, String text, float centerX, float y, float size,
                            int color) {
        float width = this.textWidth(text, size);
        this.drawText(context, matrix, text, centerX - width / 2.0f, y, size, color);
    }

    private String fitText(String text, float size, float maxWidth) {
        if (this.textWidth(text, size) <= maxWidth) {
            return text;
        }

        String suffix = "...";
        float suffixWidth = this.textWidth(suffix, size);
        StringBuilder builder = new StringBuilder(text);
        while (!builder.isEmpty() && this.textWidth(builder.toString(), size) + suffixWidth > maxWidth) {
            builder.setLength(builder.length() - 1);
        }
        return builder + suffix;
    }

    private String username() {
        return this.client == null ? "Player" : this.client.getSession().getUsername();
    }

    private String initials() {
        String username = username();
        return username.isEmpty() ? "S" : username.substring(0, 1).toUpperCase(Locale.ROOT);
    }

    private static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.00001) {
            return Integer.toString((int) Math.rint(value));
        }
        return String.format(Locale.ROOT, "%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private static String toEnglishKeyboardText(String text) {
        StringBuilder mapped = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); index++) {
            mapped.append(toEnglishKeyboardChar(text.charAt(index)));
        }
        return mapped.toString();
    }

    private static char toEnglishKeyboardChar(char chr) {
        return switch (chr) {
            case '\u0439' -> 'q';
            case '\u0446' -> 'w';
            case '\u0443' -> 'e';
            case '\u043A' -> 'r';
            case '\u0435' -> 't';
            case '\u043D' -> 'y';
            case '\u0433' -> 'u';
            case '\u0448' -> 'i';
            case '\u0449' -> 'o';
            case '\u0437' -> 'p';
            case '\u0445' -> '[';
            case '\u044A' -> ']';
            case '\u0444' -> 'a';
            case '\u044B' -> 's';
            case '\u0432' -> 'd';
            case '\u0430' -> 'f';
            case '\u043F' -> 'g';
            case '\u0440' -> 'h';
            case '\u043E' -> 'j';
            case '\u043B' -> 'k';
            case '\u0434' -> 'l';
            case '\u0436' -> ';';
            case '\u044D' -> '\'';
            case '\u044F' -> 'z';
            case '\u0447' -> 'x';
            case '\u0441' -> 'c';
            case '\u043C' -> 'v';
            case '\u0438' -> 'b';
            case '\u0442' -> 'n';
            case '\u044C' -> 'm';
            case '\u0431' -> ',';
            case '\u044E' -> '.';
            case '\u0451' -> '`';
            case '\u0419' -> 'Q';
            case '\u0426' -> 'W';
            case '\u0423' -> 'E';
            case '\u041A' -> 'R';
            case '\u0415' -> 'T';
            case '\u041D' -> 'Y';
            case '\u0413' -> 'U';
            case '\u0428' -> 'I';
            case '\u0429' -> 'O';
            case '\u0417' -> 'P';
            case '\u0425' -> '{';
            case '\u042A' -> '}';
            case '\u0424' -> 'A';
            case '\u042B' -> 'S';
            case '\u0412' -> 'D';
            case '\u0410' -> 'F';
            case '\u041F' -> 'G';
            case '\u0420' -> 'H';
            case '\u041E' -> 'J';
            case '\u041B' -> 'K';
            case '\u0414' -> 'L';
            case '\u0416' -> ':';
            case '\u042D' -> '"';
            case '\u042F' -> 'Z';
            case '\u0427' -> 'X';
            case '\u0421' -> 'C';
            case '\u041C' -> 'V';
            case '\u0418' -> 'B';
            case '\u0422' -> 'N';
            case '\u042C' -> 'M';
            case '\u0411' -> '<';
            case '\u042E' -> '>';
            case '\u0401' -> '~';
            default -> chr;
        };
    }

    private static boolean inside(float mouseX, float mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float easeOutCubic(float value) {
        return 1.0f - (float) Math.pow(1.0f - clamp(value, 0.0f, 1.0f), 3.0f);
    }

    private static float easeInOutCubic(float value) {
        float clamped = clamp(value, 0.0f, 1.0f);
        return clamped < 0.5f
            ? 4.0f * clamped * clamped * clamped
            : 1.0f - (float) Math.pow(-2.0f * clamped + 2.0f, 3.0f) / 2.0f;
    }

    private static float smoothstep(float value) {
        float clamped = clamp(value, 0.0f, 1.0f);
        return clamped * clamped * (3.0f - 2.0f * clamped);
    }

    private static float lerp(float from, float to, float progress) {
        return from + (to - from) * clamp(progress, 0.0f, 1.0f);
    }

    private static int withOpacity(int color, float opacity) {
        int alpha = Math.round(((color >>> 24) & 0xFF) * clamp(opacity, 0.0f, 1.0f));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static int mixColor(int from, int to, float progress) {
        float amount = clamp(progress, 0.0f, 1.0f);
        int alpha = Math.round(lerp((from >>> 24) & 0xFF, (to >>> 24) & 0xFF, amount));
        int red = Math.round(lerp((from >>> 16) & 0xFF, (to >>> 16) & 0xFF, amount));
        int green = Math.round(lerp((from >>> 8) & 0xFF, (to >>> 8) & 0xFF, amount));
        int blue = Math.round(lerp(from & 0xFF, to & 0xFF, amount));
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private float windowScreenX() {
        return this.originX + this.windowX * this.scale;
    }

    private float windowScreenY() {
        return this.originY + this.windowY * this.scale;
    }

    private int searchIndexAt(float localTextX) {
        if (localTextX <= 0.0f) {
            return 0;
        }
        for (int index = 1; index <= this.searchText.length(); index++) {
            if (this.textWidth(this.searchText.substring(0, index), SEARCH_TEXT_SIZE) > localTextX) {
                return index - 1;
            }
        }
        return this.searchText.length();
    }

    private record CardLayout(Module module, float x, float y, float width, float height) {
    }

    private static final class ExpansionState {
        private boolean expanded;
        private float from;
        private long startedAt;
    }

    private static final class ToggleAnimationState {
        private boolean initialized;
        private float from;
        private float to;
        private long startedAt;
    }

    private enum GuiIcon {
        COMBAT("swords"),
        MOVEMENT("movement"),
        RENDER("eye"),
        PLAYER("users"),
        SETTINGS("settings"),
        SEARCH("search"),
        CLOSE("x");

        private final String fileName;

        GuiIcon(String fileName) {
            this.fileName = fileName;
        }
    }
}
