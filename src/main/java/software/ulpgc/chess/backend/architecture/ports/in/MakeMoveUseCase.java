package software.ulpgc.chess.backend.architecture.ports.in;

import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.backend.architecture.model.User;

public interface MakeMoveUseCase {

    void makeMove(String roomCode, User user, Move move);
}