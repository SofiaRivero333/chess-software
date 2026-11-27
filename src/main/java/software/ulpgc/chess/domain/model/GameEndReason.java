package software.ulpgc.chess.domain.model;

public enum GameEndReason {
    None,
    Checkmate,
    Stalemate,
    InsufficientMaterial,
    Agreement,
    Resignation
}