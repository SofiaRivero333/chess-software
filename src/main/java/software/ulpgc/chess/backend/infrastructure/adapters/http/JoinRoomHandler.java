package software.ulpgc.chess.backend.infrastructure.adapters.http;

import io.javalin.http.BadRequestResponse;
import io.javalin.http.ConflictResponse;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.backend.architecture.ports.in.JoinRoomUseCase;

import java.util.NoSuchElementException;

public final class JoinRoomHandler implements Handler {

    private final JoinRoomUseCase useCase;

    public JoinRoomHandler(JoinRoomUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context ctx) {
        String code = ctx.pathParam("code");
        User user = ctx.bodyValidator(User.class).get();

        try {
            useCase.joinRoom(code, user);
        } catch (NoSuchElementException e) {
            throw new NotFoundResponse();
        } catch (IllegalArgumentException e) {
            throw new BadRequestResponse();
        } catch (IllegalStateException e) {
            throw new ConflictResponse();
        }

        ctx.status(204);
    }
}