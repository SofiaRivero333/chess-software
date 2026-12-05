package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.frontend.architecture.model.RoomSession;
import software.ulpgc.chess.frontend.architecture.model.RoomState;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

public final class SwingMatchPanel extends JPanel {

    private final JLabel white = new JLabel("Blancas: —");
    private final JLabel black = new JLabel("Negras: —");
    private final JLabel turn = new JLabel("Esperando una sala");
    private final JLabel mode = new JLabel("Partida online");
    private final DefaultTableModel history = new DefaultTableModel(new String[]{"Nº", "Blancas", "Negras"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(history);
    private final JButton resign = new JButton("Rendirse");
    private final JButton offer = new JButton("Ofrecer tablas");
    private final JButton retry = new JButton("Reintentar bot");
    private List<String> shown = List.of();

    public SwingMatchPanel() {
        super(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        setPreferredSize(new Dimension(290, 600));
        JPanel players = new JPanel(new GridLayout(0, 1, 0, 12));
        players.add(new JLabel("PARTIDA"));
        players.add(white);
        players.add(black);
        players.add(mode);
        players.add(turn);
        add(players, BorderLayout.NORTH);
        table.setRowHeight(29);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getAccessibleContext().setAccessibleName("Historial algebraico");
        JScrollPane historyScroll = new JScrollPane(table);
        historyScroll.setColumnHeaderView(table.getTableHeader());
        add(historyScroll, BorderLayout.CENTER);
        JPanel primary = new JPanel(new GridLayout(1, 2, 8, 0));
        primary.add(resign);
        primary.add(offer);
        JPanel actions = new JPanel(new BorderLayout(0, 8));
        actions.add(primary, BorderLayout.NORTH);
        actions.add(retry, BorderLayout.SOUTH);
        add(actions, BorderLayout.SOUTH);
        actions(null, null, true);
    }

    public void bind(Runnable onResign, Runnable onOffer, Runnable onRetry) {
        resign.addActionListener(event -> onResign.run());
        offer.addActionListener(event -> onOffer.run());
        retry.addActionListener(event -> onRetry.run());
    }

    public void reset() {
        white.setText("Blancas: —");
        black.setText("Negras: —");
        turn.setText("Consultando la sala…");
        mode.setText("Partida online");
        history.setRowCount(0);
        shown = List.of();
        actions(null, null, true);
    }

    public void room(RoomState room, RoomSession session) {
        boolean botWhite = room.botDifficulty() != null && session.color() == Color.Black;
        boolean botBlack = room.botDifficulty() != null && !botWhite;
        white.setText("Blancas: " + (botWhite ? "Bot" : room.whiteName()));
        black.setText("Negras: " + (botBlack ? "Bot" : room.blackName() == null ? "Esperando rival" : room.blackName()));
        mode.setText(room.botDifficulty() == null ? "Partida online" : "Bot · " + switch (room.botDifficulty()) {
            case Easy -> "Fácil";
            case Medium -> "Media";
            case Hard -> "Difícil";
        });
        turn.setText(room.status() != GameStatus.InProgress ? "Partida terminada"
                : !room.ready() ? "Esperando al segundo jugador"
                : room.turn() == session.color() ? "Tu turno" : room.botDifficulty() != null ? "Turno del bot" : "Turno del rival");
        if (!shown.equals(room.notation())) {
            history.setRowCount(0);
            for (int i = 0; i < room.notation().size(); i += 2) {
                history.addRow(new Object[]{i / 2 + 1, room.notation().get(i),
                        i + 1 < room.notation().size() ? room.notation().get(i + 1) : ""});
            }
            shown = room.notation();
            if (history.getRowCount() > 0) table.scrollRectToVisible(table.getCellRect(history.getRowCount() - 1, 0, true));
        }
    }

    public void actions(RoomState room, RoomSession session, boolean busy) {
        boolean active = room != null && session != null && room.ready() && room.status() == GameStatus.InProgress;
        resign.setEnabled(active && !busy);
        offer.setEnabled(active && !busy && room.botDifficulty() == null && room.moves().size() >= 2 && room.drawOfferedBy() == null);
        boolean botTurn = active && room.botDifficulty() != null && room.turn() != session.color();
        retry.setVisible(botTurn);
        retry.setEnabled(botTurn && !busy);
    }
}