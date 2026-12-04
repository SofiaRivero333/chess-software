package software.ulpgc.chess.backend.infrastructure.adapters.persistence;

import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.model.User;
import software.ulpgc.chess.core.domain.Game;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.GameEndReason;
import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Move;

import java.util.List;

record RoomSnapshot(
        String code,
        User white,
        User black,
        List<Move> moves,
        GameStatus status,
        GameEndReason endReason,
        Color drawOfferedBy,
        Color botColor,
        BotDifficulty botDifficulty
) {

    RoomSnapshot {
        moves = List.copyOf(moves);
    }

    static RoomSnapshot from(Room room) {
        return new RoomSnapshot(
                room.code(), room.white(), room.black(), room.moves(),
                room.status(), room.endReason(), room.drawOfferedBy(), room.botColor(), room.botDifficulty()
        );
    }

    Room toRoom() {
        Game game = Game.restore(moves, status, endReason, drawOfferedBy);
        return Room.restore(code, white, black, game, botColor, botDifficulty);
    }
}