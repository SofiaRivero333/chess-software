package software.ulpgc.chess.backend.infrastructure;

import io.javalin.Javalin;
import software.ulpgc.chess.backend.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.GetRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.in.MakeMoveUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.backend.architecture.usecases.CreateRoomService;
import software.ulpgc.chess.backend.architecture.usecases.GetRoomService;
import software.ulpgc.chess.backend.architecture.usecases.JoinRoomService;
import software.ulpgc.chess.backend.architecture.usecases.MakeMoveService;
import software.ulpgc.chess.backend.infrastructure.adapters.http.CreateRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.GetRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.JoinRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.http.MakeMoveHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.persistence.InMemoryRoomRepository;

public final class BackendMain {

    public static void main(String[] args) {
        RoomRepository repository = new InMemoryRoomRepository();
        CreateRoomUseCase createRoom = new CreateRoomService(repository);
        GetRoomUseCase getRoom = new GetRoomService(repository);
        JoinRoomUseCase joinRoom = new JoinRoomService(repository);
        MakeMoveUseCase makeMove = new MakeMoveService(repository);

        Javalin.create(config -> {
            config.routes.post("/rooms", new CreateRoomHandler(createRoom));
            config.routes.get("/rooms/{code}", new GetRoomHandler(getRoom));
            config.routes.post("/rooms/{code}/join", new JoinRoomHandler(joinRoom));
            config.routes.post("/rooms/{code}/moves", new MakeMoveHandler(makeMove));
        }).start(8080);
    }
}
