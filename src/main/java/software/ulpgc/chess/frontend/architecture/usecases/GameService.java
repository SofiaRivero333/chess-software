package software.ulpgc.chess.frontend.architecture.usecases;

import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.frontend.architecture.model.RoomSession;
import software.ulpgc.chess.frontend.architecture.model.RoomState;
import software.ulpgc.chess.frontend.architecture.ports.in.GameUseCase;
import software.ulpgc.chess.frontend.architecture.ports.out.ChessBackend;

import java.util.concurrent.CompletableFuture;

public final class GameService implements GameUseCase {

    private final ChessBackend backend;

    public GameService(ChessBackend backend) {
        this.backend = backend;
    }

    @Override
    public CompletableFuture<RoomState> getRoom(RoomSession session) {
        return backend.getRoom(session.code());
    }

    @Override
    public CompletableFuture<Void> makeMove(RoomSession session, Move move) {
        return backend.makeMove(session.code(), session.player(), move);
    }

    @Override
    public CompletableFuture<Void> resign(RoomSession session) {
        return backend.resign(session.code(), session.player());
    }

    @Override
    public CompletableFuture<Void> offerDraw(RoomSession session) {
        return backend.offerDraw(session.code(), session.player());
    }

    @Override
    public CompletableFuture<Void> acceptDraw(RoomSession session) {
        return backend.acceptDraw(session.code(), session.player());
    }

    @Override
    public CompletableFuture<Void> rejectDraw(RoomSession session) {
        return backend.rejectDraw(session.code(), session.player());
    }

    @Override
    public CompletableFuture<Void> playBotTurn(RoomSession session) {
        return backend.playBotTurn(session.code());
    }
}