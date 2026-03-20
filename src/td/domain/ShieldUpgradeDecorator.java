package td.domain;

import java.util.stream.Stream;

public final class ShieldUpgradeDecorator extends AbstractTowerDecorator {
    private int shield;

    public ShieldUpgradeDecorator(Tower wrappedTower) {
        this(wrappedTower, 50);
    }

    public ShieldUpgradeDecorator(Tower wrappedTower, int shield) {
        super(wrappedTower);
        this.shield = shield;
    }

    @Override
    public int takeDamage(int amount) {
        int absorbed = Math.min(shield, amount);
        shield -= absorbed;
        int remaining = amount - absorbed;
        if (remaining > 0) {
            wrappedTower.takeDamage(remaining);
        }
        return amount;
    }

    @Override
    public TowerStats getStats(double nowSeconds) {
        TowerStats base = wrappedTower.getStats(nowSeconds);
        return new TowerStats(
                base.name() + " + Armor Plating",
                base.health(),
                base.shield() + shield,
                base.fireRate(),
                base.damage(),
                Stream.concat(base.decorators().stream(), Stream.of("Armor Plating")).toList(),
                base.recoilOffset()
        );
    }

    @Override
    public String getDisplayName() {
        return wrappedTower.getDisplayName() + " + Armor Plating";
    }
}
