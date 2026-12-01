package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.FinishGameUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;

import java.util.function.BiConsumer;

public final class FinishGameService implements FinishGameUseCase {

    private final RoomRepository repository;

    public FinishGameService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public void resign(String roomCode, User user) {
        updateRoom(roomCode, user, Room::resign);
    }

    @Override
    public void offerDraw(String roomCode, User user) {
        updateRoom(roomCode, user, Room::offerDraw);
    }

    @Override
    public void acceptDraw(String roomCode, User user) {
        updateRoom(roomCode, user, Room::acceptDraw);
    }

    @Override
    public void rejectDraw(String roomCode, User user) {
        updateRoom(roomCode, user, Room::rejectDraw);
    }

    private void updateRoom(String code, User user,
                            BiConsumer<Room, User> action) {
        Room room = repository.findByCode(code)
                .orElseThrow(IllegalArgumentException::new);

        action.accept(room, user);

        repository.save(room);
    }
}