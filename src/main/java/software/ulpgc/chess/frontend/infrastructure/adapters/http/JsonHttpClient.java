package software.ulpgc.chess.frontend.infrastructure.adapters.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.ulpgc.chess.frontend.architecture.ports.out.BackendException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import static software.ulpgc.chess.frontend.architecture.ports.out.BackendException.Reason.*;

final class JsonHttpClient implements AutoCloseable {

    private final URI server;
    private final HttpClient http;
    private final ObjectMapper json = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    JsonHttpClient(URI server) {
        if (server == null || server.getHost() == null
                || !("http".equalsIgnoreCase(server.getScheme())
                || "https".equalsIgnoreCase(server.getScheme()))
                || server.getQuery() != null || server.getFragment() != null
                || server.getUserInfo() != null) {
            throw new IllegalArgumentException("Indica la dirección HTTP del servidor");
        }
        this.server = URI.create(server.toString().endsWith("/") ? server.toString() : server + "/");
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    <T> CompletableFuture<T> get(String path, Function<JsonNode, T> decode) {
        return request("GET", path, null, 200, decode);
    }

    <T> CompletableFuture<T> post(String path, Object body, Function<JsonNode, T> decode) {
        return request("POST", path, body, 201, decode);
    }

    CompletableFuture<Void> post(String path, Object body) {
        return request("POST", path, body, 204, node -> null);
    }

    private <T> CompletableFuture<T> request(String method, String path, Object body,
                                             int expectedStatus, Function<JsonNode, T> decode) {
        HttpRequest.Builder request = HttpRequest.newBuilder(server.resolve(path))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        try {
            HttpRequest.BodyPublisher content = HttpRequest.BodyPublishers.noBody();
            if (body != null) {
                request.header("Content-Type", "application/json");
                content = HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body), StandardCharsets.UTF_8);
            }
            request.method(method, content);
        } catch (JsonProcessingException exception) {
            return CompletableFuture.failedFuture(new BackendException(
                    InvalidAction, "No se pudo preparar la solicitud", exception));
        }
        return http.sendAsync(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .handle((response, error) -> {
                    if (error != null) {
                        throw new BackendException(Unavailable,
                                "No se pudo contactar con el servidor. Consulta la sala antes de repetir la acción.", error);
                    }
                    return decode(response, expectedStatus, decode);
                });
    }

    private <T> T decode(HttpResponse<String> response, int expectedStatus, Function<JsonNode, T> decode) {
        if (response.statusCode() != expectedStatus) throw failure(response.statusCode());
        if (expectedStatus == 204) return null;
        try {
            JsonNode data = json.readTree(response.body());
            if (data == null || !data.isObject()) throw new IllegalArgumentException();
            return decode.apply(data);
        } catch (JsonProcessingException | IllegalArgumentException exception) {
            throw new BackendException(ServerError, "El servidor devolvió datos que no se pueden leer", exception);
        }
    }

    private BackendException failure(int status) {
        return switch (status) {
            case 400 -> new BackendException(InvalidAction, "La acción contiene datos no válidos");
            case 404 -> new BackendException(RoomNotFound, "La sala no existe");
            case 409 -> new BackendException(Conflict, "La acción no está disponible en el estado actual de la partida");
            case 503 -> new BackendException(Unavailable, "El servidor no pudo completar la acción. Vuelve a intentarlo.");
            default -> new BackendException(ServerError, "El servidor no devolvió la respuesta esperada");
        };
    }

    @Override
    public void close() {
        http.shutdownNow();
    }
}