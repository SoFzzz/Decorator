package td.server;

import spark.Spark;
import td.domain.GameEngine;
import td.domain.UpgradeType;
import td.util.Jsons;

public final class GameServer {
    public static final int PORT = 4567;

    private static final GameEngine ENGINE = new GameEngine();
    private static boolean started;

    private GameServer() {
    }

    public static synchronized void start() {
        if (started) {
            return;
        }
        Spark.port(PORT);
        Spark.after((request, response) -> response.type("application/json"));

        Spark.post("/api/game/start", (request, response) -> Jsons.toJson(ENGINE.startGame()));
        Spark.post("/api/game/pause", (request, response) -> Jsons.toJson(ENGINE.pauseGame()));
        Spark.post("/api/game/restart", (request, response) -> Jsons.toJson(ENGINE.restartGame()));
        Spark.post("/api/game/waves", (request, response) -> Jsons.toJson(ENGINE.spawnWave()));
        Spark.post("/api/game/upgrades/:type", (request, response) -> {
            String value = request.params(":type").toUpperCase();
            try {
                UpgradeType type = UpgradeType.valueOf(value);
                return Jsons.toJson(ENGINE.applyUpgrade(type));
            } catch (IllegalArgumentException ex) {
                response.status(400);
                return Jsons.toJson(ENGINE.getSnapshot());
            }
        });
        Spark.get("/api/game/state", (request, response) -> Jsons.toJson(ENGINE.getSnapshot()));
        Spark.awaitInitialization();
        started = true;
    }

    public static synchronized void stop() {
        if (!started) {
            return;
        }
        ENGINE.shutdown();
        Spark.stop();
        started = false;
    }
}
