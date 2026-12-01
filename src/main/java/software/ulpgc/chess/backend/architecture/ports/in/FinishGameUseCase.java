package software.ulpgc.chess.backend.architecture.ports.in;

import software.ulpgc.chess.backend.architecture.model.User;

public interface FinishGameUseCase {

    void resign(String roomCode, User user);

    void offerDraw(String roomCode, User user);

    void acceptDraw(String roomCode, User user);

    void rejectDraw(String roomCode, User user);
}