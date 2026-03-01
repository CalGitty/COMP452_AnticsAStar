package Orchestration;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;
import Utility.AssetPathResolver;

// AssetManager loads sprites and background images from local path.
// Uses java.nio.file to resolve paths and open streams safely.
// AssetManager is called by runtime entry points during startup asset loading.
public class AssetManager
{
    // Static paths are reused across calls and avoid repeated path building.
    // Path.of builds platform-safe paths relative to the working directory.
    private static final Path BACKGROUND_PATH = Path.of("assets", "backgrounds", "background_gameplay.png");
    private static final Path SPRITES_DIR = Path.of("assets", "sprites");

    // resolve() builds child paths relative to the sprites directory.
    private static final Path PLAYER_SPRITE_PATH = SPRITES_DIR.resolve("player.png");
    private static final Path COLLECTABLE_SPRITE_PATH = SPRITES_DIR.resolve("collectable.png");

    // Load player animation frames `player0.png..playerN.png` scaled to render size.
    public BufferedImage[] loadPlayerFrames(int frameCount, int renderSize)
    {
        BufferedImage[] frames = new BufferedImage[frameCount];
        for (int i = 0; i < frameCount; i++)
        {
            Path path = getAssetPath(SPRITES_DIR.resolve("player" + i + ".png"));
            try (InputStream is = path != null ? Files.newInputStream(path) : null)
            {
                if (is != null)
                {
                    BufferedImage raw = ImageIO.read(is);
                    if (raw != null)
                    {
                        if (renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize))
                        {
                            frames[i] = AssetAssistant.scaleImageTo(raw, renderSize, renderSize);
                        }
                        else
                        {
                            frames[i] = raw;
                        }
                        continue;
                    }
                }
            }
            catch (IOException ex)
            {
                // Fall through to a general drawn placeholder on IO exception only.
            }

            frames[i] = AssetAssistant.createPlaceholderFrame(i, GameConfig.AGENT_RADIUS);
        }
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
                if (is != null)
                {
                    BufferedImage raw = ImageIO.read(is);
                    if (raw != null)
                    {
                        frames[i] = AssetAssistant.scaleImage(raw, scale);
                        continue;
                    }
                }
            }
            catch (IOException ex)
            {
                // Fall through to a general drawn placeholder on IO exception only.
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

    // Loads a sprite and then optionally scale to the render size.
    private BufferedImage loadSprite(Path relativePath, int renderSize)
    {
        // Try to get a valid path and open an input stream. Ensure resource closed.
        Path path = getAssetPath(relativePath);
        try (InputStream is = path != null ? Files.newInputStream(path) : null)
        {
            if (is != null)
            {
                // Decode the image bytes into a BufferedImage.
                BufferedImage raw = ImageIO.read(is);

                if (raw == null)
                {
                    return null;
                }
                // If the sprite size does not match the render size, scale it.
                if (renderSize > 0 && (raw.getWidth() != renderSize || raw.getHeight() != renderSize))
                {
                    return AssetAssistant.scaleImageTo(raw, renderSize, renderSize);
                }
                return raw;
            }
        }
        catch (IOException ex)
        {
            // Ignore and fall back to simple shapes on IO exception only.
        }
        return null;
    }

    // Get an assets path relative to the working directory or its parent on the current machine.
    // The relative path is checked against the current working directory first.
    private Path getAssetPath(Path relative)
    {
        if (relative == null)
        {
            return null;
        }

        return AssetPathResolver.resolve(relative);
    }
}
