package software.ulpgc.chess.backend.infrastructure.adapters.engine;

import software.ulpgc.chess.backend.architecture.ports.out.ChessEngine;
import software.ulpgc.chess.core.model.Color;
import software.ulpgc.chess.core.model.BotDifficulty;
import software.ulpgc.chess.core.model.Move;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

public final class StockfishEngine implements ChessEngine {

    private static final Executor TASKS = task -> Thread.ofVirtual().start(task);
    private final Path executable;
    private final UciMoveCodec codec = new UciMoveCodec();

    public StockfishEngine(Path executable) {
        this.executable = executable.toAbsolutePath().normalize();
    }

    @Override
    public CompletableFuture<Move> chooseMove(List<Move> moves, BotDifficulty difficulty) {
        List<Move> history = List.copyOf(moves);
        int skillLevel = switch (difficulty) {
            case Easy -> 0;
            case Medium -> 5;
            case Hard -> 20;
        };
        return CompletableFuture.supplyAsync(() -> search(history, skillLevel), TASKS);
    }

    private Move search(List<Move> history, int skillLevel) {
        try {
            Process process = new ProcessBuilder(executable.toString())
                    .directory(executable.getParent().toFile())
                    .redirectErrorStream(true)
                    .start();
            try {
                return CompletableFuture.supplyAsync(
                        () -> communicate(process, history, skillLevel), TASKS
                ).get(10, TimeUnit.SECONDS);
            } finally {
                process.destroyForcibly();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new CompletionException(exception);
        } catch (ExecutionException exception) {
            throw new CompletionException(exception.getCause());
        } catch (IOException | TimeoutException exception) {
            throw new CompletionException("No se pudo obtener la jugada de Stockfish", exception);
        }
    }

    private Move communicate(Process process, List<Move> history, int skillLevel) {
        try (BufferedReader output = process.inputReader(StandardCharsets.UTF_8);
             BufferedWriter input = process.outputWriter(StandardCharsets.UTF_8)) {
            send(input, "uci");
            await(output, "uciok");
            send(input, "setoption name Threads value 1");
            send(input, "setoption name Hash value 16");
            send(input, "setoption name Skill Level value " + skillLevel);
            send(input, "ucinewgame");
            send(input, "isready");
            await(output, "readyok");

            String moves = history.stream().map(codec::encode)
                    .collect(Collectors.joining(" "));
            send(input, "position startpos" + (moves.isEmpty() ? "" : " moves " + moves));
            send(input, "go movetime 1000");

            String result = await(output, "bestmove ")
                    .substring("bestmove ".length()).strip().split("\\s+")[0];
            Color turn = history.size() % 2 == 0 ? Color.White : Color.Black;
            Move move = codec.decode(result, turn);
            send(input, "quit");
            return move;
        } catch (IOException exception) {
            throw new UncheckedIOException("Error de comunicación con Stockfish", exception);
        }
    }

    private void send(BufferedWriter input, String command) throws IOException {
        input.write(command);
        input.newLine();
        input.flush();
    }

    private String await(BufferedReader output, String prefix) throws IOException {
        String line;
        while ((line = output.readLine()) != null) {
            if (line.startsWith(prefix)) return line;
        }
        throw new IOException("Stockfish terminó antes de responder: " + prefix);
    }
}