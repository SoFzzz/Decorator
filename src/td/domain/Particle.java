package td.domain;

public final class Particle {
    private final double startX;
    private final double startY;
    private final double velocityX;
    private final double velocityY;
    private final double baseRadius;
    private final String color;

    public Particle(double startX, double startY, double velocityX, double velocityY, double baseRadius, String color) {
        this.startX = startX;
        this.startY = startY;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.baseRadius = baseRadius;
        this.color = color;
    }

    public double xAt(double seconds) {
        return startX + velocityX * seconds;
    }

    public double yAt(double seconds) {
        return startY + velocityY * seconds;
    }

    public double radiusAt(double progress) {
        return baseRadius * (1.0 + progress * 1.8);
    }

    public String color() {
        return color;
    }
}
