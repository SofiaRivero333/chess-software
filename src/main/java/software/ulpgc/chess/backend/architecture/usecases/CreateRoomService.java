package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;

import java.util.UUID;

public final class CreateRoomService implements CreateRoomUseCase {

    private final RoomRepository repository;

    public CreateRoomService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public String createRoom(User creator) {
        Room room = Room.create(UUID.randomUUID().toString(), creator);

        repository.save(room);

        return room.code();
    }
}