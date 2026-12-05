package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;

public final class CreateRoomService implements CreateRoomUseCase {

    private final RoomRepository repository;

    public CreateRoomService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public String createRoom(User creator) {
        synchronized (repository) {
            Room room = Room.create(RoomCodeGenerator.generate(repository), creator);
            repository.save(room);
            return room.code();
        }
    }
}