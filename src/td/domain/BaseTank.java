package td.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BaseTank implements Tower {
    private static final double PROJECTILE_START = 140.0;
    private static final double PROJECTILE_SPEED = 260.0;

    private final int maxHealth;
    private int health;
    private final int damage;
    private final double fireRate;
    private double recoilStartAt;

    public BaseTank() {
        this.maxHealth = 200;
        this.health = maxHealth;
        this.damage = 20;
        this.fireRate = 1.0;
        this.recoilStartAt = -1.0;
    }

    @Override
    public List<Projectile> attack(List<Soldier> soldiers, double nowSeconds) {
        List<Projectile> projectiles = new ArrayList<>();
        Soldier target = soldiers.stream()
                .filter(Soldier::isAlive)
                .min((left, right) -> Double.compare(left.getPosition(), right.getPosition()))
                .orElse(null);
        if (target == null) {
            return projectiles;
        }
        projectiles.add(new Projectile(
                UUID.randomUUID().toString(),
                PROJECTILE_START,
                damage,
                PROJECTILE_SPEED,
                target.getId()
        ));
        recoilStartAt = nowSeconds;
        return projectiles;
    }

    @Override
    public TowerStats getStats(double nowSeconds) {
        return new TowerStats(
                getDisplayName(),
                health,
                0,
                fireRate,
                damage,
                List.of("Base Tank"),
                recoilOffset(nowSeconds)
        );
    }

    @Override
    public int takeDamage(int amount) {
        health = Math.max(0, health - amount);
        return amount;
    }

    @Override
    public boolean isDestroyed() {
        return health <= 0;
    }

    @Override
    public String getDisplayName() {
        return "Tank";
    }

    private double recoilOffset(double nowSeconds) {
        if (recoilStartAt < 0) {
            return 0.0;
        }
        double elapsed = nowSeconds - recoilStartAt;
        if (elapsed <= 0 || elapsed >= 0.08) {
            return 0.0;
        }
        double progress = elapsed / 0.08;
        double easeOut = 1.0 - Math.pow(1.0 - progress, 3);
        return -15.0 * (1.0 - easeOut);
    }
}
