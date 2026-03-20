package td.dto;

import java.util.List;

public record GameStateResponse(
        String status,
        int waveNumber,
        int totalWaves,
        boolean hasMoreWaves,
        int score,
        long tick,
        TowerView tower,
        List<SoldierView> soldiers,
        List<ProjectileView> projectiles,
        List<ParticleView> particles
) {
}
