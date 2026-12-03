package software.ulpgc.chess.backend.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.CreateRoomUseCase;

import java.util.Map;

public final class CreateRoomHandler implements Handler {

    private final CreateRoomUseCase useCase;

    public CreateRoomHandler(CreateRoomUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context ctx) {
        User creator = ctx.bodyValidator(User.class).get();
        String code = useCase.createRoom(creator);

        ctx.status(201)
                .header("Location", "/rooms/" + code)
                .json(Map.of("code", code));
    }
}