package software.ulpgc.chess.frontend.architecture.ports.out;

public final class BackendException extends RuntimeException {

    public enum Reason {
        InvalidAction, RoomNotFound, Conflict, Unavailable, ServerError
    }

    private final Reason reason;

    public BackendException(Reason reason, String message) {
        this(reason, message, null);
    }

    public BackendException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
