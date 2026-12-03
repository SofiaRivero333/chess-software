package software.ulpgc.chess.backend.infrastructure;

import io.javalin.Javalin;
import software.ulpgc.chess.backend.architecture.ports.in.GetRoomUseCase;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.backend.architecture.usecases.GetRoomService;
import software.ulpgc.chess.backend.infrastructure.adapters.http.GetRoomHandler;
import software.ulpgc.chess.backend.infrastructure.adapters.persistence.InMemoryRoomRepository;

public final class BackendMain {

    static void main(String[] args) {
        RoomRepository repository = new InMemoryRoomRepository();
        GetRoomUseCase getRoom = new GetRoomService(repository);

        Javalin.create(config -> {
            config.routes.get("/rooms/{code}", new GetRoomHandler(getRoom));
        }).start(8080);
    }
}