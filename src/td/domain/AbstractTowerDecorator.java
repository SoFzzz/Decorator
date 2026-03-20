package td.domain;

import java.util.List;

public abstract class AbstractTowerDecorator implements Tower {
    protected final Tower wrappedTower;

    protected AbstractTowerDecorator(Tower wrappedTower) {
        this.wrappedTower = wrappedTower;
    }

    @Override
    public List<Projectile> attack(List<Soldier> soldiers, double nowSeconds) {
        return wrappedTower.attack(soldiers, nowSeconds);
    }

    @Override
    public TowerStats getStats(double nowSeconds) {
        return wrappedTower.getStats(nowSeconds);
    }

    @Override
    public int takeDamage(int amount) {
        return wrappedTower.takeDamage(amount);
    }

    @Override
    public boolean isDestroyed() {
        return wrappedTower.isDestroyed();
    }

    @Override
    public String getDisplayName() {
        return wrappedTower.getDisplayName();
    }
}
