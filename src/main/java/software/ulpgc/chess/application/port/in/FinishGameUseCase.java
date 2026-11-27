package software.ulpgc.chess.application.port.in;

import software.ulpgc.chess.domain.model.User;

public interface FinishGameUseCase {

    void resign(String roomCode, User user);

    void offerDraw(String roomCode, User user);

    void acceptDraw(String roomCode, User user);

    void rejectDraw(String roomCode, User user);
}