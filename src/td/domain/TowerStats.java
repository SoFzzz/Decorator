package td.domain;

import java.util.List;

public record TowerStats(
        String name,
        int health,
        int shield,
        double fireRate,
        int damage,
        List<String> decorators,
        double recoilOffset
) {
}
