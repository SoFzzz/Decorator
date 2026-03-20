package td.domain;

public final class Projectile {
    private final String id;
    private final int damage;
    private final double speed;
    private final String targetId;
    private double position;

    public Projectile(
            String id,
            double position,
            int damage,
            double speed,
            String targetId
    ) {
        this.id = id;
        this.position = position;
        this.damage = damage;
        this.speed = speed;
        this.targetId = targetId;
    }

    public String getId() {
        return id;
    }

    public int getDamage() {
        return damage;
    }

    public double getSpeed() {
        return speed;
    }

    public String getTargetId() {
        return targetId;
    }

    public double getPosition() {
        return position;
    }

    public void advance(double deltaSeconds) {
        position += speed * deltaSeconds;
    }
}
