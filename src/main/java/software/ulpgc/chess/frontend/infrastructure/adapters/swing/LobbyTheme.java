package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;

public enum LobbyTheme {

    Light("Claro", new Color(245, 245, 242), Color.WHITE, new Color(35, 38, 34)),
    Dark("Oscuro", new Color(32, 34, 31), new Color(47, 50, 45), new Color(242, 243, 238));

    private final String label;
    private final Color background;
    private final Color surface;
    private final Color foreground;
    private final Color accent = new Color(65, 113, 48);

    LobbyTheme(String label, Color background, Color surface, Color foreground) {
        this.label = label;
        this.background = background;
        this.surface = surface;
        this.foreground = foreground;
    }

    public void apply(Component component) {
        component.setBackground(background);
        component.setForeground(foreground);
        if (component instanceof JTextComponent text) {
            text.setBackground(surface);
            text.setCaretColor(foreground);
            text.setSelectionColor(accent);
            text.setSelectedTextColor(Color.WHITE);
        } else if (component instanceof JComboBox<?>) {
            component.setBackground(surface);
        } else if (component instanceof JButton button) {
            button.setBackground(accent);
            button.setForeground(Color.WHITE);
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) apply(child);
        }
        component.repaint();
    }

    @Override
    public String toString() {
        return label;
    }
}
