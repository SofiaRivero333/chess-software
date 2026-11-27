package software.ulpgc.chess.application.port.in;

import software.ulpgc.chess.domain.model.User;

public interface CreateRoomUseCase {

    String createRoom(User creator);
}