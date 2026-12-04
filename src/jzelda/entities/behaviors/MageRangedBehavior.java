package jzelda.entities.behaviors;

import java.awt.geom.Rectangle2D;
import java.util.Random;
import jzelda.entities.Direction;
import jzelda.entities.Enemy;
import jzelda.entities.FireballProjectile;
import jzelda.entities.MageEnemy;
import jzelda.entities.Player;
import jzelda.model.GameConfig;
import jzelda.model.GameModel;

/** Strategia del mago: mantiene distanza, spara e si teletrasporta sul lato opposto. */
public final class MageRangedBehavior implements EnemyBehavior {
    private static final double WALK_SPEED = 0.65;
    private static final double MIN_DISTANCE = GameConfig.TILE_SIZE * 3.0;
    private static final double MAX_DISTANCE = GameConfig.TILE_SIZE * 7.0;
    private static final long TELEPORT_INTERVAL_MS = 4_000L;
    private static final long SHOT_INTERVAL_MS = 2_000L;

    private final Random random = new Random();
    private long movementDecisionMs;
    private long shotClockMs;
    private long teleportClockMs;
    private Direction movementDirection = Direction.NONE;
    private double teleportTargetX;
    private double teleportTargetY;

    /**
     * Avanza i contatori e gestisce prima le animazioni speciali già avviate. In stato normale dà precedenza al tiro scaduto, poi al teletrasporto, poi al movimento. Il contatto fisico può danneggiare il giocatore.
     *
     * @param enemy nemico da aggiornare o controllare
     * @param model modello su cui opera il componente
     * @param deltaMs tempo trascorso in millisecondi
     */
    @Override
    public void update(Enemy enemy, GameModel model, long deltaMs) {
        if (!(enemy instanceof MageEnemy)) {
            return;
        }
        MageEnemy mage = (MageEnemy) enemy;
        long dt = Math.max(0L, deltaMs);
        mage.advanceVisualClock(dt);
        teleportClockMs += dt;
        shotClockMs += dt;

        if (mage.getVisualState() == MageEnemy.VisualState.TELEPORT_OUT) {
            mage.setMoving(false);
            if (mage.getVisualClockMs() >= MageEnemy.TELEPORT_PHASE_DURATION_MS) {
                mage.setPosition(teleportTargetX, teleportTargetY);
                mage.beginTeleportIn();
            }
            return;
        }
        if (mage.getVisualState() == MageEnemy.VisualState.TELEPORT_IN) {
            mage.setMoving(false);
            if (mage.getVisualClockMs() >= MageEnemy.TELEPORT_PHASE_DURATION_MS) {
                mage.finishSpecialAnimation();
            }
            return;
        }
        if (mage.getVisualState() == MageEnemy.VisualState.ATTACK) {
            mage.setMoving(false);
            if (mage.shouldReleaseFireball()) {
                releaseFireball(mage, model);
                mage.markFireballReleased();
            }
            if (mage.getVisualClockMs() >= MageEnemy.ATTACK_DURATION_MS) {
                mage.finishSpecialAnimation();
            }
            return;
        }

        movementDecisionMs -= dt;

        Player player = model.getPlayer();
        if (player == null) {
            mage.setMoving(false);
            return;
        }

        double deltaX = player.getBounds().getCenterX() - mage.getBounds().getCenterX();
        double deltaY = player.getBounds().getCenterY() - mage.getBounds().getCenterY();
        double distance = Math.hypot(deltaX, deltaY);
        // Se tiro e teletrasporto scadono insieme, dà la precedenza al tiro
        // per mantenere regolare la frequenza dei colpi.
        if (shotClockMs >= SHOT_INTERVAL_MS) {
            shotClockMs -= SHOT_INTERVAL_MS;
            mage.beginRangedAttack(cardinalDirection(deltaX, deltaY));
            return;
        }

        if (teleportClockMs >= TELEPORT_INTERVAL_MS && chooseOppositeTeleportTarget(mage, player, model)) {
            teleportClockMs -= TELEPORT_INTERVAL_MS;
            mage.beginTeleportOut();
            return;
        }

        if (movementDecisionMs <= 0L) {
            movementDecisionMs = 650L + random.nextInt(750);
            movementDirection = chooseMovementDirection(deltaX, deltaY, distance);
        }
        moveMage(mage, model);

        if (mage.getBounds().intersects(player.getBounds())) {
            model.damagePlayer(mage.getContactDamage(), "Contatto con il mago", model.directionFromPlayerTo(mage));
        }
    }

