package software.ulpgc.chess.backend.infrastructure.adapters.http;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.core.domain.AlgebraicNotation;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.GameEndReason;
import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record RoomResponse(
        String code,
        String whiteName,
        String blackName,
        Color turn,
        Map<String, Piece> pieces,
        List<MoveDto> moves,
        boolean ready,
        GameStatus status,
        GameEndReason endReason,
        Color drawOfferedBy,
        BotDifficulty botDifficulty,
        List<String> notation
) {

    public RoomResponse {
        pieces = Map.copyOf(pieces);
        moves = List.copyOf(moves);
        notation = List.copyOf(notation);
    }

    public static RoomResponse from(Room room) {
        Map<String, Piece> pieces = new HashMap<>();

        for (Map.Entry<Square, Piece> entry
                : room.board().pieces().entrySet()) {
            pieces.put(coordinate(entry.getKey()), entry.getValue());
        }

        List<MoveDto> moves = room.moves().stream()
                .map(move -> new MoveDto(
                        coordinate(move.from()),
                        coordinate(move.to()),
                        move.promotion()
                ))
                .toList();

        return new RoomResponse(
                room.code(),
                room.white().name(),
                room.black() == null ? null : room.black().name(),
                room.turn(),
                pieces,
                moves,
                room.isReady(),
                room.status(),
                room.endReason(),
                room.drawOfferedBy(),
                room.botDifficulty(),
                new AlgebraicNotation().history(room.moves())
        );
    }

    private static String coordinate(Square square) {
        return "" + square.column().symbol() + square.row().value();
    }
}