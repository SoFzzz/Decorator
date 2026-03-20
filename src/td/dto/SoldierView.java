package td.dto;

public record SoldierView(
        String id,
        int lane,
        double position,
        int health,
        double speedMultiplier
) {
}
