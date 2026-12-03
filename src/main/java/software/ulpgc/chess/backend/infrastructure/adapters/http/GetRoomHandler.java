package software.ulpgc.chess.backend.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.ports.in.GetRoomUseCase;

public final class GetRoomHandler implements Handler {

    private final GetRoomUseCase useCase;

    public GetRoomHandler(GetRoomUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context ctx) {
        String code = ctx.pathParam("code");

        Room room;
        try {
            room = useCase.getRoom(code);
        } catch (IllegalArgumentException e) {
            throw new NotFoundResponse();
        }

        ctx.json(RoomResponse.from(room));
    }
}