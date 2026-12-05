package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import javax.swing.*;
import java.awt.*;
import java.util.function.BiConsumer;

public final class SwingWorkspace extends JPanel {

    private final SwingRoomControls controls;
    private final SwingBoard board = new SwingBoard();
    private final SwingMatchPanel match = new SwingMatchPanel();
    private final BiConsumer<SwingDrawOffer, Component> showOffer;
    private SwingDrawOffer drawOffer;
    private LobbyTheme currentTheme;
    private final JTextArea status = new JTextArea("Introduce tu nombre para crear una sala o unirte.", 2, 40);

    public SwingWorkspace(String playerName, LobbyTheme theme) {
        this(playerName, theme, SwingDrawOffer::open);
    }

    public SwingWorkspace(String playerName, LobbyTheme theme, BiConsumer<SwingDrawOffer, Component> showOffer) {
        super(new BorderLayout(16, 16));
        this.showOffer = showOffer;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setPreferredSize(new Dimension(1240, 760));
        controls = new SwingRoomControls(playerName, theme);
        JScrollPane sidebar = new JScrollPane(controls, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sidebar.setBorder(BorderFactory.createEmptyBorder());
        sidebar.setPreferredSize(new Dimension(280, 600));
        add(sidebar, BorderLayout.WEST);
        add(board, BorderLayout.CENTER);
        add(match, BorderLayout.EAST);
        status.setEditable(false);
        status.setFocusable(false);
        status.setLineWrap(true);
        status.setWrapStyleWord(true);
        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        status.setPreferredSize(new Dimension(0, 2 * status.getFontMetrics(status.getFont()).getHeight() + 16));
        status.getAccessibleContext().setAccessibleName("Mensajes de la partida");
        add(status, BorderLayout.SOUTH);
        theme(theme);
    }

    public SwingRoomControls controls() { return controls; }
    public SwingBoard board() { return board; }
    public SwingMatchPanel match() { return match; }
    public void message(String text) {
        status.setText(text);
        status.setCaretPosition(0);
    }
    public void drawOffer(boolean visible, boolean busy, Runnable accept, Runnable reject) {
        if (!visible) {
            if (drawOffer != null) drawOffer.close();
            drawOffer = null;
        } else if (drawOffer == null) {
            drawOffer = new SwingDrawOffer(accept, reject);
            currentTheme.apply(drawOffer);
            drawOffer.busy(busy);
            showOffer.accept(drawOffer, this);
        } else {
            drawOffer.busy(busy);
        }
    }

    public void theme(LobbyTheme theme) {
        currentTheme = theme;
        theme.apply(this);
        board.theme(theme);
        if (drawOffer != null) theme.apply(drawOffer);
    }
}
