package com.sharno.module.impl.render;

import com.sharno.module.Category;
import com.sharno.module.Module;
import com.sharno.module.setting.ModeSetting;
import com.sharno.module.setting.NumberSetting;

/**
 * Settings carrier for the ClickGUI. It intentionally does not need to be
 * enabled: its settings configure the GUI opened by Right Shift.
 */
public final class ClickGuiModule extends Module {

    public enum AnimationStyle {
        SHARNO("Sharno"),
        PUNCH("Punch");

        private final String displayName;

        AnimationStyle(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return this.displayName;
        }

        public static AnimationStyle fromSetting(String value) {
            for (AnimationStyle style : values()) {
                if (style.displayName.equals(value)) {
                    return style;
                }
            }
            return SHARNO;
        }
    }

    private final ModeSetting openingAnimation = add(new ModeSetting(
        "Opening animation",
        AnimationStyle.PUNCH.displayName(),
        AnimationStyle.PUNCH.displayName(),
        AnimationStyle.SHARNO.displayName()
    ));
    private final ModeSetting closingAnimation = add(new ModeSetting(
        "Closing animation",
        AnimationStyle.PUNCH.displayName(),
        AnimationStyle.PUNCH.displayName(),
        AnimationStyle.SHARNO.displayName()
    ));
    /** Blur strength for the world behind the ClickGUI. */
    private final NumberSetting blur = add(new NumberSetting(
        "Blur",
        1.0D,
        0.0D,
        1.0D,
        0.01D
    ));
    public ClickGuiModule() {
        super("ClickGUI", "Configures ClickGUI animations and blur.", Category.RENDER);
    }

    public AnimationStyle openingAnimation() {
        return AnimationStyle.fromSetting(this.openingAnimation.value());
    }

    public AnimationStyle closingAnimation() {
        return AnimationStyle.fromSetting(this.closingAnimation.value());
    }

    /** A normalized backdrop-blur strength selected in the ClickGUI. */
    public float blurStrength() {
        return this.blur.value().floatValue();
    }

}
