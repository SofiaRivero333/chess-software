package software.ulpgc.chess.application.service;

import software.ulpgc.chess.application.port.in.CreateRoomUseCase;
import software.ulpgc.chess.application.port.out.RoomRepository;
import software.ulpgc.chess.domain.model.Room;
import software.ulpgc.chess.domain.model.User;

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