    private Direction chooseMovementDirection(double deltaX, double deltaY, double distance) {
        if (distance < MIN_DISTANCE) {
            return cardinalDirection(-deltaX, -deltaY);
        }
        if (distance > MAX_DISTANCE) {
            return cardinalDirection(deltaX, deltaY);
        }

        // Alla distanza preferita il mago si sposta lateralmente.
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return random.nextBoolean() ? Direction.UP : Direction.DOWN;
        }
        return random.nextBoolean() ? Direction.LEFT : Direction.RIGHT;
    }

    private void moveMage(MageEnemy mage, GameModel model) {
        if (movementDirection == Direction.NONE) {
            mage.setMoving(false);
            return;
        }
        boolean moved = model.moveEnemyWithCollision(mage, movementDirection.dx() * WALK_SPEED,
                movementDirection.dy() * WALK_SPEED);
        mage.setMoving(moved);
        if (moved) {
            mage.setDirection(movementDirection);
        } else {
            movementDirection = perpendicularDirection(movementDirection);
            movementDecisionMs = 220L;
        }
    }

    private Direction perpendicularDirection(Direction blocked) {
        if (blocked == Direction.LEFT || blocked == Direction.RIGHT) {
            return random.nextBoolean() ? Direction.UP : Direction.DOWN;
        }
        return random.nextBoolean() ? Direction.LEFT : Direction.RIGHT;
    }

    private void releaseFireball(MageEnemy mage, GameModel model) {
        Direction direction = mage.getDirection();
        double x = mage.getBounds().getCenterX() - 5.0 + direction.dx() * 10.0;
        double y = mage.getBounds().getCenterY() - 5.0 + direction.dy() * 10.0;
        Player player = model.getPlayer();
        // Cattura una sola volta la posizione del giocatore: il proiettile
        // raggiunge quel punto senza inseguire i movimenti successivi.
        double targetX = player.getBounds().getCenterX() - 5.0;
        double targetY = player.getBounds().getCenterY() - 5.0;
        model.spawnProjectile(new FireballProjectile(x, y, targetX, targetY));
        model.getServices().audio().playEffect("attack.wav");
    }

    private boolean chooseOppositeTeleportTarget(MageEnemy mage, Player player, GameModel model) {
        double roomCenterX = GameConfig.ROOM_OFFSET_X + GameConfig.ROOM_WIDTH / 2.0;
        double roomCenterY = GameConfig.ROOM_OFFSET_Y + GameConfig.ROOM_HEIGHT / 2.0;
        double currentOffsetX = mage.getBounds().getCenterX() - roomCenterX;
        double currentOffsetY = mage.getBounds().getCenterY() - roomCenterY;
        boolean oppositeHorizontal = Math.abs(currentOffsetX) >= Math.abs(currentOffsetY);

        for (int attempt = 0; attempt < 48; attempt++) {
            int column = 2 + random.nextInt(GameConfig.MAP_COLUMNS - 4);
            int row = 2 + random.nextInt(GameConfig.MAP_ROWS - 4);
            double x = GameConfig.toPlayX(column) + (GameConfig.TILE_SIZE - mage.getWidth()) / 2.0;
            double y = GameConfig.toPlayY(row) + (GameConfig.TILE_SIZE - mage.getHeight()) / 2.0;
            Rectangle2D.Double candidate = mage.getCollisionBounds(x, y);
            boolean onOppositeSide = oppositeHorizontal
                    ? Math.signum(candidate.getCenterX() - roomCenterX) == -Math.signum(currentOffsetX)
                    : Math.signum(candidate.getCenterY() - roomCenterY) == -Math.signum(currentOffsetY);
            boolean tooCloseToPlayer = Math.hypot(candidate.getCenterX() - player.getBounds().getCenterX(),
                    candidate.getCenterY() - player.getBounds().getCenterY()) < GameConfig.TILE_SIZE * 2.0;
            boolean occupiedByEnemy = model.getCurrentLevel().activeEnemies()
                    .anyMatch(other -> other != mage && other.blocksMovement()
                            && other.getCollisionBounds().intersects(candidate));
            if (!onOppositeSide || model.getCurrentLevel().isBlocked(candidate) || tooCloseToPlayer
                    || occupiedByEnemy) {
                continue;
            }
            teleportTargetX = x;
            teleportTargetY = y;
            return true;
        }
        return false;
    }

    private Direction cardinalDirection(double deltaX, double deltaY) {
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX < 0 ? Direction.LEFT : Direction.RIGHT;
        }
        return deltaY < 0 ? Direction.UP : Direction.DOWN;
    }

    /**
     * Restituisce l’identificativo del comportamento, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comportamento, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "MageRanged";
    }
}
