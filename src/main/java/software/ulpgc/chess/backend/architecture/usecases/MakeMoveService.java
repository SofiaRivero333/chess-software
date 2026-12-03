package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.MakeMoveUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.core.model.Move;

public final class MakeMoveService implements MakeMoveUseCase {

    private final RoomRepository repository;

    public MakeMoveService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public void makeMove(String roomCode, User user, Move move) {
        synchronized (repository) {
            Room room = repository.findByCode(roomCode).orElseThrow();
            room.move(user, move);
            repository.save(room);
        }
    }
}