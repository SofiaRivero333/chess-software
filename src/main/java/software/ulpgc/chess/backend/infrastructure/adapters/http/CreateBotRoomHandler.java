package software.ulpgc.chess.backend.infrastructure.adapters.http;

import io.javalin.http.BadRequestResponse;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.backend.architecture.ports.in.CreateBotRoomUseCase;

import java.util.Map;

public final class CreateBotRoomHandler implements Handler {

    private final CreateBotRoomUseCase useCase;

    public CreateBotRoomHandler(CreateBotRoomUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context ctx) {
        CreateBotRoomRequest request = ctx.bodyValidator(CreateBotRoomRequest.class).get();
        String code;
        try {
            code = useCase.createBotRoom(request.user(), request.playerColor(), request.difficulty());
        } catch (IllegalArgumentException exception) {
            throw new BadRequestResponse();
        }
        ctx.status(201).header("Location", "/rooms/" + code).json(Map.of("code", code));
    }
}