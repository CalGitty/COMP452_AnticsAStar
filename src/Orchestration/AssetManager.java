package Orchestration;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;


// AssetManager loads sprites and background images from local path.
// Uses java.nio.file to build paths and open streams safely.
// AssetManager is called by WorldPanel during startup asset loading.
public class AssetManager
{
    // Static paths are reused across calls and avoid repeated path building.
    // Path.of builds platform-safe paths relative to the working directory.
    private static final Path BACKGROUND_PATH = Path.of("assets", "backgrounds", "background_gameplay.png");
    private static final Path SPRITES_DIR = Path.of("assets", "sprites");

    // Path API builds child paths relative to the sprites directory.
    private static final Path PLAYER_SPRITE_PATH = SPRITES_DIR.resolve("player.png");
    private static final Path COLLECTABLE_SPRITE_PATH = SPRITES_DIR.resolve("collectable.png");

    // Load player animation frames player0.png..playerN.png scaled to render size.
    public BufferedImage[] loadPlayerFrames(int frameCount, int renderSize)
    {
        BufferedImage[] frames = new BufferedImage[frameCount];
        for (int i = 0; i < frameCount; i++)
            {
                Path path = getAssetPath(SPRITES_DIR.resolve("player" + i + ".png"));

                // Open IO stream using the selected path - This expects local files on current machine,
                try (InputStream is = path != null ? Files.newInputStream(path) : null)
                {
                    // Check to see if is != null.
                    if (is != null)
                        {
                        // Outcome: handle when is != null is true.
                            BufferedImage raw = ImageIO.read(is);
                            // Check to see if raw != null.
                            if (raw != null)
                                {
                                // Outcome: handle when raw != null is true.
                                    // Check to see if renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize).
                                    if (renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize))
                                        {
                                        // Outcome: handle when renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize) is true.
                                            frames[i] = AssetAssistant.scaleImageTo(raw, renderSize, renderSize);
                                        }
                                    // Check for the backup condition.
                                    else
                                        {
                                        // Outcome: handle when previous conditions are false.
                                            frames[i] = raw;
                                        }
                                    continue;
                                }
                        }
                }
                catch (IOException ex)
                {
                    // Fall through to a general drawn placeholder on IO Exception only.
                }

                // Set placeholders when the image not found.
                frames[i] = AssetAssistant.createPlaceholderFrame(i, GameConfig.AGENT_RADIUS);
            }
            // Return the array of sprite images.
        return frames;
    }

    // Load player animation frames using a uniform scale factor.
    public BufferedImage[] loadPlayerFramesScaled(int frameCount, double scale)
    {
        BufferedImage[] frames = new BufferedImage[frameCount];
        for (int i = 0; i < frameCount; i++)
            {
                Path path = getAssetPath(SPRITES_DIR.resolve("player" + i + ".png"));

                try (InputStream is = path != null ? Files.newInputStream(path) : null)
                {
                    // Check to see if is != null.
                    if (is != null)
                        {
                        // Outcome: handle when is != null is true.
                            BufferedImage raw = ImageIO.read(is);
                            // Check to see if raw != null.
                            if (raw != null)
                                {
                                // Outcome: handle when raw != null is true.
                                    frames[i] = AssetAssistant.scaleImage(raw, scale);
                                    continue;
                                }
                        }
                }
                catch (IOException ex)
                {
                    // Fall through to a general drawn placeholder on IO Exception only.
                }

                frames[i] = AssetAssistant.createPlaceholderFrame(i, GameConfig.AGENT_RADIUS);
            }
        return frames;
    }

    // Load the arena background image for the game.
    // Loaded once at start and displayed persistently in the panel.
    public BufferedImage loadBackgroundImage()
    {
        Path path = getAssetPath(BACKGROUND_PATH);

        // Open the image stream and decode the background if available.
        try (InputStream is = path != null ? Files.newInputStream(path) : null)
        {
            // Check that the input stream is valid before reading.
            if (is != null)
                {
                // Outcome: handle when is != null is true.
                    return ImageIO.read(is);
                }
        }
        catch (IOException ex)
        {
            // Ignore and use solid fill on IO exception only.
        }

        // Return null so the panel can default to a solid fill.
        return null;
    }

    // Load the player sprite with optional scaling.
    public BufferedImage loadPlayerSprite(int renderSize)
    {
        return loadSprite(PLAYER_SPRITE_PATH, renderSize);
    }

    // Load the collectable sprite with optional scaling.
    public BufferedImage loadCollectableSprite(int renderSize)
    {
        return loadSprite(COLLECTABLE_SPRITE_PATH, renderSize);
    }

    // High level loader that Loads a sprite and then optionally scale to the render size.
    private BufferedImage loadSprite(Path relativePath, int renderSize)
    {
        // Try to get a valid path and open an input stream. Ensure resource closed.
        Path path = getAssetPath(relativePath);
        try (InputStream is = path != null ? Files.newInputStream(path) : null)
            {
                // Check to see if is != null.
                if (is != null)
                {
                    // Outcome: handle when is != null is true.
                    // Decode the image bytes into a BufferedImage.
                    BufferedImage raw = ImageIO.read(is);

                    // Check to see if raw == null.
                    if (raw == null)
                        {
                        // Outcome: handle when raw == null is true.
                            return null;
                        }
                    // If the sprite size does not match the render size, scale it.
                    // Check to see if renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize).
                    if (renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize))
                        {
                        // Outcome: handle when renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize) is true.
                            return AssetAssistant.scaleImageTo(raw, renderSize, renderSize);
                        }

                    return raw;
                }
            }
        catch (IOException ex)
            {
                // Ignore and fall back to simple shapes on IO Exception only.
            }
        return null;
    }

    // Get an assets path relative to the working directory or its parent on the current machine.
    // The relative path is checked against the current working directory first.
    private Path getAssetPath(Path relative)
    {
        // Check to see if relative == null.
        if (relative == null)
            {
            // Outcome: handle when relative == null is true.
                return null;
            }
        // Identify the current working directory.
        Path cwd = Path.of(System.getProperty("user.dir"));

        // Build the relative path against the working directory.
        Path direct = cwd.resolve(relative);
        // Check to see if Files.exists(direct).
        if (Files.exists(direct))
            {
            // Outcome: handle when Files.exists(direct) is true.
                return direct;
            }

        // If not found, try the parent directory (useful when running from build dirs).
        Path parent = cwd.getParent();

        // If the file is not found in working directory move up to the parent.
        // Check to see if parent != null.
        if (parent != null)
        {
            // Outcome: handle when parent != null is true.
            // Check again for the file.
            Path parentPath = parent.resolve(relative);
            // Check to see if Files.exists(parentPath).
            if (Files.exists(parentPath))
                {
                // Outcome: handle when Files.exists(parentPath) is true.
                    return parentPath;
                }
        }
        return null;
    }
}
