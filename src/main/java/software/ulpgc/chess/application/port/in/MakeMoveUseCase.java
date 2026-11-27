package software.ulpgc.chess.application.port.in;

import software.ulpgc.chess.domain.model.Move;
import software.ulpgc.chess.domain.model.User;

public interface MakeMoveUseCase {

    void makeMove(String roomCode, User user, Move move);
}