package td.domain;

import td.dto.GameStateResponse;
import td.dto.ParticleView;
import td.dto.ProjectileView;
import td.dto.SoldierView;
import td.dto.TowerView;
import td.util.Time;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class GameEngine {
    private static final double DELTA_SECONDS = 0.1;
    private static final double FIELD_END = 900.0;
    private static final int TOTAL_WAVES = 5;
    private static final double EXPLOSION_DURATION_SECONDS = 0.6;
    private static final int EXPLOSION_PARTICLES = 20;

    private final Object lock = new Object();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final Random random = new Random();

    private Tower tower;
    private List<Soldier> soldiers;
    private List<Projectile> projectiles;
    private List<Particle> particles;
    private GameStatus status;
    private int waveNumber;
    private int score;
    private long tick;
    private double lastTowerShotAt;
    private double explosionStartAt;

    public GameEngine() {
        resetState();
        scheduler.scheduleAtFixedRate(this::safeTick, 100, 100, TimeUnit.MILLISECONDS);
    }

    private void safeTick() {
        try {
            tick();
        } catch (RuntimeException ignored) {
        }
    }

    public GameStateResponse startGame() {
        synchronized (lock) {
            if (status == GameStatus.READY || status == GameStatus.PAUSED) {
                status = GameStatus.RUNNING;
            }
            return snapshotUnsafe();
        }
    }

    public GameStateResponse pauseGame() {
        synchronized (lock) {
            if (status == GameStatus.RUNNING) {
                status = GameStatus.PAUSED;
            }
            return snapshotUnsafe();
        }
    }

    public GameStateResponse restartGame() {
        synchronized (lock) {
            resetState();
            return snapshotUnsafe();
        }
    }

    public GameStateResponse spawnWave() {
        synchronized (lock) {
            if (status == GameStatus.GAME_OVER || status == GameStatus.VICTORY || status == GameStatus.EXPLODING) {
                return snapshotUnsafe();
            }
            if (!hasMoreWavesUnsafe()) {
                return snapshotUnsafe();
            }
            if (status == GameStatus.READY || status == GameStatus.PAUSED) {
                status = GameStatus.RUNNING;
            }
            waveNumber++;
            Wave wave = createWave(waveNumber);
            for (int index = 0; index < wave.soldierCount(); index++) {
                double offset = index * 55.0;
                soldiers.add(new Soldier(
                        UUID.randomUUID().toString(),
                        0,
                        FIELD_END + offset,
                        wave.baseSpeed(),
                        wave.soldierHealth(),
                        wave.attackDamage(),
                        1.0
                ));
            }
            return snapshotUnsafe();
        }
    }

    public GameStateResponse applyUpgrade(UpgradeType type) {
        synchronized (lock) {
            tower = switch (type) {
                case SPEED -> new SpeedUpgradeDecorator(tower);
                case DAMAGE -> new DamageUpgradeDecorator(tower);
                case SHIELD -> new ShieldUpgradeDecorator(tower);
            };
            return snapshotUnsafe();
        }
    }

    public GameStateResponse getSnapshot() {
        synchronized (lock) {
            return snapshotUnsafe();
        }
    }

    public void shutdown() {
        scheduler.shutdownNow();
    }

    private void tick() {
        synchronized (lock) {
            if (status == GameStatus.EXPLODING) {
                updateExplosionUnsafe();
                return;
            }
            if (status != GameStatus.RUNNING) {
                return;
            }
            tick++;
            double nowSeconds = Time.nowSeconds();

            for (Soldier soldier : soldiers) {
                soldier.update(DELTA_SECONDS, nowSeconds);
                if (soldier.canAttack(nowSeconds)) {
                    tower.takeDamage(soldier.getAttackDamage());
                    soldier.markAttack(nowSeconds);
                }
            }

            TowerStats towerStats = tower.getStats(nowSeconds);
            if (!soldiers.isEmpty() && nowSeconds - lastTowerShotAt >= 1.0 / towerStats.fireRate()) {
                projectiles.addAll(tower.attack(soldiers, nowSeconds));
                lastTowerShotAt = nowSeconds;
            }
            updateProjectiles();
            soldiers.removeIf(soldier -> !soldier.isAlive());

            if (tower.isDestroyed()) {
                status = GameStatus.EXPLODING;
                explosionStartAt = nowSeconds;
                particles = createExplosionParticles();
                return;
            }

            if (!hasMoreWavesUnsafe() && soldiers.isEmpty()) {
                status = GameStatus.VICTORY;
            }
        }
    }

    private void updateProjectiles() {
        Iterator<Projectile> iterator = projectiles.iterator();
        while (iterator.hasNext()) {
            Projectile projectile = iterator.next();
            projectile.advance(DELTA_SECONDS);
            Soldier target = soldiers.stream()
                    .filter(soldier -> soldier.getId().equals(projectile.getTargetId()))
                    .findFirst()
                    .orElse(null);
            if (target == null) {
                iterator.remove();
                continue;
            }
            if (projectile.getPosition() >= target.getPosition()) {
                boolean killed = target.takeDamage(projectile.getDamage());
                if (killed) {
                    score += 10;
                }
                iterator.remove();
            }
        }
    }

    private Wave createWave(int currentWave) {
        return switch (currentWave) {
            case 1 -> new Wave(1, 5, 50, 30, 10);
            case 2 -> new Wave(2, 8, 70, 35, 12);
            case 3 -> new Wave(3, 12, 90, 40, 15);
            case 4 -> new Wave(4, 15, 120, 45, 18);
            default -> new Wave(5, 20, 150, 50, 20);
        };
    }

    private void updateExplosionUnsafe() {
        double elapsed = Time.nowSeconds() - explosionStartAt;
        if (elapsed >= EXPLOSION_DURATION_SECONDS) {
            particles.clear();
            status = GameStatus.GAME_OVER;
        }
    }

    private List<Particle> createExplosionParticles() {
        List<Particle> created = new ArrayList<>(EXPLOSION_PARTICLES);
        double centerX = 95.0;
        double centerY = 258.0;
        for (int i = 0; i < EXPLOSION_PARTICLES; i++) {
            double angle = (Math.PI * 2 * i) / EXPLOSION_PARTICLES;
            double speed = 80.0 + random.nextDouble() * 140.0;
            String color = random.nextBoolean() ? "ORANGE" : "RED";
            created.add(new Particle(
                    centerX,
                    centerY,
                    Math.cos(angle) * speed,
                    Math.sin(angle) * speed,
                    4.0 + random.nextDouble() * 8.0,
                    color
            ));
        }
        return created;
    }

    private boolean hasMoreWavesUnsafe() {
        return waveNumber < TOTAL_WAVES;
    }

    private void resetState() {
        tower = new BaseTank();
        soldiers = new ArrayList<>();
        projectiles = new ArrayList<>();
        particles = new ArrayList<>();
        status = GameStatus.READY;
        waveNumber = 0;
        score = 0;
        tick = 0;
        lastTowerShotAt = -1.0;
        explosionStartAt = -1.0;
    }

    private GameStateResponse snapshotUnsafe() {
        double nowSeconds = Time.nowSeconds();
        TowerStats stats = tower.getStats(nowSeconds);
        TowerView towerView = new TowerView(
                stats.name(),
                stats.health(),
                stats.shield(),
                stats.fireRate(),
                stats.damage(),
                stats.decorators(),
                stats.recoilOffset()
        );
        List<SoldierView> soldierViews = soldiers.stream()
                .map(soldier -> new SoldierView(
                        soldier.getId(),
                        soldier.getLane(),
                        soldier.getPosition(),
                        soldier.getHealth(),
                        soldier.getSpeedMultiplier()
                ))
                .toList();
        List<ProjectileView> projectileViews = projectiles.stream()
                .map(projectile -> new ProjectileView(
                        projectile.getId(),
                        projectile.getPosition(),
                        projectile.getDamage()
                ))
                .toList();

        double explosionElapsed = status == GameStatus.EXPLODING ? Math.max(0.0, nowSeconds - explosionStartAt) : -1.0;
        double progress = explosionElapsed < 0 ? 0.0 : Math.min(1.0, explosionElapsed / EXPLOSION_DURATION_SECONDS);
        double opacity = 1.0 - progress;
        List<ParticleView> particleViews = status == GameStatus.EXPLODING
                ? particles.stream().map(particle -> new ParticleView(
                particle.xAt(explosionElapsed),
                particle.yAt(explosionElapsed),
                particle.radiusAt(progress),
                opacity,
                particle.color()
        )).toList()
                : List.of();

        return new GameStateResponse(
                status.name(),
                waveNumber,
                TOTAL_WAVES,
                hasMoreWavesUnsafe(),
                score,
                tick,
                towerView,
                soldierViews,
                projectileViews,
                particleViews
        );
    }
}
