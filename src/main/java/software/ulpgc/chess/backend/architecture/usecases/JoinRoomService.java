package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;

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