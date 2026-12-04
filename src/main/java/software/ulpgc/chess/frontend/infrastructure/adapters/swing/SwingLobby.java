package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.frontend.architecture.model.RoomState;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public final class SwingLobby extends JPanel {

    private final JTextField name = new JTextField();
    private final JTextField joinCode = new JTextField();
    private final JTextField activeCode = new JTextField();
    private final JComboBox<String> color = new JComboBox<>(new String[]{"Blancas", "Negras"});
    private final JComboBox<String> difficulty = new JComboBox<>(new String[]{"Fácil", "Media", "Difícil"});
    private final JComboBox<LobbyTheme> themes = new JComboBox<>(LobbyTheme.values());
    private final JButton create = new JButton("Crear sala");
    private final JButton join = new JButton("Unirse");
    private final JButton bot = new JButton("Crear partida con bot");
    private final JButton refresh = new JButton("Actualizar sala");
    private final JTextArea players = new JTextArea("Crea una sala o introduce un código para unirte.", 2, 40);
    private final JTextArea status = new JTextArea("Introduce tu nombre para empezar.", 2, 40);

    public SwingLobby(String playerName, LobbyTheme theme) {
        super(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        setPreferredSize(new Dimension(690, 680));
        name.setText(playerName);
        difficulty.setSelectedIndex(1);
        color.getAccessibleContext().setAccessibleName("Tus piezas");
        difficulty.getAccessibleContext().setAccessibleName("Dificultad del bot");
        activeCode.setEditable(false);
        activeCode.setToolTipText("El servidor genera este código. Selecciónalo y pulsa Ctrl+C para compartirlo");
        players.getAccessibleContext().setAccessibleName("Jugadores");
        status.getAccessibleContext().setAccessibleName("Mensajes");
        for (JTextArea text : new JTextArea[]{players, status}) {
            text.setEditable(false);
            text.setFocusable(false);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            Dimension size = new Dimension(0, 2 * text.getFontMetrics(text.getFont()).getHeight() + 20);
            text.setPreferredSize(size);
            text.setMinimumSize(size);
        }
        JLabel title = new JLabel("Chess");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 32f));
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.add(title, BorderLayout.WEST);
        header.add(labelled("Tema", themes), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        add(form(), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        themes.setSelectedItem(theme);
        theme.apply(this);
        busy(false);
    }

    private JPanel form() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.gridy = 0;
        cell.weightx = 1;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.insets = new Insets(0, 0, 10, 0);
        form.add(labelled("Tu nombre", name), cell);
        cell.gridy++;
        form.add(create, cell);
        JPanel joinRow = new JPanel(new BorderLayout(10, 0));
        joinRow.add(joinCode, BorderLayout.CENTER);
        joinRow.add(join, BorderLayout.EAST);
        cell.gridy++;
        form.add(labelled("Código de una sala existente", joinRow), cell);
        JPanel botRow = new JPanel(new GridLayout(1, 3, 10, 0));
        botRow.add(color);
        botRow.add(difficulty);
        botRow.add(bot);
        cell.gridy++;
        form.add(labelled("Contra bot: piezas y dificultad", botRow), cell);
        cell.gridy++;
        form.add(labelled("Código de sala generado automáticamente", activeCode), cell);
        cell.gridy++;
        form.add(players, cell);
        cell.gridy++;
        cell.insets = new Insets(0, 0, 0, 0);
        form.add(refresh, cell);
        return form;
    }

    private JPanel labelled(String text, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        JLabel label = new JLabel(text);
        label.setLabelFor(component);
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    public void bind(Runnable onCreate, Runnable onJoin, Runnable onBot,
                     Runnable onRefresh, Consumer<LobbyTheme> onTheme) {
        create.addActionListener(event -> onCreate.run());
        join.addActionListener(event -> onJoin.run());
        bot.addActionListener(event -> onBot.run());
        refresh.addActionListener(event -> onRefresh.run());
        themes.addActionListener(event -> {
            LobbyTheme selected = (LobbyTheme) themes.getSelectedItem();
            selected.apply(this);
            onTheme.accept(selected);
        });
    }

    public String playerName() {
        return name.getText();
    }

    public String roomCode() {
        return joinCode.getText();
    }

    public Color playerColor() {
        return color.getSelectedIndex() == 0 ? Color.White : Color.Black;
    }

    public BotDifficulty botDifficulty() {
        return BotDifficulty.values()[difficulty.getSelectedIndex()];
    }

    public void roomCode(String code) {
        activeCode.setText(code);
    }

    public void room(RoomState room) {
        String black = room.blackName() == null ? "Esperando al segundo jugador" : room.blackName();
        players.setText("Blancas: " + room.whiteName() + "\nNegras: " + black);
        message(switch (room.status()) {
            case InProgress -> room.ready() ? "La partida está lista. Puedes compartir el código de la sala."
                    : "Sala creada. Comparte el código y pulsa Actualizar sala cuando entre tu rival.";
            case WhiteWon -> "Partida terminada. Ganan las blancas.";
            case BlackWon -> "Partida terminada. Ganan las negras.";
            case Draw -> "Partida terminada en tablas.";
        });
        if (room.botDifficulty() != null) {
            message(status.getText() + " Dificultad: " + difficulty.getItemAt(room.botDifficulty().ordinal()) + ".");
        }
    }

    public void message(String text) {
        status.setText(text);
    }

    public void busy(boolean busy) {
        for (JComponent control : new JComponent[]{name, joinCode, color, difficulty, create, join, bot}) {
            control.setEnabled(!busy);
        }
        refresh.setEnabled(!busy && !activeCode.getText().isBlank());
    }
}