package software.ulpgc.chess.frontend.architecture.ports.in;

import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.RoomState;

import java.util.concurrent.CompletableFuture;

public interface LobbyUseCase {

    CompletableFuture<String> createRoom(Player player);

    CompletableFuture<String> joinRoom(String code, Player player);

    CompletableFuture<String> createBotRoom(Player player, Color playerColor, BotDifficulty difficulty);

    CompletableFuture<RoomState> getRoom(String code);
}