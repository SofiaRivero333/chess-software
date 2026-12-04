package software.ulpgc.chess.backend.infrastructure;

import io.javalin.Javalin;
import software.ulpgc.chess.backend.architecture.ports.in.CreateBotRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.FinishGameUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.GetRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.MakeMoveUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.backend.architecture.ports.out.ChessEngine;
import software.ulpgc.chess.backend.architecture.usecases.BotTurnService;
import software.ulpgc.chess.backend.architecture.usecases.CreateBotRoomService;
import software.ulpgc.chess.backend.architecture.usecases.CreateRoomService;
import software.ulpgc.chess.backend.architecture.usecases.FinishGameService;
import software.ulpgc.chess.backend.architecture.usecases.GetRoomService;
import software.ulpgc.chess.backend.architecture.usecases.JoinRoomService;
import software.ulpgc.chess.backend.architecture.usecases.MakeMoveService;
import software.ulpgc.chess.backend.infrastructure.adapters.http.CreateRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.CreateBotRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.PlayBotTurnHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.engine.StockfishEngine;
import software.ulpgc.chess.backend.infrastructure.adapters.http.FinishGameHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.GetRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.JoinRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.MakeMoveHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.persistence.FileRoomRepository;

import java.nio.file.Path;

public final class BackendMain {

    public static void main(String[] args) {
        RoomRepository repository = new FileRoomRepository(Path.of("data", "rooms"));
        Path enginePath = Path.of(System.getProperty("stockfish.path", "tools/stockfish/stockfish.exe"));
        int skillLevel = Integer.parseInt(System.getProperty("stockfish.level", "5"));
        ChessEngine engine = new StockfishEngine(enginePath, skillLevel);
        BotTurnService botTurns = new BotTurnService(repository, engine);
        CreateBotRoomUseCase createBotRoom = new CreateBotRoomService(repository, botTurns);
        CreateRoomUseCase createRoom = new CreateRoomService(repository);
        GetRoomUseCase getRoom = new GetRoomService(repository);
        JoinRoomUseCase joinRoom = new JoinRoomService(repository);
        MakeMoveUseCase makeMove = new MakeMoveService(repository, botTurns);
        FinishGameUseCase finishGame = new FinishGameService(repository);

        Javalin.create(config -> {
            config.routes.post("/rooms", new CreateRoomHandler(createRoom));
            config.routes.post("/rooms/bot", new CreateBotRoomHandler(createBotRoom));
            config.routes.post("/rooms/{code}/bot-turn", new PlayBotTurnHandler(botTurns));
            config.routes.get("/rooms/{code}", new GetRoomHandler(getRoom));
            config.routes.post("/rooms/{code}/join", new JoinRoomHandler(joinRoom));
            config.routes.post("/rooms/{code}/moves", new MakeMoveHandler(makeMove));
            config.routes.post("/rooms/{code}/resign", new FinishGameHandler(finishGame::resign));
            config.routes.post("/rooms/{code}/draw/offer", new FinishGameHandler(finishGame::offerDraw));
            config.routes.post("/rooms/{code}/draw/accept", new FinishGameHandler(finishGame::acceptDraw));
            config.routes.post("/rooms/{code}/draw/reject", new FinishGameHandler(finishGame::rejectDraw));
        }).start(8080);
    }
}