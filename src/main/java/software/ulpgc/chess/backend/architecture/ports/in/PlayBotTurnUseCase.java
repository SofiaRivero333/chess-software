package software.ulpgc.chess.backend.architecture.ports.in;

import java.util.concurrent.CompletableFuture;

public interface PlayBotTurnUseCase {

    CompletableFuture<Void> playIfNeeded(String roomCode);
}