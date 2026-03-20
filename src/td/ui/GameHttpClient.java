package td.ui;

import td.dto.GameStateResponse;
import td.util.Jsons;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class GameHttpClient {
    private final HttpClient httpClient;
    private final String baseUrl;

    public GameHttpClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        this.baseUrl = "http://localhost:4567";
    }

    public CompletableFuture<GameStateResponse> fetchState() {
        return send("/api/game/state", "GET");
    }

    public CompletableFuture<GameStateResponse> startGame() {
        return send("/api/game/start", "POST");
    }

    public CompletableFuture<GameStateResponse> pauseGame() {
        return send("/api/game/pause", "POST");
    }

    public CompletableFuture<GameStateResponse> restartGame() {
        return send("/api/game/restart", "POST");
    }

    public CompletableFuture<GameStateResponse> spawnWave() {
        return send("/api/game/waves", "POST");
    }

    public CompletableFuture<GameStateResponse> applyUpgrade(String type) {
        return send("/api/game/upgrades/" + type, "POST");
    }

    private CompletableFuture<GameStateResponse> send(String path, String method) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(2));
        if ("POST".equals(method)) {
            builder.POST(HttpRequest.BodyPublishers.noBody());
        } else {
            builder.GET();
        }
        return httpClient.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenApply(body -> Jsons.fromJson(body, GameStateResponse.class));
    }
}
