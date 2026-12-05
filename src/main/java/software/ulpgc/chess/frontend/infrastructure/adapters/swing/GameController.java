package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.core.domain.ChessRules;
import software.ulpgc.chess.core.model.*;
import software.ulpgc.chess.frontend.architecture.model.RoomSession;
import software.ulpgc.chess.frontend.architecture.model.RoomState;
import software.ulpgc.chess.frontend.architecture.ports.in.GameUseCase;
import software.ulpgc.chess.frontend.architecture.ports.out.BackendException;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class GameController implements AutoCloseable {

    private final GameUseCase useCase;
    private final SwingWorkspace view;
    private final ChessRules rules = new ChessRules();
    private final BiConsumer<SwingPromotionMenu, Square> showPromotion;
    private final Timer polling = new Timer(1000, event -> refresh());

    private SwingPromotionMenu promotionMenu;
    private RoomSession session;
    private RoomState room;

    private boolean started;
    private boolean fetching;
    private boolean pending;
    private boolean awaitingState;
    private boolean changingRoom;
    private boolean closed;

    private long request;
    private long sessionVersion;
    private String actionNotice;

    public GameController(GameUseCase useCase, SwingWorkspace view) {
        this(useCase, view, (menu, target) -> menu.open(view.board(), target));
    }

    public GameController(
            GameUseCase useCase,
            SwingWorkspace view,
            BiConsumer<SwingPromotionMenu, Square> showPromotion
    ) {
        this.useCase = useCase;
        this.view = view;
        this.showPromotion = showPromotion;
    }

    public void start() {
        if (started || closed) return;
        started = true;

        view.board().onSquare(this::select);
        view.match().bind(
                () -> command(useCase::resign, null),
                () -> command(useCase::offerDraw, null),
                () -> command(useCase::playBotTurn, null)
        );

        polling.start();
    }

    public void open(RoomSession session) {
        if (closed) return;

        cancelPromotion();
        this.session = session;
        sessionVersion++;

        room = null;
        request++;
        fetching = false;
        pending = false;
        awaitingState = true;
        actionNotice = null;

        view.controls().showRoomCode(session.code());
        view.board().orientation(session.color());
        view.board().selection(null);
        view.board().position(Board.initial(), null);
        view.match().reset();
        view.message("Consultando la sala…");

        controls();
        refresh();
    }

    public void changingRoom(boolean value) {
        if (closed) return;

        changingRoom = value;

        if (value) {
            cancelPromotion();
            request++;
            fetching = false;
            awaitingState = session != null;
        }

        controls();

        if (!value && awaitingState) refresh();
    }

    private void refresh() {
        if (closed || session == null || fetching || pending || changingRoom) return;

        RoomSession requested = session;
        long ticket = ++request;
        fetching = true;

        try {
            useCase.getRoom(requested).whenComplete((state, error) ->
                    SwingUtilities.invokeLater(() -> {
                        if (closed || session != requested || ticket != request) return;

                        fetching = false;

                        if (error != null) {
                            awaitingState = true;
                            view.message(message(error));
                            controls();
                            return;
                        }

                        if (!state.equals(room)) {
                            actionNotice = null;
                            cancelPromotion();
                        }

                        room = state;
                        awaitingState = false;

                        Move last = room.moves().isEmpty()
                                ? null
                                : room.moves().getLast();

                        view.board().position(room.board(), last);
                        view.match().room(room, session);
                        controls();
                        view.message(actionNotice == null ? stateMessage() : actionNotice);
                    })
            );
        } catch (RuntimeException error) {
            fetching = false;
            awaitingState = true;
            view.message(message(error));
            controls();
        }
    }

    private void select(Square target) {
        if (!canMove()) return;

        actionNotice = null;
        view.message(stateMessage());

        Piece clicked = room.board().pieceAt(target);
        Square from = view.board().selection();

        if (target.equals(from)) {
            view.board().selection(null);
            return;
        }

        if (clicked != null && clicked.color() == session.color()) {
            view.board().selection(target);
            return;
        }

        if (from == null) return;

        Piece piece = room.board().pieceAt(from);
        Piece promotion = null;

        if (piece.isPawn() && (target.row() == Row.R1 || target.row() == Row.R8)) {
            promotion = session.color() == Color.White
                    ? Piece.WhiteQueen
                    : Piece.BlackQueen;
        }

        Move move = new Move(from, target, promotion);

        if (!rules.isLegal(room.board(), session.color(), room.moves(), move)) {
            actionNotice = "Movimiento no permitido. Elige otra casilla.";
            view.board().reject(target);
            view.message(actionNotice);
        } else if (promotion != null) {
            choosePromotion(from, target);
        } else {
            command(current -> useCase.makeMove(current, move), target);
        }
    }

    private void choosePromotion(Square from, Square target) {
        RoomSession requested = session;
        RoomState position = room;

        promotionMenu = new SwingPromotionMenu(
                session.color(),
                view.board().squareBounds(target).width,
                piece -> promoted(requested, position, from, target, piece),
                () -> promoted(requested, position, from, target, null)
        );

        controls();
        showPromotion.accept(promotionMenu, target);
    }

    private void promoted(
            RoomSession requested,
            RoomState position,
            Square from,
            Square target,
            Piece piece
    ) {
        if (promotionMenu == null) return;

        promotionMenu = null;
        controls();

        if (piece == null
                || session != requested
                || !position.equals(room)
                || !canMove()) return;

        Move move = new Move(from, target, piece);
        command(current -> useCase.makeMove(current, move), target);
    }

    private void cancelPromotion() {
        SwingPromotionMenu menu = promotionMenu;
        promotionMenu = null;

        if (menu != null) menu.cancel();
    }

    private void command(
            Function<RoomSession, CompletableFuture<Void>> action,
            Square target
    ) {
        if (!active() || blocked()) return;

        RoomSession requested = session;
        long version = sessionVersion;

        request++;
        fetching = false;
        pending = true;
        awaitingState = true;
        actionNotice = null;

        controls();
        view.message("Enviando la acción…");

        try {
            action.apply(requested).whenComplete((unused, error) ->
                    SwingUtilities.invokeLater(
                            () -> completed(version, target, error)
                    )
            );
        } catch (RuntimeException error) {
            completed(version, target, error);
        }
    }

    private void completed(long version, Square target, Throwable error) {
        if (closed || version != sessionVersion) return;

        pending = false;

        if (error == null) {
            view.board().selection(null);
        } else {
            actionNotice = message(error);

            if (cause(error) instanceof BackendException backend
                    && backend.reason() == BackendException.Reason.InvalidAction) {
                awaitingState = false;

                if (target != null) {
                    actionNotice = "Movimiento no permitido. Elige otra casilla.";
                    view.board().reject(target);
                }
            }

            view.message(actionNotice);
        }

        controls();
        refresh();
    }

    private boolean active() {
        return room != null
                && session != null
                && room.ready()
                && room.status() == GameStatus.InProgress;
    }

    private boolean blocked() {
        return pending
                || awaitingState
                || changingRoom
                || closed
                || promotionMenu != null;
    }

    private boolean incomingDraw() {
        return active()
                && room.drawOfferedBy() != null
                && room.drawOfferedBy() != session.color();
    }

    private boolean canMove() {
        return active()
                && !blocked()
                && !incomingDraw()
                && room.turn() == session.color();
    }

    private void controls() {
        view.board().setEnabled(canMove());

        boolean busy = blocked();
        view.match().actions(room, session, busy);

        RoomSession offeredTo = session;
        view.drawOffer(
                !closed && !changingRoom && incomingDraw(),
                busy,
                () -> answerDraw(offeredTo, true),
                () -> answerDraw(offeredTo, false)
        );
    }

    private void answerDraw(RoomSession offeredTo, boolean accept) {
        if (session != offeredTo || !incomingDraw()) return;

        command(accept ? useCase::acceptDraw : useCase::rejectDraw, null);
    }

    private String stateMessage() {
        if (!room.ready()) {
            return "Comparte tu código de sala. El tablero se activará cuando entre el rival.";
        }

        if (room.status() != GameStatus.InProgress) {
            String result = switch (room.status()) {
                case WhiteWon -> "Ganan las blancas";
                case BlackWon -> "Ganan las negras";
                default -> "Tablas";
            };

            String reason = switch (room.endReason()) {
                case Checkmate -> "jaque mate";
                case Stalemate -> "rey ahogado";
                case InsufficientMaterial -> "material insuficiente";
                case Agreement -> "acuerdo";
                case Resignation -> "rendición";
                default -> "fin de partida";
            };

            return result + " por " + reason + ".";
        }

        if (room.drawOfferedBy() != null) {
            return room.drawOfferedBy() == session.color()
                    ? "Has ofrecido tablas. Esperando la respuesta del rival."
                    : "¡El otro jugador te ha ofrecido tablas! Puedes aceptar o rechazar.";
        }

        return room.turn() == session.color()
                ? "Tu turno: selecciona una pieza y después su destino."
                : room.botDifficulty() == null
                ? "Esperando la jugada del rival…"
                : "El bot está pensando…";
    }

    private Throwable cause(Throwable error) {
        while (error instanceof CompletionException && error.getCause() != null) {
            error = error.getCause();
        }

        return error;
    }

    private String message(Throwable error) {
        Throwable cause = cause(error);

        return cause instanceof BackendException || cause instanceof IllegalArgumentException
                ? cause.getMessage()
                : "No se pudo completar la acción. La sala se comprobará automáticamente antes de repetirla.";
    }

    @Override
    public void close() {
        closed = true;
        polling.stop();
        request++;
        sessionVersion++;
        cancelPromotion();
        controls();
    }
}