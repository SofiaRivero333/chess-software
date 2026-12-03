package software.ulpgc.chess.backend.infrastructure.adapters.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import software.ulpgc.chess.backend.architecture.model.Room;
import software.ulpgc.chess.backend.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.Optional;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

public final class FileRoomRepository implements RoomRepository {

    private final Path directory;
    private final ObjectMapper mapper = new ObjectMapper();

    public FileRoomRepository(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.directory);
        } catch (IOException exception) {
            throw new UncheckedIOException("No se pudo crear el directorio de salas", exception);
        }
    }

    @Override
    public synchronized Optional<Room> findByCode(String code) {
        Path file = file(code);
        try (InputStream input = Files.newInputStream(file)) {
            RoomSnapshot snapshot = mapper.readValue(input, RoomSnapshot.class);
            if (snapshot == null || !code.equals(snapshot.code())) {
                throw new IOException("El archivo no corresponde a la sala");
            }
            return Optional.of(snapshot.toRoom());
        } catch (NoSuchFileException exception) {
            return Optional.empty();
        } catch (IOException exception) {
            throw new UncheckedIOException("No se pudo leer la sala", exception);
        } catch (RuntimeException exception) {
            throw new UncheckedIOException(new IOException("Datos de sala no válidos", exception));
        }
    }

    @Override
    public synchronized void save(Room room) {
        Path file = file(room.code());
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            mapper.writeValue(temporary.toFile(), RoomSnapshot.from(room));
            try {
                Files.move(temporary, file, ATOMIC_MOVE, REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("No se pudo guardar la sala", exception);
        }
    }

    private Path file(String code) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException();
        String name = HexFormat.of().formatHex(code.getBytes(StandardCharsets.UTF_8));
        return directory.resolve(name + ".json");
    }
}
