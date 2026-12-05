package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Color;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public final class SwingRoomControls extends JPanel {

    private final JTextField name = new JTextField();
    private final JTextField joinCode = new JTextField();
    private final JTextField activeCode = new JTextField();
    private final JComboBox<String> color = new JComboBox<>(new String[]{"Blancas", "Negras"});
    private final JComboBox<String> difficulty = new JComboBox<>(new String[]{"Fácil", "Media", "Difícil"});
    private final JComboBox<LobbyTheme> themes = new JComboBox<>(LobbyTheme.values());
    private final JButton create = new JButton("Crear sala");
    private final JButton join = new JButton("Unirse");
    private final JButton bot = new JButton("Crear partida con bot");

    public SwingRoomControls(String playerName, LobbyTheme theme) {
        super(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        name.setText(playerName);
        difficulty.setSelectedIndex(1);
        activeCode.setEditable(false);
        activeCode.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        activeCode.setToolTipText("Selecciona el código y pulsa Ctrl+C para compartirlo");
        color.getAccessibleContext().setAccessibleName("Tus piezas");
        difficulty.getAccessibleContext().setAccessibleName("Dificultad del bot");
        JLabel title = new JLabel("Chess");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 30f));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints cell = new GridBagConstraints();
        cell.gridx = 0;
        cell.gridy = 0;
        cell.weightx = 1;
        cell.fill = GridBagConstraints.HORIZONTAL;
        cell.insets = new Insets(0, 0, 16, 0);
        form.add(labelled("Tu nombre", name), cell);
        cell.gridy++;
        form.add(create, cell);
        cell.gridy++;
        form.add(labelled("Código para unirse", joinCode), cell);
        cell.gridy++;
        form.add(join, cell);
        JPanel choices = new JPanel(new GridLayout(1, 2, 8, 0));
        choices.add(color);
        choices.add(difficulty);
        cell.gridy++;
        form.add(labelled("Contra bot: piezas y dificultad", choices), cell);
        cell.gridy++;
        form.add(bot, cell);
        cell.gridy++;
        form.add(labelled("Tu código de sala", activeCode), cell);
        cell.gridy++;
        form.add(labelled("Tema", themes), cell);
        add(form, BorderLayout.CENTER);
        themes.setSelectedItem(theme);
        theme.apply(this);
    }

    private JPanel labelled(String text, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        JLabel label = new JLabel(text);
        label.setLabelFor(component);
        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    public void bind(Runnable onCreate, Runnable onJoin, Runnable onBot, Consumer<LobbyTheme> onTheme) {
        create.addActionListener(event -> onCreate.run());
        join.addActionListener(event -> onJoin.run());
        bot.addActionListener(event -> onBot.run());
        themes.addActionListener(event -> onTheme.accept((LobbyTheme) themes.getSelectedItem()));
    }

    public String playerName() { return name.getText(); }
    public String joinCode() { return joinCode.getText(); }
    public Color playerColor() { return color.getSelectedIndex() == 0 ? Color.White : Color.Black; }
    public BotDifficulty botDifficulty() {
        return switch (difficulty.getSelectedIndex()) {
            case 0 -> BotDifficulty.Easy;
            case 1 -> BotDifficulty.Medium;
            case 2 -> BotDifficulty.Hard;
            default -> throw new IllegalStateException("Selecciona una dificultad");
        };
    }
    public void showRoomCode(String code) { activeCode.setText(code); }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(270, super.getPreferredSize().height);
    }

    public void busy(boolean busy) {
        for (JComponent control : new JComponent[]{name, joinCode, color, difficulty, create, join, bot}) {
            control.setEnabled(!busy);
        }
    }
}