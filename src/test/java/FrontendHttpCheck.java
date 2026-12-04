import software.ulpgc.chess.core.model.Board;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.GameEndReason;
import software.ulpgc.chess.core.model.GameStatus;
import software.ulpgc.chess.core.model.Move;
import software.ulpgc.chess.core.model.Piece;
import software.ulpgc.chess.core.model.Square;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.RoomState;
import software.ulpgc.chess.frontend.architecture.ports.out.BackendException;
import software.ulpgc.chess.frontend.architecture.ports.out.ChessBackend;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.HttpChessBackend;

import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static software.ulpgc.chess.frontend.architecture.ports.out.BackendException.Reason.*;

public final class FrontendHttpCheck {

    private static final Player WHITE = new Player(UUID.randomUUID().toString(), "Sofía ♟");
    private static final Player BLACK = new Player(UUID.randomUUID().toString(), "Segundo jugador");
    private static int checks;

    public static void main(String[] args) throws Exception {
        URI server = URI.create(args.length == 0 ? "http://127.0.0.1:8080" : args[0]);
        try (HttpChessBackend backend = new HttpChessBackend(server)) {
            humanGame(backend);
            promotions(backend);
            bots(backend);
        }
        System.out.println("Comprobaciones del frontend superadas: " + checks);
    }

    private static void humanGame(ChessBackend backend) throws Exception {
        String code = await(backend.createRoom(WHITE));
        RoomState room = await(backend.getRoom(code));
        check(room.code().equals(code) && room.whiteName().equals(WHITE.name()), "Código y nombre con acentos");
        check(!room.ready() && room.blackName() == null && room.turn() == Color.White, "Sala en espera");
        check(room.board().equals(Board.initial()) && room.moves().isEmpty(), "Tablero inicial");
        await(backend.joinRoom(code, BLACK));
        room = await(backend.getRoom(code));
        check(room.ready() && BLACK.name().equals(room.blackName()), "Segundo jugador incorporado");
        expect(backend.makeMove(code, WHITE, move("e2", "e5")), InvalidAction);
        check(await(backend.getRoom(code)).moves().isEmpty(), "La jugada rechazada conserva el historial");
        await(backend.makeMove(code, WHITE, move("e2", "e4")));
        room = await(backend.getRoom(code));
        check(room.turn() == Color.Black && room.moves().equals(java.util.List.of(move("e2", "e4"))), "Jugada y turno");
        check(room.board().pieceAt(Square.at("e4")) == Piece.WhitePawn
                && room.board().pieceAt(Square.at("e2")) == null, "Tablero actualizado");
        expect(backend.makeMove(code, WHITE, move("d2", "d4")), Conflict);
        await(backend.makeMove(code, BLACK, move("e7", "e5")));
        await(backend.offerDraw(code, WHITE));
        check(await(backend.getRoom(code)).drawOfferedBy() == Color.White, "Oferta de tablas");
        await(backend.rejectDraw(code, BLACK));
        check(await(backend.getRoom(code)).drawOfferedBy() == null, "Rechazo de tablas");
        await(backend.offerDraw(code, BLACK));
        await(backend.acceptDraw(code, WHITE));
        room = await(backend.getRoom(code));
        check(room.status() == GameStatus.Draw && room.endReason() == GameEndReason.Agreement
                && room.drawOfferedBy() == null, "Tablas acordadas");
        expect(backend.makeMove(code, WHITE, move("g1", "f3")), Conflict);

        code = await(backend.createRoom(WHITE));
        await(backend.joinRoom(code, BLACK));
        await(backend.playBotTurn(code));
        check(await(backend.getRoom(code)).moves().isEmpty(), "Sala humana sin turno de bot");
        await(backend.resign(code, WHITE));
        room = await(backend.getRoom(code));
        check(room.status() == GameStatus.BlackWon && room.endReason() == GameEndReason.Resignation, "Rendición");
        expect(backend.getRoom("missing-" + UUID.randomUUID()), RoomNotFound);
        expect(backend.playBotTurn("missing-" + UUID.randomUUID()), RoomNotFound);
        expect(backend.createRoom(new Player("invalid-player", "")), InvalidAction);
    }

    private static void promotions(ChessBackend backend) throws Exception {
        String code = await(backend.createRoom(WHITE));
        await(backend.joinRoom(code, BLACK));
        String[][] opening = {{"a2", "a4"}, {"h7", "h5"}, {"a4", "a5"}, {"h5", "h4"},
                {"a5", "a6"}, {"h4", "h3"}, {"a6", "b7"}, {"h3", "g2"}};
        for (int i = 0; i < opening.length; i++) {
            await(backend.makeMove(code, i % 2 == 0 ? WHITE : BLACK, move(opening[i][0], opening[i][1])));
        }
        Move whitePromotion = new Move(Square.at("b7"), Square.at("a8"), Piece.WhiteKnight);
        Move blackPromotion = new Move(Square.at("g2"), Square.at("h1"), Piece.BlackQueen);
        await(backend.makeMove(code, WHITE, whitePromotion));
        await(backend.makeMove(code, BLACK, blackPromotion));
        RoomState room = await(backend.getRoom(code));
        check(room.moves().get(8).equals(whitePromotion) && room.moves().get(9).equals(blackPromotion), "Coronaciones en el historial");
        check(room.board().pieceAt(Square.at("a8")) == Piece.WhiteKnight
                && room.board().pieceAt(Square.at("h1")) == Piece.BlackQueen, "Piezas coronadas de ambos colores");
    }

    private static void bots(ChessBackend backend) throws Exception {
        String code = await(backend.createBotRoom(WHITE, Color.White, BotDifficulty.Medium));
        RoomState room = await(backend.getRoom(code));
        check("Stockfish".equals(room.blackName()) && room.ready(), "Humano con blancas");
        await(backend.playBotTurn(code));
        check(await(backend.getRoom(code)).moves().isEmpty(), "El bot respeta el turno humano");
        await(backend.makeMove(code, WHITE, move("e2", "e4")));
        await(backend.playBotTurn(code));
        room = await(backend.getRoom(code));
        check(room.moves().size() == 2 && room.turn() == Color.White, "Respuesta de Stockfish");

        code = await(backend.createBotRoom(BLACK, Color.Black, BotDifficulty.Medium));
        await(backend.playBotTurn(code));
        room = await(backend.getRoom(code));
        check("Stockfish".equals(room.whiteName()) && BLACK.name().equals(room.blackName()), "Humano con negras");
        check(room.moves().size() == 1 && room.turn() == Color.Black, "Apertura automática del bot");
        await(backend.makeMove(code, BLACK, move("e7", "e5")));
        await(backend.playBotTurn(code));
        room = await(backend.getRoom(code));
        check(room.moves().size() == 3 && room.turn() == Color.Black, "Segundo turno del bot");
    }

    private static Move move(String from, String to) {
        return new Move(Square.at(from), Square.at(to), null);
    }

    private static <T> T await(CompletableFuture<T> task) throws Exception {
        return task.get(20, TimeUnit.SECONDS);
    }

    private static void expect(CompletableFuture<?> task, BackendException.Reason reason) throws Exception {
        try {
            await(task);
            throw new AssertionError("Se esperaba " + reason);
        } catch (ExecutionException exception) {
            check(exception.getCause() instanceof BackendException error && error.reason() == reason,
                    "Error esperado: " + reason + "; obtenido: " + exception.getCause());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
}