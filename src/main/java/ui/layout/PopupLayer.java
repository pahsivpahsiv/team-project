package ui.layout;

import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;

/**
 * A dimmed overlay over the whole window that blocks clicks
 */
public final class PopupLayer {
    private static final Color DIM = new Color(67, 67, 67, 100); // (～⁶￣▽￣)～⁷

    private final JLayeredPane layeredPane;
    private final JPanel overlay;
    private final JPanel content;

    private PopupLayer(JLayeredPane layeredPane, JPanel overlay, JPanel content) {
        this.layeredPane = layeredPane;
        this.overlay = overlay;
        this.content = content;
    }

    /**
     * Opens an empty overlay over the window that contains windowComponent, then grafts
     */
    public static PopupLayer open(JComponent windowComponent) {
        JLayeredPane layeredPane = SwingUtilities.getRootPane(windowComponent).getLayeredPane();

        JPanel overlay = getOverlay(layeredPane);

        UIPartition partition = new UIPartition(overlay, UIPartitionConstants.get3x3(), UIPartition.ImageType.Default);
        partition.map.values().forEach(cell -> cell.setOpaque(false));
        JPanel content = partition.map.get(UIPartitionConstants.CENTER.getCode());

        layeredPane.add(overlay, JLayeredPane.POPUP_LAYER);
        layeredPane.revalidate();
        layeredPane.repaint();
        return new PopupLayer(layeredPane, overlay, content);
    }

    @NotNull
    private static JPanel getOverlay(JLayeredPane layeredPane) {
        JPanel overlay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        overlay.setOpaque(false);
        overlay.setBackground(DIM);
        overlay.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
        // Dummy listener to stop buttons below from catching clicks
        overlay.addMouseListener(new MouseAdapter() {});
        return overlay;
    }

    public JPanel content() { return content; }

    public void close() {
        layeredPane.remove(overlay);
        layeredPane.repaint();
    }
}