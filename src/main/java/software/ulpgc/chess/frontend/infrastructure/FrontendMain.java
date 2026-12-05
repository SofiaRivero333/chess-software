package software.ulpgc.chess.frontend.infrastructure;

import software.ulpgc.chess.frontend.architecture.usecases.GameService;
import software.ulpgc.chess.frontend.architecture.usecases.LobbyService;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.HttpChessBackend;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.GameController;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.LobbyTheme;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.RoomEntryController;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.SwingWorkspace;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;
import java.util.UUID;
import java.util.prefs.Preferences;

public final class FrontendMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FrontendMain::open);
    }

    private static void open() {
        HttpChessBackend backend;

        try {
            backend = new HttpChessBackend(
                    URI.create(System.getProperty(
                            "chess.server",
                            "http://127.0.0.1:8080"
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
                "Label", "Button", "TextField", "TextArea",
                "ComboBox", "Table", "TableHeader"
        }) {
            UIManager.put(component + ".font", font);
        }

        Preferences preferences = Preferences
                .userNodeForPackage(FrontendMain.class)
                .node(System.getProperty("chess.profile", "default"));

        String playerId = preferences.get(
                "playerId",
                UUID.randomUUID().toString()
        );
        preferences.put("playerId", playerId);

        LobbyTheme theme = preferences.getBoolean("darkTheme", false)
                ? LobbyTheme.Dark
                : LobbyTheme.Light;

        SwingWorkspace workspace = new SwingWorkspace(
                preferences.get("playerName", ""),
                theme
        );

        GameController game = new GameController(
                new GameService(backend),
                workspace
        );

        RoomEntryController entry = new RoomEntryController(
                new LobbyService(backend),
                workspace,
                playerId,
                preferences,
                game::open,
                game::changingRoom
        );

        game.start();
        entry.start();

        JFrame window = new JFrame("Chess");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setContentPane(workspace);

        Rectangle available = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        window.setMinimumSize(new Dimension(
                Math.min(980, available.width),
                Math.min(620, available.height)
        ));

        window.pack();

        window.setSize(
                Math.min(window.getWidth(), available.width),
                Math.min(window.getHeight(), available.height)
        );

        window.setLocationRelativeTo(null);

        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                entry.close();
                game.close();
                backend.close();
            }
        });

        window.setVisible(true);
    }
}