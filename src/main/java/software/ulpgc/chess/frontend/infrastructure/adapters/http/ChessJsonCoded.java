package software.ulpgc.chess.frontend.infrastructure.adapters.http;

import com.fasterxml.jackson.databind.JsonNode;
import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.GameEndReason;
import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;
import software.ulpgc.chess.frontend.architecture.model.RoomState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ChessJsonCodec {

    String roomCode(JsonNode data) {
        return text(data, "code");
    }

    RoomState room(JsonNode data) {
        JsonNode squares = data.get("pieces");
        JsonNode history = data.get("moves");
        JsonNode ready = data.get("ready");
        if (squares == null || !squares.isObject() || history == null || !history.isArray()
                || ready == null || !ready.isBoolean()) {
            throw new IllegalArgumentException("Estado de sala incompleto");
        }
        Map<Square, Piece> pieces = new HashMap<>();
        for (Map.Entry<String, JsonNode> entry : squares.properties()) {
            pieces.put(Square.at(entry.getKey()), Piece.valueOf(entry.getValue().asText()));
        }
        List<Move> moves = new ArrayList<>();
        for (JsonNode move : history) moves.add(move(move));
        String offeredBy = optionalText(data, "drawOfferedBy");
        String difficulty = optionalText(data, "botDifficulty");
        JsonNode algebraic = data.get("notation");
        List<String> notation = new ArrayList<>();
        if (algebraic != null && algebraic.isArray()) {
            for (JsonNode text : algebraic) {
                if (!text.isTextual() || text.textValue().isBlank()) throw new IllegalArgumentException("Notación no válida");
                notation.add(text.textValue());
            }
        } else if (!moves.isEmpty() || algebraic != null) {
            throw new IllegalArgumentException("Falta el historial algebraico del servidor");
        }
        return new RoomState(
                roomCode(data), text(data, "whiteName"), optionalText(data, "blackName"),
                Color.valueOf(text(data, "turn")), new Board(pieces), moves, ready.booleanValue(),
                GameStatus.valueOf(text(data, "status")), GameEndReason.valueOf(text(data, "endReason")),
                offeredBy == null ? null : Color.valueOf(offeredBy),
                difficulty == null ? null : BotDifficulty.valueOf(difficulty), notation
        );
    }

    Map<String, Object> move(Move move) {
        Map<String, Object> data = new HashMap<>();
        data.put("from", coordinate(move.from()));
        data.put("to", coordinate(move.to()));
        if (move.promotion() != null) data.put("promotion", move.promotion());
        return data;
    }

    private Move move(JsonNode data) {
        String promotion = optionalText(data, "promotion");
        return new Move(Square.at(text(data, "from")), Square.at(text(data, "to")),
                promotion == null ? null : Piece.valueOf(promotion));
    }

    private String coordinate(Square square) {
        return "" + square.column().symbol() + square.row().value();
    }

    private String text(JsonNode data, String field) {
        JsonNode value = data.get(field);
        if (value == null || !value.isTextual() || value.textValue().isBlank()) {
            throw new IllegalArgumentException("Campo no válido: " + field);
        }
        return value.textValue();
    }

    private String optionalText(JsonNode data, String field) {
        JsonNode value = data.get(field);
        return value == null || value.isNull() ? null : text(data, field);
    }
}
