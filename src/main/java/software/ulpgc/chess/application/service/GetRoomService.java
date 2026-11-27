package software.ulpgc.chess.application.service;

import software.ulpgc.chess.application.port.in.GetRoomUseCase;
import software.ulpgc.chess.application.port.out.RoomRepository;
import software.ulpgc.chess.domain.model.Room;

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