package ui.themes;

import com.formdev.flatlaf.FlatDarkLaf;

public class SetDarkLaf extends FlatDarkLaf {
    public static boolean setup() {
        return setup( new SetDarkLaf() );
    }

    @Override
    public String getName() {
        return "SetDarkLaf";
    }
}