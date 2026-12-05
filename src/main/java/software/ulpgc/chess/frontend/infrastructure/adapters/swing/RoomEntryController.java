package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.RoomSession;
import software.ulpgc.chess.frontend.architecture.ports.in.LobbyUseCase;
import software.ulpgc.chess.frontend.architecture.ports.out.BackendException;

import javax.swing.SwingUtilities;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.prefs.Preferences;

public final class RoomEntryController implements AutoCloseable {

    private final LobbyUseCase useCase;
    private final SwingWorkspace view;
    private final String playerId;
    private final Preferences preferences;
    private final Consumer<RoomSession> onRoom;
    private final Consumer<Boolean> onBusy;
    private boolean started;
    private boolean busy;
    private boolean closed;

    public RoomEntryController(LobbyUseCase useCase, SwingWorkspace view, String playerId,
                               Preferences preferences, Consumer<RoomSession> onRoom, Consumer<Boolean> onBusy) {
        this.useCase = useCase;
        this.view = view;
        this.playerId = playerId;
        this.preferences = preferences;
        this.onRoom = onRoom;
        this.onBusy = onBusy;
    }

    public void start() {
        if (started || closed) return;
        started = true;
        SwingRoomControls controls = view.controls();
        controls.bind(
                () -> enter(useCase::createRoom, Color.White),
                () -> enter(player -> useCase.joinRoom(controls.joinCode(), player), Color.Black),
                () -> enter(player -> useCase.createBotRoom(player, controls.playerColor(), controls.botDifficulty()),
                        controls.playerColor()),
                theme -> {
                    if (closed) return;
                    preferences.putBoolean("darkTheme", theme == LobbyTheme.Dark);
                    view.theme(theme);
                }
        );
    }

    private void enter(Function<Player, CompletableFuture<String>> action, Color color) {
        if (busy || closed) return;
        Player player = new Player(playerId, view.controls().playerName().strip());
        busy = true;
        view.controls().busy(true);
        onBusy.accept(true);
        view.message("Conectando con la sala…");
        try {
            action.apply(player).whenComplete((code, error) -> SwingUtilities.invokeLater(
                    () -> completed(player, color, code, error)));
        } catch (RuntimeException error) {
            completed(player, color, null, error);
        }
    }

    private void completed(Player player, Color color, String code, Throwable error) {
        if (closed) return;
        busy = false;
        view.controls().busy(false);
        try {
            if (error == null) {
                preferences.put("playerName", player.name());
                view.controls().showRoomCode(code);
                onRoom.accept(new RoomSession(code, player, color));
            } else {
                failed(error);
            }
        } finally {
            onBusy.accept(false);
        }
    }

    private void failed(Throwable error) {
        while (error instanceof CompletionException && error.getCause() != null) error = error.getCause();
        view.message(error instanceof BackendException || error instanceof IllegalArgumentException
                ? error.getMessage() : "No se pudo completar la acción. Consulta la sala antes de repetirla.");
    }

    @Override
    public void close() {
        closed = true;
        view.controls().busy(true);
    }
}