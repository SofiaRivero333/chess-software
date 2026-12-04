package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.MakeMoveUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.core.model.Move;

public final class MakeMoveService implements MakeMoveUseCase {

    private final RoomRepository repository;
    private final BotTurnService botTurns;

    public MakeMoveService(RoomRepository repository, BotTurnService botTurns) {
        this.repository = repository;
        this.botTurns = botTurns;
    }

    @Override
    public void makeMove(String roomCode, User user, Move move) {
        Room room;
        synchronized (repository) {
            room = repository.findByCode(roomCode).orElseThrow();
            room.move(user, move);
            repository.save(room);
        }
        if (room.botColor() != null) botTurns.startIfNeeded(roomCode);
    }
}