package app;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import com.jthemedetecor.OsThemeDetector;
import ui.themes.SetDarkLaf;
import ui.themes.SetLightLaf;
import use_case.update_settings.Theme;

import javax.swing.*;

/**
 * Sets up FlatLaf
 */
// TODO: Do more with this
public class FlatLafSetup {
    private static final OsThemeDetector detector = OsThemeDetector.getDetector();
    private static Theme selected;

    static {
        detector.registerListener(isDark -> SwingUtilities.invokeLater(() -> {
            if (selected == Theme.SYSTEM) changeTheme(isDark);
        }));
    }

    public static void apply(Theme theme) {
        selected = theme;
        changeTheme(theme == Theme.DARK || (theme == Theme.SYSTEM && detector.isDark()));
    }

    private static void changeTheme(Boolean isDark) {
        FlatLaf.setGlobalExtraDefaults(java.util.Map.of("@accentColor", "#7B4DE8"));
        javax.swing.UIManager.put("Button.arc", 999);
        javax.swing.UIManager.put("Component.arc", 14);
        javax.swing.UIManager.put("Button.margin", new java.awt.Insets(10, 28, 10, 28));
        javax.swing.UIManager.put("Component.focusWidth", 2);

        if (isDark) {
            SetDarkLaf.setup();
        } else {
            SetLightLaf.setup();
        }
        FlatLaf.updateUI();
    }
}
