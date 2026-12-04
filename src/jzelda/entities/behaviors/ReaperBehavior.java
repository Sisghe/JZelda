package jzelda.entities.behaviors;

import java.awt.geom.Rectangle2D;
import jzelda.entities.Direction;
import jzelda.entities.Enemy;
import jzelda.entities.Player;
import jzelda.model.GameConfig;
import jzelda.model.GameModel;

/** Strategia del Reaper: pattuglia, inseguimento e attacco ravvicinato. */
public class ReaperBehavior implements EnemyBehavior {
    private static final double SPEED = 1.7;
    private static final int ROAM_RANGE = GameConfig.TILE_SIZE * 3;
    private static final int CHASE_RANGE_X = GameConfig.TILE_SIZE * 8;
    private static final int CHASE_RANGE_Y = GameConfig.TILE_SIZE * 7;
    private double spawnX;
    private boolean initialized;
    private Direction roamDirection = Direction.RIGHT;
    private Direction detourDirection = Direction.UP;
    private long detourMs;

    /**
     * Memorizza il punto di pattuglia al primo aggiornamento. Durante l’attacco controlla una sola volta il fotogramma di impatto; altrimenti cerca il giocatore vicino, pattuglia fuori portata o insegue provando prima l’asse più distante e poi deviazioni locali.
     *
     * @param enemy nemico da aggiornare o controllare
     * @param model modello su cui opera il componente
     * @param deltaMs tempo trascorso in millisecondi
     */
    @Override
    public void update(Enemy enemy, GameModel model, long deltaMs) {
        if (!initialized) {
            spawnX = enemy.getX();
            initialized = true;
        }
        enemy.setMoving(false);
        if (enemy.isAttacking()) {
            if (enemy.getAttackFrame() >= Enemy.ATTACK_IMPACT_FRAME && !enemy.isAttackDamageApplied()) {
                enemy.applyMeleeDamageIfNeeded(model);
            }
            return;
        }

        Player player = model.getPlayer();
        Direction melee = meleeDirection(enemy, player);
        if (melee != Direction.NONE) {
            enemy.setDirection(melee);
            if (enemy.getAttackCooldownMs() == 0) {
                detourMs = 0;
                enemy.startAttack();
            }
            return;
        }

        double dx = player.getCollisionBounds().getCenterX() - enemy.getCollisionBounds().getCenterX();
        double dy = player.getCollisionBounds().getCenterY() - enemy.getCollisionBounds().getCenterY();
        if (Math.abs(dx) > CHASE_RANGE_X || Math.abs(dy) > CHASE_RANGE_Y) {
            detourMs = 0;
            roam(enemy, model);
            return;
        }

        // Quando entrambi gli assi sono bloccati, prova un breve tratto laterale.
        if (detourMs > 0) {
            detourMs = Math.max(0, detourMs - Math.max(0, deltaMs));
            if (move(enemy, model, detourDirection)) {
                return;
            }
            detourMs = 0;
        }

        Direction horizontal = Math.abs(dx) < 2 ? Direction.NONE : dx < 0 ? Direction.LEFT : Direction.RIGHT;
        Direction vertical = Math.abs(dy) < 2 ? Direction.NONE : dy < 0 ? Direction.UP : Direction.DOWN;
        Direction first = Math.abs(dx) > Math.abs(dy) ? horizontal : vertical;
        Direction second = Math.abs(dx) > Math.abs(dy) ? vertical : horizontal;
        if (move(enemy, model, first) || move(enemy, model, second)) {
            return;
        }

        // Ruota il tentativo successivo: non insiste per sempre contro lo stesso muro.
        for (int attempt = 0; attempt < 4; attempt++) {
            detourDirection = nextDirection(detourDirection);
            if (move(enemy, model, detourDirection)) {
                detourMs = 700;
                return;
            }
        }
    }

    private void roam(Enemy enemy, GameModel model) {
        if (enemy.getX() >= spawnX + ROAM_RANGE) {
            roamDirection = Direction.LEFT;
        } else if (enemy.getX() <= spawnX - ROAM_RANGE) {
            roamDirection = Direction.RIGHT;
        }
        if (!move(enemy, model, roamDirection)) {
            roamDirection = roamDirection.opposite();
        }
    }

    private boolean move(Enemy enemy, GameModel model, Direction direction) {
        if (direction == Direction.NONE) {
            return false;
        }
        if (!model.moveEnemyWithCollision(enemy, direction.dx() * SPEED, direction.dy() * SPEED)) {
            return false;
        }
        enemy.setDirection(direction);
        enemy.setMoving(true);
        return true;
    }

    private Direction nextDirection(Direction direction) {
        switch (direction) {
        case UP: return Direction.RIGHT;
        case RIGHT: return Direction.DOWN;
        case DOWN: return Direction.LEFT;
        default: return Direction.UP;
        }
    }

    private Direction meleeDirection(Enemy enemy, Player player) {
        Rectangle2D.Double body = enemy.getCollisionBounds();
        Rectangle2D.Double target = player.getCollisionBounds();
        int reach = GameConfig.TILE_SIZE;
        if (new Rectangle2D.Double(body.x - reach, body.y, reach, body.height).intersects(target)) {
            return Direction.LEFT;
        }
        if (new Rectangle2D.Double(body.getMaxX(), body.y, reach, body.height).intersects(target)) {
            return Direction.RIGHT;
        }
        if (new Rectangle2D.Double(body.x, body.y - reach, body.width, reach).intersects(target)) {
            return Direction.UP;
        }
        if (new Rectangle2D.Double(body.x, body.getMaxY(), body.width, reach).intersects(target)) {
            return Direction.DOWN;
        }
        return Direction.NONE;
    }

    /**
     * Restituisce l’identificativo del comportamento, usato per riconoscerlo e descriverlo.
     * @return l’identificativo del comportamento, usato per riconoscerlo e descriverlo
     */
    @Override
    public String getName() {
        return "Reaper";
    }
}

