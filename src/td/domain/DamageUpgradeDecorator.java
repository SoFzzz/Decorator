package td.domain;

import java.util.stream.Stream;

public final class DamageUpgradeDecorator extends AbstractTowerDecorator {
    private final double multiplier;

    public DamageUpgradeDecorator(Tower wrappedTower) {
        this(wrappedTower, 1.5);
    }

    public DamageUpgradeDecorator(Tower wrappedTower, double multiplier) {
        super(wrappedTower);
        this.multiplier = multiplier;
    }

    @Override
    public TowerStats getStats(double nowSeconds) {
        TowerStats base = wrappedTower.getStats(nowSeconds);
        return new TowerStats(
                base.name() + " + Steel Shell",
                base.health(),
                base.shield(),
                base.fireRate(),
                Math.max(1, (int) Math.round(base.damage() * multiplier)),
                Stream.concat(base.decorators().stream(), Stream.of("Steel Shell")).toList(),
                base.recoilOffset()
        );
    }

    @Override
    public String getDisplayName() {
        return wrappedTower.getDisplayName() + " + Steel Shell";
    }
}
