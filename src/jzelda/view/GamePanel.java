package jzelda.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.swing.JPanel;
import jzelda.entities.Direction;
import jzelda.entities.Enemy;
import jzelda.entities.FireballProjectile;
import jzelda.entities.MageEnemy;
import jzelda.entities.Player;
import jzelda.entities.Projectile;
import jzelda.levels.DoorVisualState;
import jzelda.levels.DungeonLayout;
import jzelda.levels.FireHazard;
import jzelda.levels.ItemDrop;
import jzelda.levels.Level;
import jzelda.levels.LevelExit;
import jzelda.levels.RoomPosition;
import jzelda.levels.RoomObject;
import jzelda.levels.RupeePickup;
import jzelda.model.GameConfig;
import jzelda.model.GameModel;
import jzelda.model.VisualEffect;
import jzelda.persistence.Profile;
import jzelda.persistence.ScoreEntry;
import jzelda.resources.ResourceManager;
import jzelda.shop.RoomShopOffer;

/** Disegna HUD, stanze, personaggi e menu leggendo lo stato del modello. */
public class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int PLAYER_BASE_DRAW_SIZE = 28;
    private static final double PLAYER_RENDER_SCALE = 6.0 / 7.0;
    private static final int PLAYER_DRAW_SIZE = (int) Math.round(PLAYER_BASE_DRAW_SIZE * PLAYER_RENDER_SCALE);
    private static final int PLAYER_ATTACK_CANVAS_WIDTH = 70;
    private static final int PLAYER_ATTACK_CANVAS_HEIGHT = 115;
    private static final int PLAYER_ATTACK_BODY_CANVAS_WIDTH = 70;
    private static final double PLAYER_BODY_SCALE = (double) PLAYER_DRAW_SIZE / PLAYER_ATTACK_CANVAS_WIDTH;
    private static final double ENEMY_BODY_SCALE = (double) PLAYER_BASE_DRAW_SIZE / PLAYER_ATTACK_CANVAS_WIDTH;
    private static final int PLAYER_ATTACK_RENDER_WIDTH = PLAYER_DRAW_SIZE;
    private static final int PLAYER_ATTACK_RENDER_HEIGHT = Math
            .round((float) PLAYER_ATTACK_RENDER_WIDTH * PLAYER_ATTACK_CANVAS_HEIGHT / (float) PLAYER_ATTACK_CANVAS_WIDTH);
    private static final int SWORD_ATTACK_FRAME_COUNT = 5;
    private static final long SWORD_ATTACK_FRAME_DURATION_MS = 52L;
    private static final double MOVEMENT_EPSILON = 0.001D;
    private static final int MINIMAP_SOURCE_WIDTH = 256;
    private static final int MINIMAP_SOURCE_HEIGHT = 176;
    private static final int MINIMAP_MAX_CELL_WIDTH = 128;
    private static final int MINIMAP_MAX_CELL_HEIGHT = 88;
    private static final int MINIMAP_MAX_WIDTH = GameConfig.ROOM_WIDTH - 64;
    private static final int MINIMAP_MAX_HEIGHT = GameConfig.ROOM_HEIGHT - 64;
    private static final int MINIMAP_GAP = 5;
    private static final int MINIMAP_PADDING = 10;
    private static final long MINIMAP_BLINK_INTERVAL_MS = 500L;
    private static final int COMPACT_MAP_CELL_WIDTH = 28;
    private static final int COMPACT_MAP_CELL_HEIGHT = 19;
    private static final int COMPACT_MAP_GAP = 3;
    private static final int COMPACT_MAP_PADDING = 6;
    private static final int SHOP_NPC_DRAW_SIZE = 48;
    private static final int SHOP_FIRE_DRAW_SIZE = 32;
    private static final int SHOP_ITEM_DRAW_SIZE = 24;
    private static final int WORLD_COIN_DRAW_SIZE = 48;
    private static final int FIRE_HAZARD_DRAW_SIZE = 64;
    private static final int SHOP_COIN_DRAW_SIZE = 14;
    private static final int SHOP_MULTIPLIER_DRAW_WIDTH = 20;
    private static final int SHOP_MULTIPLIER_DRAW_HEIGHT = 10;
    private static final int SHOP_PRICE_SPRITE_OVERLAP = 3;
    private static final long FIRE_FRAME_DURATION_MS = 220L;

    private final GameModel model;
    private final ResourceManager resources;
    private final Font pixelFont = new Font(Font.MONOSPACED, Font.BOLD, 14);
    private final Font titleFont = new Font(Font.MONOSPACED, Font.BOLD, 30);

    private double lastPlayerX = Double.NaN;
    private double lastPlayerY = Double.NaN;
    private int lastMovementFrame = 0;

    /**
     * Crea il pannello che rappresenta il modello.
     *
     * @param model modello su cui opera il componente
     */
    public GamePanel(GameModel model) {
        this.model = model;
        this.resources = model.getServices().resources();
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setFocusable(true);
        setDoubleBuffered(true);
    }

    /**
     * Swing richiama questo metodo quando il pannello va ridisegnato. Crea una copia di Graphics2D, riempie lo sfondo, calcola una scala uniforme e centra le coordinate logiche; disegna HUD, mondo e overlay, poi rilascia la copia con dispose.
     *
     * @param graphics contesto grafico ricevuto da Swing
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        /*
        * Riempie tutta la finestra reale.
        * Quando la finestra viene ingrandita, le eventuali bande laterali
        * restano dello stesso colore dello sfondo.
        */
        g.setColor(RetroPalette.INK);
        g.fillRect(0, 0, getWidth(), getHeight());

        /*
        * Scala il gioco mantenendo le proporzioni originali.
        * Il rendering interno continua a ragionare in coordinate logiche:
        * GameConfig.WINDOW_WIDTH x GameConfig.WINDOW_HEIGHT.
        */
        double scaleX = getWidth() / (double) GameConfig.WINDOW_WIDTH;
        double scaleY = getHeight() / (double) GameConfig.WINDOW_HEIGHT;
        double scale = Math.min(scaleX, scaleY);

        int scaledWidth = (int) Math.round(GameConfig.WINDOW_WIDTH * scale);
        int scaledHeight = (int) Math.round(GameConfig.WINDOW_HEIGHT * scale);

        int offsetX = (getWidth() - scaledWidth) / 2;
        int offsetY = (getHeight() - scaledHeight) / 2;

        /*
        * Da qui in poi tutto il gioco viene disegnato centrato e scalato.
        */
        g.translate(offsetX, offsetY);
        g.scale(scale, scale);

        /*
        * Mantiene l'effetto pixel art evitando interpolazione morbida.
        */
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        g.setClip(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        g.setFont(pixelFont);

        drawBackground(g);
        drawHud(g);

        if ("PLAYING".equals(model.getStateName()) || "PAUSED".equals(model.getStateName())
            || "DOOR_PROMPT".equals(model.getStateName()) || "DOOR_OPENING".equals(model.getStateName())) {
            drawLevel(g);
            drawEntities(g);
            drawEffects(g);
        }

        drawOverlays(g);
        drawBottomMessage(g);

        g.dispose();
    }

    private void drawBackground(Graphics2D g) {
        g.setColor(RetroPalette.INK);
        g.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
    }
    private void drawHud(Graphics2D g) {
        g.setColor(RetroPalette.HUD);
        g.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.HUD_HEIGHT);
        g.setColor(RetroPalette.TEXT);
        Profile profile = model.getServices().profiles().getCurrentProfile();
        String nickname = profile == null ? "-" : profile.getNickname();
        g.drawString("Profilo: " + nickname, 12, 20);
        g.drawString("Stato: " + model.getStateName(), 12, 40);
        if (model.getCurrentLevel() != null) {
            g.drawString("Stanza " + model.getLevelManager().getCurrentRoomId(), 12, 60);
        }
        g.drawString("Score " + model.getScore(), 360, 20);
        g.drawString("Tempo " + formatElapsedTime(model.getRunElapsedMs()), 500, 20);
        drawSprite(g, "item_coin", 360, 26, 16, 16);
        g.setColor(RetroPalette.TEXT);
        g.drawString("x" + model.getPlayer().getRupees(), 376, 40);
        g.drawString("Vite " + model.getPlayer().getLives(), 360, 60);
        drawHearts(g, 360, 78, model.getPlayer().getHealth(), model.getPlayer().getMaxHealth());
        g.setColor(RetroPalette.GOLD);
        String hudMessage = model.getMessage();
        FontMetrics metrics = g.getFontMetrics();
        while (hudMessage.length() > 1 && metrics.stringWidth(hudMessage) > 330) {
            hudMessage = hudMessage.substring(0, hudMessage.length() - 1);
        }
        if (!hudMessage.equals(model.getMessage())) {
            hudMessage = hudMessage.substring(0, Math.max(0, hudMessage.length() - 3)) + "...";
        }
        g.drawString(hudMessage, 12, 84);
    }

    private void drawHearts(Graphics2D g, int x, int y, int health, int maxHealth) {
        for (int i = 0; i < maxHealth; i++) {
            g.setColor(i < health ? RetroPalette.RED : Color.DARK_GRAY);
            g.fillRect(x + i * 11, y, 8, 8);
        }
    }

    private void drawLevel(Graphics2D g) {
        Level level = model.getCurrentLevel();
        if (level == null) {
            return;
        }
        int levelX = GameConfig.ROOM_OFFSET_X;
        int levelY = GameConfig.HUD_HEIGHT + GameConfig.ROOM_OFFSET_Y;
        Image background = resolveRoomBackground();
        g.drawImage(background, levelX, levelY, GameConfig.ROOM_WIDTH, GameConfig.ROOM_HEIGHT, this);
        drawDoorOverlays(g, level);
    }

    /** Usa la variante delle porte, oppure lo sfondo originale se non è disponibile. */
    private Image resolveRoomBackground() {
        String roomId = model.getLevelManager().getCurrentRoomId();
        Image variant = resources.loadRoomSprite(model.getCurrentRoomSpriteName());
        return variant != null ? variant : resources.loadLevelBackground(roomId);
    }

    private void drawDoorOverlays(Graphics2D g, Level level) {
        String roomId = model.getLevelManager().getCurrentRoomId();
        if (roomId == null) {
            return;
        }
        for (LevelExit exit : level.getExits()) {
            if (!exit.isInitiallyLocked() || exit.getVisualId() == null || exit.getMapRow() < 0 || exit.getMapColumn() < 0) {
                continue;
            }
            DoorVisualState state = model.getDoorVisualState(exit);
            Image overlay = resources.getDoorSprite(roomId, exit.getVisualId(), state, model.getDoorOpeningFrame());
            if (overlay == null) {
                continue;
            }
            int x = GameConfig.toPlayX(exit.getMapColumn());
            int y = GameConfig.toPlayY(exit.getMapRow());
            int width = Math.max(1, overlay.getWidth(this));
            int height = Math.max(1, overlay.getHeight(this));
            g.drawImage(overlay, x, y, width, height, this);
        }
    }

    private void drawEntities(Graphics2D g) {
        Level level = model.getCurrentLevel();
        drawRoomObjects(g, level);
        for (RupeePickup rupee : level.getRupees()) {
            if (!rupee.isCollected()) {
                drawRupee(g, toScreenX(rupee.getX()), toScreenY(rupee.getY()));
            }
        }
        for (ItemDrop drop : level.getItemDrops()) {
            if (!drop.isCollected()) {
                drawSprite(g, drop.getItem().getSpriteKey(), toScreenX(drop.getX()) + 4, toScreenY(drop.getY()) + 4, 24,
                        24);
            }
        }
        for (FireHazard hazard : level.getFireHazards()) {
            drawFireHazard(g, hazard);
        }
        for (Projectile projectile : level.getProjectiles()) {
            drawProjectile(g, projectile);
        }
        for (Enemy enemy : level.getEnemies()) {
            if (enemy.isAlive()) {
                drawEnemy(g, enemy);
            }
        }
        drawPlayer(g, model.getPlayer());
    }

    private void drawRoomObjects(Graphics2D g, Level level) {
        int fireFrame = (int) ((model.getTitleClockMs() / FIRE_FRAME_DURATION_MS) % 2L);
        for (RoomObject object : level.getRoomObjects()) {
            int x = toScreenX(object.getX());
            int y = toScreenY(object.getY());
            if (object.getType() == RoomObject.Type.SHOP_NPC) {
                int offset = (SHOP_NPC_DRAW_SIZE - GameConfig.TILE_SIZE) / 2;
                drawSprite(g, "NPC_shop", x - offset, y - (SHOP_NPC_DRAW_SIZE - GameConfig.TILE_SIZE),
                        SHOP_NPC_DRAW_SIZE, SHOP_NPC_DRAW_SIZE);
            } else if (object.getType() == RoomObject.Type.ETERNAL_FIRE) {
                drawSprite(g, "fire_" + fireFrame, x, y, SHOP_FIRE_DRAW_SIZE, SHOP_FIRE_DRAW_SIZE);
            }
        }

        List<RoomObject> slots = level.getRoomObjects(RoomObject.Type.SHOP_PRICE_SLOT);
        List<RoomShopOffer> offers = model.getRoomShop().getOffers();
        int count = Math.min(slots.size(), offers.size());
        for (int index = 0; index < count; index++) {
            RoomShopOffer offer = offers.get(index);
            if (offer.isPurchased()) {
                continue;
            }
            RoomObject slot = slots.get(index);
            int slotX = toScreenX(slot.getX());
            int slotY = toScreenY(slot.getY());
            int itemX = slotX + (GameConfig.TILE_SIZE - SHOP_ITEM_DRAW_SIZE) / 2;
            int itemY = slotY - GameConfig.TILE_SIZE
                    + (GameConfig.TILE_SIZE - SHOP_ITEM_DRAW_SIZE) / 2;
            drawSprite(g, offer.getItem().getSpriteKey(), itemX, itemY,
                    SHOP_ITEM_DRAW_SIZE, SHOP_ITEM_DRAW_SIZE);

            int coinY = slotY + (GameConfig.TILE_SIZE - SHOP_COIN_DRAW_SIZE) / 2;
            int priceWidth = SHOP_COIN_DRAW_SIZE - SHOP_PRICE_SPRITE_OVERLAP
                    + SHOP_MULTIPLIER_DRAW_WIDTH;
            int coinX = slotX + (GameConfig.TILE_SIZE - priceWidth) / 2;
            drawSprite(g, "item_coin", coinX, coinY, SHOP_COIN_DRAW_SIZE, SHOP_COIN_DRAW_SIZE);
            int multiplierY = slotY + (GameConfig.TILE_SIZE - SHOP_MULTIPLIER_DRAW_HEIGHT) / 2;
            drawSprite(g, "x" + offer.getPrice(), coinX + SHOP_COIN_DRAW_SIZE - SHOP_PRICE_SPRITE_OVERLAP,
                    multiplierY,
                    SHOP_MULTIPLIER_DRAW_WIDTH, SHOP_MULTIPLIER_DRAW_HEIGHT);
        }
    }

    private void drawSprite(Graphics2D g, String key, int x, int y, int w, int h) {
        Image sprite = resources.getSprite(key);
        g.drawImage(sprite, x, y, w, h, this);
    }

    private void drawRupee(Graphics2D g, int x, int y) {
        int offset = (WORLD_COIN_DRAW_SIZE - SHOP_ITEM_DRAW_SIZE) / 2;
        drawSprite(g, "item_coin", x - offset, y - offset, WORLD_COIN_DRAW_SIZE, WORLD_COIN_DRAW_SIZE);
    }

    private void drawProjectile(Graphics2D g, Projectile projectile) {
        if (projectile instanceof FireballProjectile) {
            drawMageFireball(g, (FireballProjectile) projectile);
            return;
        }
        g.setColor(RetroPalette.BLUE);
        g.fillOval(toScreenX(projectile.getX()), toScreenY(projectile.getY()), projectile.getWidth(), projectile.getHeight());
        g.setColor(Color.BLACK);
        g.drawOval(toScreenX(projectile.getX()), toScreenY(projectile.getY()), projectile.getWidth(), projectile.getHeight());
    }

    private void drawMageFireball(Graphics2D g, FireballProjectile fireball) {
        int centerX = toScreenX(fireball.getX()) + fireball.getWidth() / 2;
        int centerY = toScreenY(fireball.getY()) + fireball.getHeight() / 2;
        String base = "enemies/mage/";
        if (fireball.isImpacting()) {
            Image sprite = resources.getSprite(base + "enemy_mage_fireball_impact_" + fireball.getImpactFrame());
            int size = 24;
            g.drawImage(sprite, centerX - size / 2, centerY - size / 2, size, size, this);
            return;
        }

        Image sprite = resources.getSprite(base + "enemy_mage_fireball_" + fireball.getTravelFrame());
        double angle = fireball.getTravelAngleRadians();
        AffineTransform previous = g.getTransform();
        g.translate(centerX, centerY);
        g.rotate(angle);
        g.drawImage(sprite, -8, -8, 16, 16, this);
        g.setTransform(previous);
    }

    private void drawFireHazard(Graphics2D g, FireHazard hazard) {
        int offset = (FIRE_HAZARD_DRAW_SIZE - GameConfig.TILE_SIZE) / 2;
        drawSprite(g, "fire_" + hazard.getFrame(), toScreenX(hazard.getX()) - offset,
                toScreenY(hazard.getY()) - offset, FIRE_HAZARD_DRAW_SIZE, FIRE_HAZARD_DRAW_SIZE);
    }

    private void drawEnemy(Graphics2D g, Enemy enemy) {
        String base = enemy.getSpriteKey();
        if (enemy instanceof MageEnemy) {
            drawMageEnemy(g, (MageEnemy) enemy);
            return;
        }
        if ("enemy_reaper".equals(base)) {
            // Rispetta le maiuscole dei percorsi anche sui sistemi Linux.
            String dir = directionKey(enemy.getDirection());
            String key;
            if (enemy.isAttacking()) {
                key = "enemies/reaper/enemy_reaper_" + dir + "_attack_" + enemy.getAttackFrame();
            } else {
                int frame = enemy.isMoving() ? enemy.getAnimationFrame() : 0;
                key = "enemies/reaper/enemy_reaper_" + dir + "_" + frame;
            }
            Image sprite = resources.getSprite(key);
            // Mantiene uniforme la scala dei fotogrammi di attacco.
            double scale = ENEMY_BODY_SCALE; // Il nemico conserva la scala originale di 28 / 70.
            int srcW = sprite == null ? 0 : sprite.getWidth(null);
            int srcH = sprite == null ? 0 : sprite.getHeight(null);
            int drawW = srcW <= 0 ? 28 : Math.max(1, (int) Math.round(srcW * scale));
            int drawH = srcH <= 0 ? 28 : Math.max(1, (int) Math.round(srcH * scale));
            // Centra lo sprite sulla hitbox del nemico per evitare oscillazioni.
            int centerX = toScreenX(enemy.getX()) + enemy.getWidth() / 2;
            int centerY = toScreenY(enemy.getY()) + enemy.getHeight() / 2;
            int renderX = centerX - drawW / 2;
            int renderY = centerY - drawH / 2;

            if (sprite != null) {
                g.drawImage(sprite, renderX, renderY, drawW, drawH, this);
            } else {
                drawSprite(g, key, renderX, renderY, drawW, drawH);
            }
            return;
        }

        String key = enemy.getSpriteKey() + enemy.getAnimationFrame();
        drawSprite(g, key, toScreenX(enemy.getX()), toScreenY(enemy.getY()), 28, 28);
    }


    private void drawMageEnemy(Graphics2D g, MageEnemy mage) {
        String root = "enemies/mage/enemy_mage_";
        String key;
        int sourcePivotX;
        int sourcePivotY;

        if (mage.getVisualState() == MageEnemy.VisualState.TELEPORT_OUT
                || mage.getVisualState() == MageEnemy.VisualState.TELEPORT_IN) {
            key = root + "teleport_" + mage.getTeleportFrame();
            sourcePivotX = 35;
            sourcePivotY = 65;
        } else {
            String direction = directionKey(mage.getDirection());
            if (mage.getVisualState() == MageEnemy.VisualState.ATTACK) {
                key = root + direction + "_attack_" + mage.getRangedAttackFrame();
                sourcePivotX = direction.equals("left") || direction.equals("right") ? 59 : 35;
                sourcePivotY = direction.equals("left") || direction.equals("right") ? 65 : 89;
            } else if (mage.isMoving()) {
                key = root + direction + "_" + mage.getAnimationFrame();
                sourcePivotX = direction.equals("left") || direction.equals("right") ? 59 : 35;
                sourcePivotY = direction.equals("left") || direction.equals("right") ? 65 : 89;
            } else {
                key = root + "idle_" + direction;
                sourcePivotX = 35;
                sourcePivotY = 65;
            }
        }

        Image sprite = resources.getSprite(key);
        int sourceWidth = Math.max(1, sprite.getWidth(this));
        int sourceHeight = Math.max(1, sprite.getHeight(this));
        int drawWidth = Math.max(1, (int) Math.round(sourceWidth * ENEMY_BODY_SCALE));
        int drawHeight = Math.max(1, (int) Math.round(sourceHeight * ENEMY_BODY_SCALE));
        int targetPivotX = toScreenX(mage.getX()) + mage.getWidth() / 2;
        int targetPivotY = toScreenY(mage.getY()) + mage.getHeight();
        int renderX = targetPivotX - (int) Math.round(sourcePivotX * ENEMY_BODY_SCALE);
        int renderY = targetPivotY - (int) Math.round(sourcePivotY * ENEMY_BODY_SCALE);
        g.drawImage(sprite, renderX, renderY, drawWidth, drawHeight, this);
    }

    private void drawPlayer(Graphics2D g, Player player) {
        boolean flash = player.isInvulnerable() && ((model.getTitleClockMs() / 80) % 2 == 0);
        if (!flash) {
            String key = playerSpriteKey(player);
            drawPlayerSprite(g, key, player);
        }
    }

    private void drawPlayerSprite(Graphics2D g, String key, Player player) {
        int x = toScreenX(player.getX());
        int y = toScreenY(player.getY());
        int feetY = y + player.getHeight();
        int playerCenterX = x + player.getWidth() / 2;
        int bodyTopY = feetY - PLAYER_DRAW_SIZE;
        int bodyLeftX = playerCenterX - PLAYER_DRAW_SIZE / 2;

        Direction direction = model.isAttackFlashVisible() ? model.getAttackDirection() : player.getDirection();

        if (isUnarmedAttackSprite(key)) {
            drawUnarmedAttackSprite(g, key, direction, bodyTopY, feetY, playerCenterX);
            return;
        }

        /* Disegna movimento e scudo nella dimensione del corpo, indipendentemente dalla tela del PNG. */
        if (!isSwordAttackSprite(key)) {
            drawSprite(g, key, bodyLeftX, bodyTopY, PLAYER_DRAW_SIZE, PLAYER_DRAW_SIZE);
            return;
        }

        /* L'attacco con spada si estende nella direzione del colpo senza cambiare la hitbox del giocatore. */
        int renderX = x;
        int renderY = y;

        if (direction == Direction.LEFT || direction == Direction.RIGHT) {
            Image attackSprite = resources.getSprite(key);
            int[] targetSize = computeUniformAttackDrawSize(attackSprite);
            int drawWidth = targetSize[0];
            int drawHeight = targetSize[1];

            int bodyPivotX = estimateAttackBodyPivotX(direction, attackSprite);
            int scaledBodyPivotX = (int) Math.round(bodyPivotX * PLAYER_BODY_SCALE);
            int leftAnchorX = playerCenterX - scaledBodyPivotX;

            renderX = leftAnchorX;
            renderY = bodyTopY;


            if (attackSprite != null) {
                g.drawImage(attackSprite, renderX, renderY, drawWidth, drawHeight, this);
            } else {
                drawSprite(g, key, renderX, renderY, drawWidth, drawHeight);
            }
            return;
        }

        if (direction == Direction.DOWN) {
            Image attackSprite = resources.getSprite(key);
            int[] targetSize = computeUniformAttackDrawSize(attackSprite);
            int drawWidth = targetSize[0];
            int drawHeight = targetSize[1];
            int downRenderX = playerCenterX - (drawWidth / 2);
            int downRenderY = bodyTopY;


            if (attackSprite != null) {
                g.drawImage(attackSprite, downRenderX, downRenderY, drawWidth, drawHeight, this);
            } else {
                drawSprite(g, key, downRenderX, downRenderY, drawWidth, drawHeight);
            }
            return;
        }

        Image sprite = resources.getSprite(key);
        int[] targetSize = computeUniformAttackDrawSize(sprite);
        int drawWidth = targetSize[0];
        int drawHeight = targetSize[1];
        renderX = playerCenterX - (drawWidth / 2);
        renderY = feetY - drawHeight;


        if (sprite != null) {
            g.drawImage(sprite, renderX, renderY, drawWidth, drawHeight, this);
        } else {
            drawSprite(g, key, renderX, renderY, drawWidth, drawHeight);
        }
    }

    private int estimateAttackBodyPivotX(Direction direction, Image sprite) {
        int srcW = sprite == null ? 0 : sprite.getWidth(null);
        int rightBodyPivot = Math.max(0, PLAYER_ATTACK_BODY_CANVAS_WIDTH / 2);

        if (srcW <= 0 || srcW <= rightBodyPivot) {
            return rightBodyPivot;
        }
        if (direction == Direction.LEFT) {
            return srcW - 1 - rightBodyPivot;
        }
        return rightBodyPivot;
    }

    private int[] computeUniformAttackDrawSize(Image sprite) {
        int srcW = sprite == null ? 0 : sprite.getWidth(null);
        int srcH = sprite == null ? 0 : sprite.getHeight(null);
        if (srcW <= 0 || srcH <= 0) {
            return new int[] { PLAYER_ATTACK_RENDER_WIDTH, PLAYER_ATTACK_RENDER_HEIGHT };
        }

        int drawW = Math.max(1, (int) Math.round(srcW * PLAYER_BODY_SCALE));
        int drawH = Math.max(1, (int) Math.round(srcH * PLAYER_BODY_SCALE));
        return new int[] { drawW, drawH };
    }


    private boolean isSwordAttackSprite(String key) {
        return key != null && key.contains("_attack_sword_");
    }

    private boolean isUnarmedAttackSprite(String key) {
        return key != null && key.contains("_attack_unarmed_");
    }

    private void drawUnarmedAttackSprite(Graphics2D g, String key, Direction direction,
            int bodyTopY, int feetY, int playerCenterX) {
        Image sprite = resources.getSprite(key);
        int[] targetSize = computeUniformAttackDrawSize(sprite);
        int drawWidth = targetSize[0];
        int drawHeight = targetSize[1];
        int drawX;
        int drawY;

        if (direction == Direction.LEFT || direction == Direction.RIGHT) {
            int bodyPivotX = estimateAttackBodyPivotX(direction, sprite);
            int scaledBodyPivotX = (int) Math.round(bodyPivotX * PLAYER_BODY_SCALE);
            drawX = playerCenterX - scaledBodyPivotX;
            drawY = bodyTopY;
        } else if (direction == Direction.DOWN) {
            drawX = playerCenterX - drawWidth / 2;
            drawY = bodyTopY;
        } else {
            drawX = playerCenterX - drawWidth / 2;
            drawY = feetY - drawHeight;
        }

        if (sprite != null) {
            g.drawImage(sprite, drawX, drawY, drawWidth, drawHeight, this);
        } else {
            drawSprite(g, key, drawX, drawY, drawWidth, drawHeight);
        }
    }

    private String playerSpriteKey(Player player) {
        if (model.isAttackFlashVisible()) {
            String attackDirection = directionKey(model.getAttackDirection());
            if (player.hasSwordEquipped()) {
                return "player_" + attackDirection + "_attack_sword_" + swordAttackFrame();
            }
            return "player_" + attackDirection + "_attack_unarmed_" + unarmedAttackFrame();
        }

        String direction = directionKey(player.getDirection());
        int movementFrame = movementFrameFor(player);
        if (player.hasShield() && player.getDirection() != Direction.UP) {
            return "player_" + direction + "_shield_" + movementFrame;
        }

        return "player_" + direction + "_" + movementFrame;
    }

    private int unarmedAttackFrame() {
        return model.getAttackAnimationElapsedMs() < model.getAttackAnimationDurationMs() / 2L ? 0 : 1;
    }

    private int movementFrameFor(Player player) {
        double currentX = player.getX();
        double currentY = player.getY();

        if (Double.isNaN(lastPlayerX) || Double.isNaN(lastPlayerY)) {
            lastPlayerX = currentX;
            lastPlayerY = currentY;
            lastMovementFrame = player.getAnimationFrame();
            return lastMovementFrame;
        }

        boolean moved = Math.abs(currentX - lastPlayerX) > MOVEMENT_EPSILON
                || Math.abs(currentY - lastPlayerY) > MOVEMENT_EPSILON;

        lastPlayerX = currentX;
        lastPlayerY = currentY;

        if (moved) {
            lastMovementFrame = player.getAnimationFrame();
        }

        return lastMovementFrame;
    }

    private String directionKey(Direction direction) {
        if (direction == Direction.UP) {
            return "up";
        }
        if (direction == Direction.LEFT) {
            return "left";
        }
        if (direction == Direction.RIGHT) {
            return "right";
        }
        return "down";
    }

    private int swordAttackFrame() {
        int frame = (int) (model.getAttackAnimationElapsedMs() / SWORD_ATTACK_FRAME_DURATION_MS);
        return Math.min(SWORD_ATTACK_FRAME_COUNT - 1, frame);
    }


    private void drawEffects(Graphics2D g) {
        g.setColor(Color.WHITE);
        for (VisualEffect effect : model.getEffects()) {
            int y = toScreenY(effect.getY()) - (int) (effect.getProgress() * 20);
            g.drawString(effect.getText(), toScreenX(effect.getX()), y);
        }
    }

    private void drawBottomMessage(Graphics2D g) {
        String text = model.getBottomMessage();
        if (text == null || text.isEmpty() || !"PLAYING".equals(model.getStateName())) {
            return;
        }
        Font previousFont = g.getFont();
        g.setFont(pixelFont.deriveFont(Font.BOLD, 16F));
        FontMetrics metrics = g.getFontMetrics();
        int centerX = GameConfig.ROOM_OFFSET_X + GameConfig.ROOM_WIDTH / 2;
        int baselineY = GameConfig.HUD_HEIGHT + GameConfig.ROOM_OFFSET_Y + GameConfig.ROOM_HEIGHT - 12;
        int textX = centerX - metrics.stringWidth(text) / 2;
        int boxX = textX - 8;
        int boxY = baselineY - metrics.getAscent() - 5;
        int boxWidth = metrics.stringWidth(text) + 16;
        int boxHeight = metrics.getHeight() + 8;
        g.setColor(new Color(0, 0, 0, 205));
        g.fillRect(boxX, boxY, boxWidth, boxHeight);
        g.setColor(RetroPalette.GOLD);
        g.drawRect(boxX, boxY, boxWidth, boxHeight);
        g.setColor(RetroPalette.TEXT);
        g.drawString(text, textX, baselineY);
        g.setFont(previousFont);
    }

    private int toScreenX(double worldX) {
        return (int) worldX;
    }

    private int toScreenY(double worldY) {
        return GameConfig.HUD_HEIGHT + (int) worldY;
    }

    private void drawOverlays(Graphics2D g) {
        String state = model.getStateName();
        if ("PLAYING".equals(state)) {
            if (model.isMinimapVisible()) {
                drawFullMinimap(g);
            } else {
                drawCompactMinimap(g);
            }
        }

        if ("MENU".equals(state)) {
            drawMenu(g, "JZELDA", "Avventura action retrò originale", true);
        } else if ("PROFILE".equals(state)) {
            drawMenu(g, "PROFILI", "N = nuovo profilo, Invio = seleziona", true);
            drawProfileStats(g);
        } else if ("AVATAR".equals(state)) {
            drawMenu(g, "AVATAR", "Scegli l'immagine del profilo e premi Invio", true);
            String[] avatars = {"link", "merchant", "mage"};
            for (int i = 0; i < avatars.length; i++) {
                g.drawImage(resources.getSprite(avatarSprite(avatars[i])), 480, 225 + i * 30, 26, 26, null);
            }
        } else if ("RUN_SELECT".equals(state)) {
            drawSavedGames(g);
        } else if ("PAUSED".equals(state)) {
            drawDim(g);
            drawMenu(g, "PAUSA", "Invio = scegli, Esc = riprendi", false);
            drawPauseMessage(g);
        } else if ("DOOR_PROMPT".equals(state)) {
            drawDim(g);
            drawMenu(g, "PORTA CHIUSA", model.getMessage(), false);
        } else if ("DOOR_OPENING".equals(state)) {
            drawDim(g);
            drawCenteredTitle(g, "PORTA", model.getMessage());

        } else if ("GAME_OVER".equals(state)) {
            drawDim(g);
            drawCenteredTitle(g, model.getPlayer().getLives() > 0 ? "SCONFITTO" : "GAME OVER",
                    model.getMessage());
        } else if ("LEADERBOARD".equals(state)) {
            drawDim(g);
            drawLeaderboard(g);
        } else if ("VICTORY".equals(state)) {
            drawDim(g);
            drawVictorySummary(g);
        }
    }

    /** Ogni salvataggio ha l'avatar scelto alla creazione; gli elenchi lunghi scorrono. */
    private void drawSavedGames(Graphics2D g) {
        drawBox(g, 70, 100, 500, 390);
        g.setFont(titleFont);
        g.setColor(RetroPalette.GOLD);
        g.drawString("CONTINUA", 100, 150);
        g.setFont(pixelFont.deriveFont(12F));
        g.setColor(RetroPalette.TEXT);
        g.drawString("Frecce: seleziona   Invio: carica   Esc: menu", 100, 177);
        List<jzelda.persistence.RunSave> saves = model.getSavedGames();
        if (saves.isEmpty()) {
            g.drawString("Nessuna partita salvata.", 100, 235);
            g.drawString("Torna al menu e scegli Nuova partita.", 100, 260);
        } else {
            int first = Math.max(0, Math.min(model.getMenuIndex() - 2, saves.size() - 4));
            for (int i = first; i < Math.min(saves.size(), first + 4); i++) {
                jzelda.persistence.RunSave save = saves.get(i);
                int y = 195 + (i - first) * 59;
                g.setColor(i == model.getMenuIndex() ? RetroPalette.GOLD : RetroPalette.TEXT);
                g.drawRect(94, y, 450, 54);
                drawAvatar(g, model.getSavedGameAvatar(save), 100, y + 5, 44);
                g.drawString(save.getProfileId(), 158, y + 20);
                g.drawString(save.getCurrentRoomId() + "  Score: " + save.getScore(), 158, y + 39);
            }
            g.setColor(RetroPalette.BLUE);
            g.drawString((model.getMenuIndex() + 1) + " / " + saves.size(), 490, 450);
        }
        g.setColor(RetroPalette.BLUE);
        g.drawString(model.getMessage(), 100, 475);
        g.setFont(pixelFont);
    }

    /** Mostra anche gli errori di salvataggio dentro il pannello della pausa. */
    private void drawPauseMessage(Graphics2D g) {
        g.setFont(pixelFont.deriveFont(12F));
        g.setColor(RetroPalette.GOLD);
        String line = "";
        int y = 390;
        for (String word : model.getMessage().split(" ")) {
            if (g.getFontMetrics().stringWidth(line + word) > 350) {
                g.drawString(line, 140, y);
                y += 16;
                line = "";
                if (y > 422) {
                    return;
                }
            }
            line += word + " ";
        }
        g.drawString(line, 140, y);
        g.setFont(pixelFont);
    }

    private void drawVictorySummary(Graphics2D g) {
        int x = 55;
        int y = 135;
        int width = 530;
        int height = 285;
        drawBox(g, x, y, width, height);

        g.setFont(titleFont);
        g.setColor(RetroPalette.GOLD);
        drawCenteredString(g, "WIN", x, y + 66, width);

        g.setFont(pixelFont);
        g.setColor(RetroPalette.TEXT);
        drawCenteredString(g, "Tutti i nemici sono stati sconfitti", x, y + 112, width);
        drawCenteredString(g, "Tempo: " + formatElapsedTime(model.getRunElapsedMs()), x, y + 150, width);
        drawCenteredString(g, "Bonus tempo: +" + model.getFinalTimeBonus(), x, y + 180, width);

        g.setColor(RetroPalette.GOLD);
        drawCenteredString(g, "SCORE FINALE: " + model.getScore(), x, y + 218, width);
        g.setColor(RetroPalette.BLUE);
        drawCenteredString(g, "Invio/Esc per tornare al menu", x, y + 254, width);
    }

    private void drawCenteredString(Graphics2D g, String text, int x, int baselineY, int width) {
        FontMetrics metrics = g.getFontMetrics();
        int textX = x + Math.max(0, (width - metrics.stringWidth(text)) / 2);
        g.drawString(text, textX, baselineY);
    }

    private String formatElapsedTime(long elapsedMs) {
        long totalSeconds = Math.max(0L, elapsedMs) / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private String formatInventory(Map<String, Integer> inventory) {
        if (inventory.isEmpty()) {
            return "vuoto";
        }
        StringBuilder builder = new StringBuilder();
        inventory.forEach((key, value) -> builder.append(key).append('x').append(value).append(' '));
        return builder.toString();
    }

    private void drawDim(Graphics2D g) {
        g.setColor(RetroPalette.SHADOW);
        g.fillRect(0, GameConfig.HUD_HEIGHT, GameConfig.WINDOW_WIDTH, GameConfig.PLAY_HEIGHT);
    }

    private void drawMenu(Graphics2D g, String title, String subtitle, boolean fullscreen) {
        int x = fullscreen ? 70 : 110;
        int y = fullscreen ? 130 : 150;
        int w = fullscreen ? 500 : 420;
        int h = fullscreen ? 330 : 280;
        drawBox(g, x, y, w, h);
        g.setFont(titleFont);
        g.setColor(RetroPalette.GOLD);
        g.drawString(title, x + 30, y + 50);
        g.setFont(pixelFont);
        g.setColor(RetroPalette.TEXT);
        g.drawString(subtitle, x + 30, y + 78);
        List<String> options = model.getMenuOptions();
        for (int i = 0; i < options.size(); i++) {
            int oy = y + 118 + i * 30;
            g.setColor(i == model.getMenuIndex() ? RetroPalette.GOLD : RetroPalette.TEXT);
            g.drawString((i == model.getMenuIndex() ? "> " : "  ") + options.get(i), x + 42, oy);
        }
        g.setColor(RetroPalette.BLUE);
        g.drawString("Frecce/WASD: muovi  Spazio: attacca  P: pausa  E/Invio: conferma", 36, GameConfig.WINDOW_HEIGHT - 18);
    }

    private void drawBox(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(20, 26, 34, 230));
        g.fillRect(x, y, w, h);
        g.setStroke(new BasicStroke(3));
        g.setColor(RetroPalette.TEXT);
        g.drawRect(x, y, w, h);
        g.setStroke(new BasicStroke(1));
    }

    private void drawProfileStats(Graphics2D g) {
        Profile profile = model.getServices().profiles().getCurrentProfile();
        if (profile != null) {
            g.drawImage(resources.getSprite(avatarSprite(profile.getAvatar())), 500, 395, 36, 36, null);
            g.setColor(RetroPalette.BLUE);
            g.drawString("Totale partite profili: " + model.getServices().profiles().calculateTotalGames(), 105, 430);
            g.drawString("Profilo corrente: " + profile.getNickname(), 105, 452);
        }
    }

    /** Riutilizza le immagini originali mantenendo le proporzioni dentro il riquadro. */
    private void drawAvatar(Graphics2D g, String name, int x, int y, int size) {
        g.drawRect(x, y, size, size);
        Image avatar = resources.getSprite(avatarSprite(name));
        int width = avatar.getWidth(this);
        int height = avatar.getHeight(this);
        if (width > 0 && height > 0) {
            double scale = Math.min((size - 6.0) / width, (size - 6.0) / height);
            int w = Math.max(1, (int) Math.round(width * scale));
            int h = Math.max(1, (int) Math.round(height * scale));
            g.drawImage(avatar, x + (size - w) / 2, y + (size - h) / 2, w, h, this);
        }
    }

    private String avatarSprite(String avatar) {
        if ("merchant".equals(avatar)) {
            return "NPC_shop";
        }
        if ("mage".equals(avatar)) {
            return "enemies/mage/enemy_mage_idle_down";
        }
        return "player_down_0";
    }

    private void drawLeaderboard(Graphics2D g) {
        drawBox(g, 80, 100, 500, 390);
        g.setFont(titleFont);
        g.setColor(RetroPalette.GOLD);
        g.drawString("CLASSIFICA", 110, 150);
        g.setFont(pixelFont);
        int y = 190;
        List<ScoreEntry> top = model.getServices().leaderboard().topScores(10);
        if (top.isEmpty()) {
            g.setColor(RetroPalette.TEXT);
            g.drawString("Nessun punteggio salvato.", 120, y);
        } else {
            for (int i = 0; i < top.size(); i++) {
                ScoreEntry entry = top.get(i);
                g.setColor(i == 0 ? RetroPalette.GOLD : RetroPalette.TEXT);
                drawAvatar(g, entry.getAvatar(), 104, y + i * 28 - 19, 24);
                g.setFont(pixelFont.deriveFont(12F));
                g.drawString((i + 1) + ". " + entry.getNickname() + "  " + entry.getScore() + "  St. " + entry.getLevelReached()
                        + (entry.isVictory() ? "  WIN" : "  LOST"), 138, y + i * 28);
            }
        }
        g.setFont(pixelFont);
        g.setColor(RetroPalette.BLUE);
        g.drawString("Invio/Esc per tornare al menu", 110, 462);
    }

    private void drawCenteredTitle(Graphics2D g, String title, String subtitle) {
        drawBox(g, 105, 180, 430, 190);
        g.setFont(titleFont);
        g.setColor(RetroPalette.GOLD);
        g.drawString(title, 145, 245);
        g.setFont(pixelFont);
        g.setColor(RetroPalette.TEXT);
        g.drawString(subtitle, 145, 285);
    }

    /** Disegna la mappa completa delle stanze rivelate quando viene premuto M. */
    private void drawFullMinimap(Graphics2D g) {
        jzelda.levels.LevelManager lm = model.getLevelManager();
        DungeonLayout layout = lm.getCurrentDungeonLayout();
        if (layout == null) {
            return;
        }
        String currentRoomId = lm.getCurrentRoomId();
        Set<String> visitedRooms = model.getVisitedRooms();
        Set<String> revealedRooms = model.getRevealedRooms();
        if (currentRoomId == null || revealedRooms.isEmpty()) {
            return;
        }

        int minRow = Integer.MAX_VALUE;
        int maxRow = Integer.MIN_VALUE;
        int minColumn = Integer.MAX_VALUE;
        int maxColumn = Integer.MIN_VALUE;
        for (String roomId : layout.declaredRooms()) {
            RoomPosition position = layout.findRoom(roomId).orElse(null);
            if (position == null) {
                continue;
            }
            minRow = Math.min(minRow, position.row());
            maxRow = Math.max(maxRow, position.row());
            minColumn = Math.min(minColumn, position.column());
            maxColumn = Math.max(maxColumn, position.column());
        }
        if (minRow == Integer.MAX_VALUE) {
            return;
        }

        int rowSpan = maxRow - minRow + 1;
        int columnSpan = maxColumn - minColumn + 1;
        int widthForCells = MINIMAP_MAX_WIDTH - MINIMAP_PADDING * 2 - MINIMAP_GAP * (columnSpan - 1);
        int heightForCells = MINIMAP_MAX_HEIGHT - MINIMAP_PADDING * 2 - MINIMAP_GAP * (rowSpan - 1);
        double scale = Math.min(0.50D,
                Math.min(widthForCells / (double) (columnSpan * MINIMAP_SOURCE_WIDTH),
                        heightForCells / (double) (rowSpan * MINIMAP_SOURCE_HEIGHT)));
        int cellWidth = Math.max(16,
                Math.min(MINIMAP_MAX_CELL_WIDTH, (int) Math.floor(MINIMAP_SOURCE_WIDTH * scale)));
        int cellHeight = Math.max(11,
                Math.min(MINIMAP_MAX_CELL_HEIGHT, (int) Math.floor(MINIMAP_SOURCE_HEIGHT * scale)));
        int mapWidth = columnSpan * cellWidth + (columnSpan - 1) * MINIMAP_GAP + MINIMAP_PADDING * 2;
        int mapHeight = rowSpan * cellHeight + (rowSpan - 1) * MINIMAP_GAP + MINIMAP_PADDING * 2;
        int roomX = GameConfig.ROOM_OFFSET_X;
        int roomY = GameConfig.HUD_HEIGHT + GameConfig.ROOM_OFFSET_Y;
        int originX = roomX + (GameConfig.ROOM_WIDTH - mapWidth) / 2;
        int originY = roomY + (GameConfig.ROOM_HEIGHT - mapHeight) / 2;

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(roomX, roomY, GameConfig.ROOM_WIDTH, GameConfig.ROOM_HEIGHT);
        g.setColor(new Color(12, 16, 24, 218));
        g.fillRect(originX, originY, mapWidth, mapHeight);
        g.setColor(new Color(235, 226, 178, 220));
        g.drawRect(originX, originY, mapWidth, mapHeight);

        Map<String, Point> centers = new HashMap<>();
        for (String roomId : revealedRooms) {
            RoomPosition position = layout.findRoom(roomId).orElse(null);
            if (position == null) {
                continue;
            }
            int x = originX + MINIMAP_PADDING
                    + (position.column() - minColumn) * (cellWidth + MINIMAP_GAP);
            int y = originY + MINIMAP_PADDING + (position.row() - minRow) * (cellHeight + MINIMAP_GAP);
            centers.put(roomId, new Point(x + cellWidth / 2, y + cellHeight / 2));
        }

        drawMinimapConnections(g, lm, revealedRooms, centers);

        for (String roomId : revealedRooms) {
            RoomPosition position = layout.findRoom(roomId).orElse(null);
            if (position == null) {
                continue;
            }
            int x = originX + MINIMAP_PADDING
                    + (position.column() - minColumn) * (cellWidth + MINIMAP_GAP);
            int y = originY + MINIMAP_PADDING + (position.row() - minRow) * (cellHeight + MINIMAP_GAP);
            if (visitedRooms.contains(roomId)) {
                drawVisitedMinimapRoom(g, roomId, x, y, cellWidth, cellHeight);
            } else {
                drawRevealedMinimapRoom(g, x, y, cellWidth, cellHeight);
            }
            g.setColor(roomId.equals(currentRoomId) ? RetroPalette.GOLD : new Color(225, 225, 210));
            g.drawRect(x, y, cellWidth - 1, cellHeight - 1);
        }

        if ((model.getTitleClockMs() / MINIMAP_BLINK_INTERVAL_MS) % 2L == 0L) {
            Point currentCenter = centers.get(currentRoomId);
            if (currentCenter != null) {
                drawCurrentRoomTriangle(g, currentCenter.x, currentCenter.y, cellWidth, cellHeight);
            }
        }
    }

    /** Disegna in basso a destra la stanza corrente e quelle collegate dalle uscite ROOM. */
    private void drawCompactMinimap(Graphics2D g) {
        jzelda.levels.LevelManager levelManager = model.getLevelManager();
        DungeonLayout layout = levelManager.getCurrentDungeonLayout();
        String currentRoomId = levelManager.getCurrentRoomId();
        if (layout == null || currentRoomId == null) {
            return;
        }

        RoomPosition currentPosition = layout.findRoom(currentRoomId).orElse(null);
        if (currentPosition == null) {
            return;
        }

        Set<String> displayedRooms = new HashSet<>();
        displayedRooms.add(currentRoomId);
        displayedRooms.addAll(levelManager.getRoomNeighbors(currentRoomId));

        int minRow = currentPosition.row();
        int maxRow = currentPosition.row();
        int minColumn = currentPosition.column();
        int maxColumn = currentPosition.column();
        Set<String> adjacentRooms = new HashSet<>();
        for (String roomId : displayedRooms) {
            RoomPosition position = layout.findRoom(roomId).orElse(null);
            if (position == null || Math.abs(position.row() - currentPosition.row()) > 1
                    || Math.abs(position.column() - currentPosition.column()) > 1) {
                continue;
            }
            adjacentRooms.add(roomId);
            minRow = Math.min(minRow, position.row());
            maxRow = Math.max(maxRow, position.row());
            minColumn = Math.min(minColumn, position.column());
            maxColumn = Math.max(maxColumn, position.column());
        }

        int rowSpan = maxRow - minRow + 1;
        int columnSpan = maxColumn - minColumn + 1;
        int panelWidth = columnSpan * COMPACT_MAP_CELL_WIDTH + (columnSpan - 1) * COMPACT_MAP_GAP
                + COMPACT_MAP_PADDING * 2;
        int panelHeight = rowSpan * COMPACT_MAP_CELL_HEIGHT + (rowSpan - 1) * COMPACT_MAP_GAP
                + COMPACT_MAP_PADDING * 2;
        int roomRight = GameConfig.ROOM_OFFSET_X + GameConfig.ROOM_WIDTH;
        int roomBottom = GameConfig.HUD_HEIGHT + GameConfig.ROOM_OFFSET_Y + GameConfig.ROOM_HEIGHT;
        int originX = roomRight - panelWidth;
        int originY = roomBottom - panelHeight;

        g.setColor(new Color(12, 16, 24, 205));
        g.fillRect(originX, originY, panelWidth, panelHeight);
        g.setColor(new Color(235, 226, 178, 205));
        g.drawRect(originX, originY, panelWidth, panelHeight);

        Map<String, Point> centers = new HashMap<>();
        for (String roomId : adjacentRooms) {
            RoomPosition position = layout.findRoom(roomId).orElse(null);
            if (position == null) {
                continue;
            }
            int x = originX + COMPACT_MAP_PADDING
                    + (position.column() - minColumn) * (COMPACT_MAP_CELL_WIDTH + COMPACT_MAP_GAP);
            int y = originY + COMPACT_MAP_PADDING
                    + (position.row() - minRow) * (COMPACT_MAP_CELL_HEIGHT + COMPACT_MAP_GAP);
            centers.put(roomId, new Point(x + COMPACT_MAP_CELL_WIDTH / 2, y + COMPACT_MAP_CELL_HEIGHT / 2));
        }

        Point currentCenter = centers.get(currentRoomId);
        if (currentCenter != null) {
            g.setColor(new Color(204, 190, 116));
            g.setStroke(new BasicStroke(2));
            for (String neighborId : levelManager.getRoomNeighbors(currentRoomId)) {
                Point neighborCenter = centers.get(neighborId);
                if (neighborCenter != null) {
                    g.drawLine(currentCenter.x, currentCenter.y, neighborCenter.x, neighborCenter.y);
                }
            }
            g.setStroke(new BasicStroke(1));
        }

        Set<String> visitedRooms = model.getVisitedRooms();
        for (String roomId : adjacentRooms) {
            RoomPosition position = layout.findRoom(roomId).orElse(null);
            if (position == null) {
                continue;
            }
            int x = originX + COMPACT_MAP_PADDING
                    + (position.column() - minColumn) * (COMPACT_MAP_CELL_WIDTH + COMPACT_MAP_GAP);
            int y = originY + COMPACT_MAP_PADDING
                    + (position.row() - minRow) * (COMPACT_MAP_CELL_HEIGHT + COMPACT_MAP_GAP);
            if (visitedRooms.contains(roomId)) {
                drawVisitedMinimapRoom(g, roomId, x, y, COMPACT_MAP_CELL_WIDTH, COMPACT_MAP_CELL_HEIGHT);
            } else {
                drawRevealedMinimapRoom(g, x, y, COMPACT_MAP_CELL_WIDTH, COMPACT_MAP_CELL_HEIGHT);
            }
            g.setColor(roomId.equals(currentRoomId) ? RetroPalette.GOLD : new Color(225, 225, 210));
            g.drawRect(x, y, COMPACT_MAP_CELL_WIDTH - 1, COMPACT_MAP_CELL_HEIGHT - 1);
        }

        if (currentCenter != null && (model.getTitleClockMs() / MINIMAP_BLINK_INTERVAL_MS) % 2L == 0L) {
            drawCurrentRoomTriangle(g, currentCenter.x, currentCenter.y,
                    COMPACT_MAP_CELL_WIDTH, COMPACT_MAP_CELL_HEIGHT);
        }
    }

    private void drawMinimapConnections(Graphics2D g, jzelda.levels.LevelManager levelManager,
            Set<String> revealedRooms, Map<String, Point> centers) {
        Set<String> drawnConnections = new HashSet<>();
        g.setStroke(new BasicStroke(3));
        g.setColor(new Color(204, 190, 116));
        for (String roomId : revealedRooms) {
            Point source = centers.get(roomId);
            if (source == null) {
                continue;
            }
            for (String neighborId : levelManager.getRoomNeighbors(roomId)) {
                if (!revealedRooms.contains(neighborId)) {
                    continue;
                }
                String connectionId = roomId.compareTo(neighborId) < 0
                        ? roomId + "|" + neighborId : neighborId + "|" + roomId;
                if (!drawnConnections.add(connectionId)) {
                    continue;
                }
                Point target = centers.get(neighborId);
                if (target != null) {
                    g.drawLine(source.x, source.y, target.x, target.y);
                }
            }
        }
        g.setStroke(new BasicStroke(1));
    }

    private void drawVisitedMinimapRoom(Graphics2D g, String roomId, int x, int y, int width, int height) {
        String spriteName = model.getRoomSpriteName(roomId);
        BufferedImage thumbnail = resources.getMinimapThumbnail(spriteName, width, height);
        if (thumbnail == null && !roomId.equals(spriteName)) {
            thumbnail = resources.getMinimapThumbnail(roomId, width, height);
        }
        if (thumbnail == null) {
            g.setColor(new Color(72, 55, 55));
            g.fillRect(x, y, width, height);
            drawCenteredMinimapSymbol(g, "!", x, y, width, height);
            return;
        }
        int imageX = x + (width - thumbnail.getWidth()) / 2;
        int imageY = y + (height - thumbnail.getHeight()) / 2;
        g.drawImage(thumbnail, imageX, imageY, null);
    }

    private void drawRevealedMinimapRoom(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(new Color(54, 62, 72));
        g.fillRect(x, y, width, height);
        drawCenteredMinimapSymbol(g, "?", x, y, width, height);
    }

    private void drawCenteredMinimapSymbol(Graphics2D g, String symbol, int x, int y, int width, int height) {
        Font previousFont = g.getFont();
        g.setFont(pixelFont.deriveFont(Font.BOLD, Math.max(14F, height * 0.52F)));
        FontMetrics metrics = g.getFontMetrics();
        int textX = x + (width - metrics.stringWidth(symbol)) / 2;
        int textY = y + (height - metrics.getHeight()) / 2 + metrics.getAscent();
        g.setColor(RetroPalette.TEXT);
        g.drawString(symbol, textX, textY);
        g.setFont(previousFont);
    }

    private void drawCurrentRoomTriangle(Graphics2D g, int centerX, int centerY, int cellWidth, int cellHeight) {
        int radius = Math.max(5, Math.min(cellWidth, cellHeight) / 5);
        Polygon triangle = new Polygon(
                new int[] { centerX, centerX - radius, centerX + radius },
                new int[] { centerY - radius, centerY + radius, centerY + radius }, 3);
        g.setColor(new Color(20, 20, 20, 210));
        g.setStroke(new BasicStroke(3));
        g.drawPolygon(triangle);
        g.setColor(RetroPalette.GOLD);
        g.fillPolygon(triangle);
        g.setStroke(new BasicStroke(1));
    }
}
