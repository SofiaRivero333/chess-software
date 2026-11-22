package software.ulpgc.chess.domain.model;

public record Square(File file, Rank rank) {
    public static Square at(String square) {
        File file = File.values()[square.charAt(0) - 'a'];
        Rank rank = Rank.values()[square.charAt(1) - '1'];
        return new Square(file, rank);
    }
}