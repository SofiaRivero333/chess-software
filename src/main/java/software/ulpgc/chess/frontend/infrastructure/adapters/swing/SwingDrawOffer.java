package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import javax.swing.*;
import java.awt.*;

public final class SwingDrawOffer extends JPanel implements AutoCloseable {

    private final JButton accept = new JButton("Aceptar");
    private final JButton reject = new JButton("Rechazar");
    private final JLabel detail =
            new JLabel("¿Quieres terminar la partida?");

    private JDialog window;
    private boolean closed;

    public SwingDrawOffer(Runnable onAccept, Runnable onReject) {
        super(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel message =
                new JLabel("¡El otro jugador te ha ofrecido tablas!");
        message.setFont(message.getFont().deriveFont(Font.BOLD, 16f));

        add(message, BorderLayout.NORTH);
        add(detail, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.add(accept);
        buttons.add(reject);
        add(buttons, BorderLayout.SOUTH);

        accept.addActionListener(event -> {
            if (!closed) onAccept.run();
        });
        reject.addActionListener(event -> {
            if (!closed) onReject.run();
        });

        getAccessibleContext().setAccessibleName("Oferta de tablas del rival");
    }

    public void open(Component parent) {
        if (closed || window != null) return;

        window = new JDialog(
                SwingUtilities.getWindowAncestor(parent),
                "Oferta de tablas",
                Dialog.ModalityType.DOCUMENT_MODAL
        );
        window.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        window.setContentPane(this);
        window.setResizable(false);
        window.pack();
        window.setLocationRelativeTo(parent);

        SwingUtilities.invokeLater(() -> {
            if (!closed) window.setVisible(true);
        });
    }

    public void busy(boolean busy) {
        accept.setEnabled(!busy && !closed);
        reject.setEnabled(!busy && !closed);
        detail.setText(busy
                ? "Comprobando la respuesta…"
                : "¿Quieres terminar la partida en tablas?");
    }

    public boolean isOpen() {
        return !closed;
    }

    @Override
    public void close() {
        closed = true;
        busy(false);
        if (window != null) window.dispose();
    }
}