package ui;

import com.formdev.flatlaf.FlatLaf;

import java.awt.*;

/**
 * Palette for cards and backgrounds
 */
public final class SetPalette {
    private SetPalette() {}

    private static final Color[] STANDARD = {
            null, // cards index from 1
            new Color(0xD7263D), // red
            new Color(0x2445C8), // blue
            new Color(0x15853A), // green
    };

    // Okabe-Ito
    private static final Color[] COLORBLIND = {
            null,
            new Color(0xD55E00), // red
            new Color(0x0072B2), // blue
            new Color(0x009E73), // green
    };

    private static final String[] COLOR_NAMES = { null, "R", "B", "G" };

    /**
     * @param index the card's colour parameter, 1 to 3
     */
    public static Color shapeColor(int index, boolean colorblind) {
        if (index < 1 || index > 3) index = 1;
        return colorblind ? COLORBLIND[index] : STANDARD[index];
    }

    public static String colorLetter(int index) {
        if (index < 1 || index > 3) index = 1;
        return COLOR_NAMES[index];
    }

    public static Color cardFace(boolean inverse) {
        return inverse ?
                FlatLaf.isLafDark() ? new Color(0xE9E4D6) : new Color(0xFBF8EF) :
                FlatLaf.isLafDark() ? new Color(0x222120) : new Color(0x201F1E);
    }


    public enum BG { GREEN, BLUE, YELLOW }

    public static Color[] stripeColors(BG bg) {
        boolean dark = FlatLaf.isLafDark();
        return switch (bg) {
            case GREEN -> dark
                    ? new Color[]{ new Color(0x173F2A), new Color(0x12331F) }
                    : new Color[]{ new Color(0x2E7D4F), new Color(0x256B42) };
            case BLUE -> dark
                    ? new Color[]{ new Color(0x172840), new Color(0x122135) }
                    : new Color[]{ new Color(0x8BABD1), new Color(0x7595C1) };
            case YELLOW -> dark
                    ? new Color[]{ new Color(0x886C18), new Color(0x816310) }
                    : new Color[]{ new Color(0xF5E3A0), new Color(0xEDD685) };
        };
    }

    public static Color BG_TEXT = new Color(0xF5F5F0);
    public static Color SELECTION = new Color(0xFFC83D);
    public static Color CARD_EDGE = new Color(0, 0, 0, 90);
}