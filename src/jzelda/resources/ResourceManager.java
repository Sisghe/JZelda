package jzelda.resources;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import jzelda.levels.DoorVisualState;

/** Carica le risorse una sola volta e conserva anche le miniature della minimappa. */
public final class ResourceManager {
    private static final ResourceManager INSTANCE = new ResourceManager(Paths.get("resources"));
    private final Path root;
    private final Map<String, Image> spriteCache = new HashMap<>();
    private final Map<String, BufferedImage> roomBackgroundCache = new HashMap<>();
    private final Map<String, BufferedImage> minimapThumbnailCache = new HashMap<>();
    private final Set<String> missingRoomSprites = new HashSet<>();
    private static final Pattern ROOM_SPRITE_NAME_PATTERN = Pattern.compile(
            "^level1_r\\d+_c\\d+(?:_open(?:_(?:up|right|down|left))*)?$");
    private static final Pattern PLAYER_FALLBACK_PATTERN = Pattern.compile("^player_(up|down|left|right)_(.+)$");

    private ResourceManager(Path root) {
        this.root = root;
    }

    /**
     * Restituisce l’unica istanza creata dalla classe, condividendo le cache fra tutti i componenti.
     * @return l’unica istanza creata dalla classe, condividendo le cache fra tutti i componenti
     */
    public static ResourceManager getInstance() {
        return INSTANCE;
    }

    /**
     * Cerca l’immagine per chiave logica nella cache; al primo accesso carica il PNG oppure il ripiego direzionale.
     *
     * @param key chiave logica del dato richiesto
     * @return cerca l’immagine per chiave logica nella cache; al primo accesso carica il PNG oppure il ripiego direzionale
     */
    public Image getSprite(String key) {
        return spriteCache.computeIfAbsent(key, this::loadSpriteOrFallback);
    }

    /** Le chiavi logiche restano stabili anche quando i PNG vengono riordinati. */
    private Path spritePath(String key) {
        String folder = "";
        if (key.startsWith("player_")) {
            folder = "player/";
        } else if (key.startsWith("item_")) {
            folder = "items/";
        } else if (key.startsWith("fire_")) {
            folder = "effects/";
        } else if (key.equals("NPC_shop")) {
            folder = "characters/";
        } else if (key.matches("x[123]")) {
            folder = "ui/";
        }
        return root.resolve("images").resolve(folder + key + ".png");
    }

