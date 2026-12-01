package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.ports.in.GetRoomUseCase;

public final class GetRoomService implements GetRoomUseCase {

    private final RoomRepository repository;

    public GetRoomService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public Room getRoom(String roomCode) {
        return repository.findByCode(roomCode)
                .orElseThrow(IllegalArgumentException::new);
    }
}