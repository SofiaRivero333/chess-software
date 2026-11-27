package software.ulpgc.chess.application.service;

import software.ulpgc.chess.application.port.in.MakeMoveUseCase;
import software.ulpgc.chess.application.port.out.RoomRepository;
import software.ulpgc.chess.domain.model.Move;
import software.ulpgc.chess.domain.model.Room;
import software.ulpgc.chess.domain.model.User;

public final class MakeMoveService implements MakeMoveUseCase {

    private final RoomRepository repository;

    public MakeMoveService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public void makeMove(String roomCode, User user, Move move) {
        Room room = repository.findByCode(roomCode)
                .orElseThrow(IllegalArgumentException::new);

        room.move(user, move);

        repository.save(room);
    }
}