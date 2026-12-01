package software.ulpgc.chess.core.model;

public enum GameEndReason {
    None,
    Checkmate,
    Stalemate,
    InsufficientMaterial,
    Agreement,
    Resignation
}