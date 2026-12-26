package novelhub.ui;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.*;

/** The original Novel Hub colours, kept in one place. */
public final class Theme {
    public static final Color BG = Color.BLACK;
    public static final Color CARD = new Color(30, 30, 30);
    public static final Color BAR = new Color(38, 38, 38);
    public static final Color BORDER = new Color(70, 70, 70);
    public static final Color DRAWER = new Color(64, 64, 64);
    public static final Color TEXT = Color.WHITE;
    public static final Color MUTED = new Color(170, 170, 170);
    public static final Color INPUT = new Color(192, 192, 192);
    public static final Color GREEN = new Color(0, 180, 60);
    public static final Color BLUE = new Color(0, 120, 215);
    public static final Color GREY = new Color(100, 100, 100);
    public static final Color RED = new Color(200, 55, 55);
    public static final Color BRONZE = new Color(205, 127, 50);

    private Theme() { }

    public static Font font(int size) {
        return new Font(Font.SANS_SERIF, Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font(Font.SANS_SERIF, Font.BOLD, size);
    }

    /** Dark colours for the standard Swing pieces (dialogs, drop-downs, tooltips). */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Using default look and feel: " + e.getMessage());
        }
        for (String key : new String[]{"Panel.background", "OptionPane.background", "Viewport.background"})
            UIManager.put(key, new ColorUIResource(CARD));
        for (String key : new String[]{"OptionPane.messageForeground", "Label.foreground"})
            UIManager.put(key, new ColorUIResource(TEXT));
        UIManager.put("Button.background", new ColorUIResource(INPUT));
        UIManager.put("Button.font", new FontUIResource(bold(13)));
        UIManager.put("Label.font", new FontUIResource(font(14)));
        UIManager.put("ComboBox.background", new ColorUIResource(INPUT));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(BLUE));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXT));
    }
}
