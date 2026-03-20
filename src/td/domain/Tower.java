package td.domain;

import java.util.List;

public interface Tower {
    List<Projectile> attack(List<Soldier> soldiers, double nowSeconds);

    TowerStats getStats(double nowSeconds);

    int takeDamage(int amount);

    boolean isDestroyed();

    String getDisplayName();
}
