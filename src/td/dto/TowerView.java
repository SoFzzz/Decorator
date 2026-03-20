package td.dto;

import java.util.List;

public record TowerView(
        String name,
        int health,
        int shield,
        double fireRate,
        int damage,
        List<String> decorators,
        double recoilOffset
) {
}
