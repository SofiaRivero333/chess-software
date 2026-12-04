package software.ulpgc.chess.frontend.infrastructure.adapters.http;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.RoomState;
import software.ulpgc.chess.frontend.architecture.ports.out.ChessBackend;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class HttpChessBackend implements ChessBackend, AutoCloseable {

    private final JsonHttpClient http;
    private final ChessJsonCodec json = new ChessJsonCodec();

    public HttpChessBackend(URI server) {
        this.http = new JsonHttpClient(server);
    }

    @Override
    public CompletableFuture<String> createRoom(Player player) {
        return http.post("rooms", player, json::roomCode);
    }

    @Override
    public CompletableFuture<String> createBotRoom(Player player, Color playerColor, BotDifficulty difficulty) {
        return http.post("rooms/bot", Map.of("user", player, "playerColor", playerColor,
                "difficulty", difficulty), json::roomCode);
    }

    @Override
    public CompletableFuture<Void> joinRoom(String roomCode, Player player) {
        return http.post(roomPath(roomCode) + "/join", player);
    }

    @Override
    public CompletableFuture<RoomState> getRoom(String roomCode) {
        return http.get(roomPath(roomCode), json::room);
    }

    @Override
    public CompletableFuture<Void> makeMove(String roomCode, Player player, Move move) {
        return http.post(roomPath(roomCode) + "/moves", Map.of("user", player, "move", json.move(move)));
    }

    @Override
    public CompletableFuture<Void> playBotTurn(String roomCode) {
        return http.post(roomPath(roomCode) + "/bot-turn", null);
    }

    @Override
    public CompletableFuture<Void> resign(String roomCode, Player player) {
        return http.post(roomPath(roomCode) + "/resign", player);
    }

    @Override
    public CompletableFuture<Void> offerDraw(String roomCode, Player player) {
        return http.post(roomPath(roomCode) + "/draw/offer", player);
    }

    @Override
    public CompletableFuture<Void> acceptDraw(String roomCode, Player player) {
        return http.post(roomPath(roomCode) + "/draw/accept", player);
    }

    @Override
    public CompletableFuture<Void> rejectDraw(String roomCode, Player player) {
        return http.post(roomPath(roomCode) + "/draw/reject", player);
    }

    private String roomPath(String code) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Indica el código de la sala");
        return "rooms/" + URLEncoder.encode(code, StandardCharsets.UTF_8).replace("+", "%20");
    }

    @Override
    public void close() {
        http.close();
    }
}