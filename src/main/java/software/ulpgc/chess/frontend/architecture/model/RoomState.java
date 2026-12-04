package software.ulpgc.chess.frontend.architecture.model;

import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.GameEndReason;
import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Move;

import java.util.List;

public record RoomState(
        String code,
        String whiteName,
        String blackName,
        Color turn,
        Board board,
        List<Move> moves,
        boolean ready,
        GameStatus status,
        GameEndReason endReason,
        Color drawOfferedBy,
        BotDifficulty botDifficulty
) {

    public RoomState {
        moves = List.copyOf(moves);
    }
}