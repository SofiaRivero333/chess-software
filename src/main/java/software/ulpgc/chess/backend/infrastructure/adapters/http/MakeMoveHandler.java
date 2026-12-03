package software.ulpgc.chess.backend.infrastructure.adapters.http;

import io.javalin.http.BadRequestResponse;
import io.javalin.http.ConflictResponse;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.NotFoundResponse;
import software.ulpgc.chess.backend.architecture.ports.in.MakeMoveUseCase;

import java.util.NoSuchElementException;

public final class MakeMoveHandler implements Handler {

    private final MakeMoveUseCase useCase;

    public MakeMoveHandler(MakeMoveUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context ctx) {
        String code = ctx.pathParam("code");
        MakeMoveRequest request = ctx.bodyValidator(MakeMoveRequest.class).get();

        try {
            useCase.makeMove(code, request.user(), request.move().toMove());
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