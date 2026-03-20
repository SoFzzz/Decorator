package td;

import javafx.application.Application;
import td.server.GameServer;
import td.ui.TowerDefenseApp;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        GameServer.start();
        Application.launch(TowerDefenseApp.class, args);
    }
}
