package td.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import td.dto.GameStateResponse;
import td.dto.ParticleView;
import td.dto.ProjectileView;
import td.dto.SoldierView;
import td.server.GameServer;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class TowerDefenseApp extends Application {
    private final GameHttpClient client = new GameHttpClient();

    private Label statusValue;
    private Label waveValue;
    private Label scoreValue;
    private Label healthValue;
    private Label shieldValue;
    private Label damageValue;
    private Label fireRateValue;
    private Label towerNameValue;
    private Label effectsValue;
    private Canvas battlefield;
    private Timeline poller;
    private volatile boolean requestInFlight;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #dbe9f4, #f7f4db);");
        root.setPadding(new Insets(16));

        battlefield = new Canvas(860, 420);
        root.setTop(buildControls());
        root.setCenter(battlefield);
        root.setRight(buildSidebar());

        Scene scene = new Scene(root, 1180, 520);
        stage.setTitle("Tower Defense Decorator");
        stage.setScene(scene);
        stage.show();

        poller = new Timeline(new KeyFrame(Duration.millis(200), event -> refreshState()));
        poller.setCycleCount(Timeline.INDEFINITE);
        poller.play();
        refreshState();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(0, 0, 0, 16));
        sidebar.setPrefWidth(260);
        sidebar.setAlignment(Pos.TOP_LEFT);
        sidebar.setStyle("-fx-background-color: rgba(255,255,255,0.68); -fx-background-radius: 14; -fx-padding: 16;");

        Label title = new Label("Battle State");
        title.setFont(Font.font("Georgia", 24));

        statusValue = infoLabel();
        waveValue = infoLabel();
        scoreValue = infoLabel();
        healthValue = infoLabel();
        shieldValue = infoLabel();
        damageValue = infoLabel();
        fireRateValue = infoLabel();
        towerNameValue = infoLabel();
        effectsValue = infoLabel();

        sidebar.getChildren().addAll(
                title,
                new Label("Status"), statusValue,
                new Label("Wave"), waveValue,
                new Label("Score"), scoreValue,
                new Label("Health"), healthValue,
                new Label("Shield"), shieldValue,
                new Label("Damage"), damageValue,
                new Label("Fire Rate"), fireRateValue,
                new Label("Tower"), towerNameValue,
                new Label("Decorators"), effectsValue
        );
        return sidebar;
    }

    private Label infoLabel() {
        Label label = new Label("-");
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 14;");
        return label;
    }

    private VBox buildControls() {
        VBox top = new VBox(12);
        HBox commandBar = new HBox(10);
        commandBar.getChildren().addAll(
                actionButton("Start", client::startGame),
                actionButton("Pause", client::pauseGame),
                actionButton("Restart", client::restartGame),
                actionButton("Spawn Next Wave", client::spawnWave)
        );

        HBox upgradeBar = new HBox(10);
        upgradeBar.getChildren().addAll(
                actionButton("Oil Container", () -> client.applyUpgrade("speed")),
                actionButton("Steel Shell", () -> client.applyUpgrade("damage")),
                actionButton("Armor Plating", () -> client.applyUpgrade("shield"))
        );
        top.getChildren().addAll(commandBar, upgradeBar);
        return top;
    }

    private Button actionButton(String text, Supplier<CompletableFuture<GameStateResponse>> action) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #264653; -fx-text-fill: white; -fx-font-size: 14; -fx-background-radius: 10;");
        button.setOnAction(event -> action.get().whenComplete((state, error) -> {
            if (error == null && state != null) {
                Platform.runLater(() -> render(state));
            }
        }));
        return button;
    }

    private void refreshState() {
        if (requestInFlight) {
            return;
        }
        requestInFlight = true;
        client.fetchState().whenComplete((state, error) -> {
            requestInFlight = false;
            if (error == null && state != null) {
                Platform.runLater(() -> render(state));
            }
        });
    }

    private void render(GameStateResponse state) {
        statusValue.setText(state.status());
        waveValue.setText(state.waveNumber() + " / " + state.totalWaves());
        scoreValue.setText(String.valueOf(state.score()));
        healthValue.setText(String.valueOf(state.tower().health()));
        shieldValue.setText(String.valueOf(state.tower().shield()));
        damageValue.setText(String.valueOf(state.tower().damage()));
        fireRateValue.setText(String.format("%.2f shots/s", state.tower().fireRate()));
        towerNameValue.setText(state.tower().name());
        effectsValue.setText(String.join(", ", state.tower().decorators()));

        GraphicsContext graphics = battlefield.getGraphicsContext2D();
        graphics.setFill(Color.web("#edf6f9"));
        graphics.fillRect(0, 0, battlefield.getWidth(), battlefield.getHeight());
        graphics.setFill(Color.web("#84a98c"));
        graphics.fillRect(0, 300, battlefield.getWidth(), 120);
        graphics.setStroke(Color.web("#52796f"));
        graphics.setLineWidth(3);
        graphics.strokeLine(0, 300, battlefield.getWidth(), 300);

        drawTank(graphics, state);
        for (SoldierView soldier : state.soldiers()) {
            drawSoldier(graphics, soldier);
        }
        for (ProjectileView projectile : state.projectiles()) {
            drawProjectile(graphics, projectile);
        }
        if (!state.particles().isEmpty()) {
            drawParticles(graphics, state.particles());
        }

        if ("VICTORY".equals(state.status())) {
            drawOverlay(graphics, "Victory!", "All 5 waves cleared. Click Restart to play again.");
        } else if ("GAME_OVER".equals(state.status())) {
            drawOverlay(graphics, "Game Over", "Tank destroyed. Click Restart to try again.");
        }
    }

    private void drawTank(GraphicsContext graphics, GameStateResponse state) {
        double x = 50 + state.tower().recoilOffset();
        double y = 230;
        graphics.setFill(Color.web("#2a9d8f"));
        graphics.fillRoundRect(x, y, 90, 55, 12, 12);
        graphics.setFill(Color.web("#1d3557"));
        graphics.fillRect(x + 62, y + 8, 45, 10);
        graphics.setFill(Color.web("#6d597a"));
        graphics.fillOval(x + 10, y + 45, 22, 22);
        graphics.fillOval(x + 55, y + 45, 22, 22);
        if (state.tower().shield() > 0) {
            graphics.setStroke(Color.web("#00c2ff"));
            graphics.setLineWidth(4);
            graphics.strokeOval(x - 8, y - 10, 110, 80);
        }
    }

    private void drawSoldier(GraphicsContext graphics, SoldierView soldier) {
        double x = soldier.position();
        double y = 250;
        Color body = Color.web("#e76f51");
        graphics.setFill(body);
        graphics.fillRect(x, y, 22, 50);
        graphics.setFill(Color.web("#f4a261"));
        graphics.fillOval(x + 2, y - 18, 18, 18);
        graphics.setFill(Color.BLACK);
        graphics.fillText(String.valueOf(soldier.health()), x - 2, y - 24);
    }

    private void drawProjectile(GraphicsContext graphics, ProjectileView projectile) {
        graphics.setFill(Color.web("#e9c46a"));
        graphics.fillOval(projectile.position(), 265, 12, 12);
    }

    private void drawParticles(GraphicsContext graphics, java.util.List<ParticleView> particles) {
        for (ParticleView particle : particles) {
            graphics.setGlobalAlpha(Math.max(0.0, Math.min(1.0, particle.opacity())));
            Color color = "RED".equals(particle.color()) ? Color.web("#ff3b30") : Color.web("#ff8c00");
            graphics.setFill(color);
            double r = particle.radius();
            graphics.fillOval(particle.x() - r, particle.y() - r, r * 2, r * 2);
        }
        graphics.setGlobalAlpha(1.0);
    }

    private void drawOverlay(GraphicsContext graphics, String title, String subtitle) {
        graphics.setGlobalAlpha(0.75);
        graphics.setFill(Color.web("#1f2937"));
        graphics.fillRect(180, 120, 500, 170);
        graphics.setGlobalAlpha(1.0);
        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Georgia", 34));
        graphics.fillText(title, 345, 180);
        graphics.setFont(Font.font("Georgia", 18));
        graphics.fillText(subtitle, 215, 220);
    }

    @Override
    public void stop() {
        if (poller != null) {
            poller.stop();
        }
        GameServer.stop();
    }
}