    /**
     * Gli overlay sono opzionali: gli sfondi dinamici restano la rappresentazione principale.
     *
     * @param roomId identificativo della stanza
     * @param visualId identificativo grafico della porta
     * @param state fase logica o visiva corrente
     * @param openingFrame fotogramma 0, 1 o 2 dell’apertura
     * @return gli overlay sono opzionali: gli sfondi dinamici restano la rappresentazione principale
     */
    public Image getDoorSprite(String roomId, String visualId, DoorVisualState state, int openingFrame) {
        if (roomId == null || visualId == null || state == null) {
            return null;
        }
        String suffix = state == DoorVisualState.OPENING
                ? "opening_" + Math.max(0, Math.min(2, openingFrame))
                : state.name().toLowerCase(Locale.ROOT);
        String key = roomId + "__door_" + visualId + "__" + suffix;
        return spriteCache.computeIfAbsent("door/" + key, ignored -> {
            Path folder = root.resolve("images/rooms/level1/doors");
            Image image = loadImageOrNull(folder.resolve(key + ".png"));
            if (image == null && state == DoorVisualState.OPENING) {
                image = loadImageOrNull(folder.resolve(roomId + "__door_" + visualId + "__closed.png"));
            }
            return image == null ? new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB) : image;
        });
    }

    /**
     * Carica lo sfondo base della stanza e segnala esplicitamente un errore se manca.
     *
     * @param roomId identificativo della stanza
     * @return carica lo sfondo base della stanza e segnala esplicitamente un errore se manca
     * @throws IllegalStateException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public BufferedImage loadLevelBackground(String roomId) {
        BufferedImage image = loadRoomSprite(roomId);
        if (image == null) {
            throw new IllegalStateException("Sfondo della stanza mancante: " + roomId);
        }
        return image;
    }

    /**
     * Carica mappe e proprietà dalla sola cartella usata dal dungeon attuale.
     *
     * @param roomId identificativo della stanza
     * @return carica mappe e proprietà dalla sola cartella usata dal dungeon attuale
     * @throws IllegalStateException se i dati non rispettano il contratto o l’operazione delegata non riesce
     */
    public List<String> loadMapLinesForRoom(String roomId) {
        String normalized = normalizeRoomId(roomId);
        Path file = root.resolve("maps").resolve(normalized + ".map");
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                    .filter(line -> !line.startsWith(";")).collect(Collectors.toList());
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile leggere la mappa " + file, ex);
        }
    }

    /**
     * Normalizza l’identificativo della stanza e legge il relativo file properties nella cartella delle mappe.
     *
     * @param roomId identificativo della stanza
     * @return normalizza l’identificativo della stanza e legge il relativo file properties nella cartella delle mappe
     */
    public Properties loadLevelPropertiesForRoom(String roomId) {
        return loadProperties(root.resolve("maps").resolve(normalizeRoomId(roomId) + ".properties"));
    }

    /**
     * Legge la configurazione della griglia dell’unico dungeon level1.
     * @return legge la configurazione della griglia dell’unico dungeon level1
     */
    public Properties loadDungeonProperties() {
        return loadProperties(root.resolve("maps/level1/dungeon.properties"));
    }

    private Properties loadProperties(Path file) {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties properties = new Properties();
            properties.load(reader);
            return properties;
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile leggere le proprietà " + file, ex);
        }
    }

    private String normalizeRoomId(String roomId) {
        String normalized = roomId == null ? "" : roomId.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("^level1_r\\d+_c\\d+$")) {
            throw new IllegalArgumentException("Identificativo stanza non valido: " + roomId);
        }
        return normalized;
    }

    /**
     * Conserva gli sprite originali e ricorda anche le varianti mancanti.
     *
     * @param spriteName nome logico dello sprite di stanza
     * @return conserva gli sprite originali e ricorda anche le varianti mancanti
     */
    public BufferedImage loadRoomSprite(String spriteName) {
        if (spriteName == null || spriteName.trim().isEmpty()) {
            return null;
        }
        String normalized = spriteName.trim().toLowerCase(Locale.ROOT);
        if (missingRoomSprites.contains(normalized)) {
            return null;
        }
        BufferedImage cached = roomBackgroundCache.get(normalized);
        if (cached != null) {
            return cached;
        }

        Path file = resolveRoomSpritePath(normalized);
        if (file == null || !Files.exists(file)) {
            missingRoomSprites.add(normalized);
            return null;
        }
        try {
            BufferedImage loaded = ImageIO.read(file.toFile());
            if (loaded == null) {
                missingRoomSprites.add(normalized);
                return null;
            }
            roomBackgroundCache.put(normalized, loaded);
            return loaded;
        } catch (IOException ex) {
            missingRoomSprites.add(normalized);
            System.err.println("Impossibile caricare lo sprite della stanza " + file + ": " + ex.getMessage());
            return null;
        }
    }

    /**
     * Restituisce una miniatura in cache mantenendo le proporzioni e i pixel dello sprite.
     *
     * @param spriteName nome logico dello sprite di stanza
     * @param maxWidth larghezza massima consentita alla miniatura
     * @param maxHeight altezza massima consentita alla miniatura
     * @return una miniatura in cache mantenendo le proporzioni e i pixel dello sprite
     */
    public BufferedImage getMinimapThumbnail(String spriteName, int maxWidth, int maxHeight) {
        if (spriteName == null || spriteName.trim().isEmpty() || maxWidth <= 0 || maxHeight <= 0) {
            return null;
        }
        String normalized = spriteName.trim().toLowerCase(Locale.ROOT);
        String cacheKey = normalized + "@" + maxWidth + "x" + maxHeight;
        BufferedImage cached = minimapThumbnailCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        BufferedImage source = loadRoomSprite(normalized);
        if (source == null) {
            return null;
        }
        double scale = Math.min(maxWidth / (double) source.getWidth(), maxHeight / (double) source.getHeight());
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        BufferedImage thumbnail = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = thumbnail.createGraphics();
        graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.drawImage(source, 0, 0, width, height, null);
        graphics.dispose();
        minimapThumbnailCache.put(cacheKey, thumbnail);
        return thumbnail;
    }


    private Path resolveRoomSpritePath(String name) {
        return ROOM_SPRITE_NAME_PATTERN.matcher(name).matches()
                ? root.resolve("images/rooms/level1").resolve(name + ".png") : null;
    }

    private Image loadSpriteOrFallback(String key) {
        Image image = loadImageOrNull(spritePath(key));
        if (image != null) {
            return image;
        }
        Image fallback = loadPlayerDirectionalFallback(key);
        if (fallback != null) {
            return fallback;
        }
        System.err.println("Sprite mancante: " + spritePath(key));
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    }

    private Image loadPlayerDirectionalFallback(String key) {
        Matcher matcher = PLAYER_FALLBACK_PATTERN.matcher(key);
        if (!matcher.matches()) {
            return null;
        }

        String direction = matcher.group(1);
        String animation = matcher.group(2);
        String frame = isNumericFrame(animation) ? animation : "0";
        boolean hasMovementFrame = isMovementFrame(animation);

        if (animation.startsWith("attack_") || animation.startsWith("shield_")) {
            frame = "0";
            hasMovementFrame = false;
        }

        String[] fallbackDirectionOrder = directionOrderFor(direction);
        for (String fallbackDirection : fallbackDirectionOrder) {
            Path fallback = spritePath("player_" + fallbackDirection + "_" + animation);
            Image fallbackImage = loadImageOrNull(fallback);
            if (fallbackImage != null) {
                return fallbackImage;
            }

            Path fallbackZero = spritePath("player_" + fallbackDirection + "_" + frame);
            fallbackImage = loadImageOrNull(fallbackZero);
            if (fallbackImage != null) {
                return fallbackImage;
            }

            if (hasMovementFrame && !"0".equals(frame)) {
                Path fallbackStatic = spritePath("player_" + fallbackDirection + "_0");
                fallbackImage = loadImageOrNull(fallbackStatic);
                if (fallbackImage != null) {
                    return fallbackImage;
                }
            }
        }
        return null;
    }

    private boolean isNumericFrame(String animation) {
        return animation != null && animation.length() == 1 && animation.charAt(0) >= '0' && animation.charAt(0) <= '9';
    }

    private boolean isMovementFrame(String animation) {
        return "0".equals(animation) || "1".equals(animation);
    }

    private String[] directionOrderFor(String direction) {
        if ("down".equals(direction)) {
            return new String[] { "down", "up", "left", "right" };
        }
        return new String[] { direction, "down", "up", "left", "right" };
    }


    private Image loadImageOrNull(Path path) {
        if (!Files.isRegularFile(path)) {
            return null;
        }
        try {
            return ImageIO.read(path.toFile());
        } catch (IOException ex) {
            System.err.println("Impossibile leggere l'immagine " + path + ": " + ex.getMessage());
            return null;
        }
    }
}
