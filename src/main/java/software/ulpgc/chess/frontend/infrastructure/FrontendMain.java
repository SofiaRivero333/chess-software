package software.ulpgc.chess.frontend.infrastructure;

import software.ulpgc.chess.frontend.architecture.usecases.LobbyService;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.HttpChessBackend;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.LobbyController;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.LobbyTheme;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.SwingLobby;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;
import java.util.UUID;
import java.util.prefs.Preferences;

public final class FrontendMain {

    static void main(String[] args) {
        SwingUtilities.invokeLater(FrontendMain::open);
    }

    private static void open() {
        HttpChessBackend backend;
        try {
            backend = new HttpChessBackend(
                    URI.create(System.getProperty(
                            "chess.server", "http://127.0.0.1:8080"
                    ))
            );
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    null,
                    "Revisa la dirección del servidor en chess.server",
                    "Chess",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        for (String component : new String[]{
                "Label", "Button", "TextField", "TextArea", "ComboBox"
        }) {
            UIManager.put(component + ".font", font);
        }

        Preferences preferences = Preferences.userNodeForPackage(FrontendMain.class)
                .node(System.getProperty("chess.profile", "default"));

        String playerId = preferences.get("playerId", UUID.randomUUID().toString());
        preferences.put("playerId", playerId);

        LobbyTheme theme = preferences.getBoolean("darkTheme", false)
                ? LobbyTheme.Dark : LobbyTheme.Light;

        SwingLobby lobby = new SwingLobby(
                preferences.get("playerName", ""), theme
        );

        LobbyController controller = new LobbyController(
                new LobbyService(backend), lobby, playerId, preferences
        );
        controller.start();

        JFrame window = new JFrame("Chess — Inicio");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setContentPane(lobby);
        window.setMinimumSize(new Dimension(690, 720));
        window.pack();
        window.setLocationRelativeTo(null);

        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                controller.close();
                backend.close();
            }
        });

        window.setVisible(true);
    }
}