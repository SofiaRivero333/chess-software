package software.ulpgc.chess.backend.architecture.ports.out;

import software.ulpgc.chess.core.model.Move;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface ChessEngine {

    CompletableFuture<Move> chooseMove(List<Move> moves);
}