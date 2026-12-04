package app;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import com.jthemedetecor.OsThemeDetector;
import ui.themes.SetDarkLaf;
import ui.themes.SetLightLaf;

/**
 * Sets up FlatLaf
 */
// TODO: Do more with this
public class FlatLafSetup {
    public static void init(){
        final OsThemeDetector detector = OsThemeDetector.getDetector();
        changeTheme(detector.isDark());
        detector.registerListener(FlatLafSetup::changeTheme);
    }

    private static void changeTheme(Boolean isDark) {
        FlatLaf.setGlobalExtraDefaults(java.util.Map.of("@accentColor", "#7B4DE8"));
        javax.swing.UIManager.put("Button.arc", 999);
        javax.swing.UIManager.put("Component.arc", 14);
        javax.swing.UIManager.put("Button.margin", new java.awt.Insets(10, 28, 10, 28));
        javax.swing.UIManager.put("Component.focusWidth", 2);

        if (isDark) {
            // The OS switched to a dark theme
            SetLightLaf.setup();
        } else {
            // The OS switched to a light theme
            SetLightLaf.setup();
        }
    }
}
