package software.ulpgc.chess.application.service;

import software.ulpgc.chess.application.port.in.JoinRoomUseCase;
import software.ulpgc.chess.application.port.out.RoomRepository;
import software.ulpgc.chess.domain.model.Room;
import software.ulpgc.chess.domain.model.User;

public final class JoinRoomService implements JoinRoomUseCase {

    private final RoomRepository repository;

    public JoinRoomService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public void joinRoom(String roomCode, User user) {
        Room room = repository.findByCode(roomCode)
                .orElseThrow(IllegalArgumentException::new);

        room.join(user);

        repository.save(room);
    }
}