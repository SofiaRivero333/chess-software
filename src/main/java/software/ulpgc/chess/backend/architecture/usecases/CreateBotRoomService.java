package software.ulpgc.chess.backend.architecture.usecases;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.CreateBotRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;

import java.util.UUID;

public final class CreateBotRoomService implements CreateBotRoomUseCase {

    private final RoomRepository repository;
    private final BotTurnService botTurns;

    public CreateBotRoomService(RoomRepository repository, BotTurnService botTurns) {
        this.repository = repository;
        this.botTurns = botTurns;
    }

    @Override
    public String createBotRoom(User creator, Color playerColor, BotDifficulty difficulty) {
        User bot = new User(UUID.randomUUID().toString(), "Stockfish");
        Room room;
        synchronized (repository) {
            room = Room.createWithBot(
                    RoomCodeGenerator.generate(repository), creator, bot, playerColor, difficulty
            );
            repository.save(room);
        }
        botTurns.startIfNeeded(room.code());
        return room.code();
    }
}