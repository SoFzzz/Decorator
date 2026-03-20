package td.domain;

public final class Soldier {
    private final String id;
    private final int lane;
    private final double baseSpeed;
    private final int attackDamage;
    private final double attackIntervalSeconds;
    private double position;
    private int health;
    private double lastAttackTime;

    public Soldier(String id, int lane, double position, double baseSpeed, int health, int attackDamage, double attackIntervalSeconds) {
        this.id = id;
        this.lane = lane;
        this.position = position;
        this.baseSpeed = baseSpeed;
        this.health = health;
        this.attackDamage = attackDamage;
        this.attackIntervalSeconds = attackIntervalSeconds;
        this.lastAttackTime = -attackIntervalSeconds;
    }

    public String getId() {
        return id;
    }

    public int getLane() {
        return lane;
    }

    public double getPosition() {
        return position;
    }

    public int getHealth() {
        return health;
    }

    public int getAttackDamage() {
        return attackDamage;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void update(double deltaSeconds, double nowSeconds) {
        if (!isAtBase()) {
            position -= baseSpeed * deltaSeconds;
        }
    }

    public boolean isAtBase() {
        return position <= 130.0;
    }

    public boolean canAttack(double nowSeconds) {
        return isAtBase() && nowSeconds - lastAttackTime >= attackIntervalSeconds;
    }

    public void markAttack(double nowSeconds) {
        lastAttackTime = nowSeconds;
    }

    public boolean takeDamage(int amount) {
        health = Math.max(0, health - amount);
        return health == 0;
    }

    public double getSpeedMultiplier() {
        return 1.0;
    }
}
