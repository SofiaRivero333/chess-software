package software.ulpgc.chess.frontend.architecture.ports.out;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.RoomState;

import java.util.concurrent.CompletableFuture;

public interface ChessBackend {

    CompletableFuture<String> createRoom(Player player);

    CompletableFuture<String> createBotRoom(Player player, Color playerColor, BotDifficulty difficulty);

    CompletableFuture<Void> joinRoom(String roomCode, Player player);

    CompletableFuture<RoomState> getRoom(String roomCode);

    CompletableFuture<Void> makeMove(String roomCode, Player player, Move move);

    CompletableFuture<Void> playBotTurn(String roomCode);

    CompletableFuture<Void> resign(String roomCode, Player player);

    CompletableFuture<Void> offerDraw(String roomCode, Player player);

    CompletableFuture<Void> acceptDraw(String roomCode, Player player);

    CompletableFuture<Void> rejectDraw(String roomCode, Player player);
}