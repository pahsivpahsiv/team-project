package ui.themes;

import com.formdev.flatlaf.FlatLightLaf;

public class SetLightLaf extends FlatLightLaf {
    public static boolean setup() {
        return setup( new SetLightLaf() );
    }

    @Override
    public String getName() {
        return "SetLightLaf";
    }
}