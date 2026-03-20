package td.domain;

import java.util.stream.Stream;

public final class SpeedUpgradeDecorator extends AbstractTowerDecorator {
    private final double multiplier;

    public SpeedUpgradeDecorator(Tower wrappedTower) {
        this(wrappedTower, 1.6);
    }

    public SpeedUpgradeDecorator(Tower wrappedTower, double multiplier) {
        super(wrappedTower);
        this.multiplier = multiplier;
    }

    @Override
    public TowerStats getStats(double nowSeconds) {
        TowerStats base = wrappedTower.getStats(nowSeconds);
        return new TowerStats(
                base.name() + " + Oil Container",
                base.health(),
                base.shield(),
                base.fireRate() * multiplier,
                base.damage(),
                Stream.concat(base.decorators().stream(), Stream.of("Oil Container")).toList(),
                base.recoilOffset()
        );
    }

    @Override
    public String getDisplayName() {
        return wrappedTower.getDisplayName() + " + Oil Container";
    }
}
