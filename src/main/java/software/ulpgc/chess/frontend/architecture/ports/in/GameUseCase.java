package software.ulpgc.chess.frontend.architecture.ports.in;

import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.frontend.architecture.model.RoomSession;
import software.ulpgc.chess.frontend.architecture.model.RoomState;

import java.util.concurrent.CompletableFuture;

public interface GameUseCase {
    CompletableFuture<RoomState> getRoom(RoomSession session);
    CompletableFuture<Void> makeMove(RoomSession session, Move move);
    CompletableFuture<Void> resign(RoomSession session);
    CompletableFuture<Void> offerDraw(RoomSession session);
    CompletableFuture<Void> acceptDraw(RoomSession session);
    CompletableFuture<Void> rejectDraw(RoomSession session);
    CompletableFuture<Void> playBotTurn(RoomSession session);
}