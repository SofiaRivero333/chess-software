package software.ulpgc.chess.backend.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.NotFoundResponse;
import io.javalin.http.ServiceUnavailableResponse;
import software.ulpgc.chess.backend.architecture.ports.in.PlayBotTurnUseCase;

import java.util.NoSuchElementException;
import java.util.concurrent.CompletionException;

public final class PlayBotTurnHandler implements Handler {

    private final PlayBotTurnUseCase useCase;

    public PlayBotTurnHandler(PlayBotTurnUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context ctx) {
        String code = ctx.pathParam("code");
        try {
            useCase.playIfNeeded(code).join();
        } catch (CompletionException exception) {
            if (exception.getCause() instanceof NoSuchElementException) {
                throw new NotFoundResponse();
            }
            throw new ServiceUnavailableResponse("No se pudo completar el turno del bot; vuelve a intentarlo");
        }
        ctx.status(204);
    }
}