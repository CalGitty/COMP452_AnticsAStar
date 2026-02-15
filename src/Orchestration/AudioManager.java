package Orchestration;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

// AudioManager loads background music and SFX from local path.
// Uses java.nio.file to build paths and open streams safely.
// AudioManager is created by the orchestration layer during startup.
public class AudioManager
{
    private Clip musicClip;
    private final Map<String, Clip[]> sfxPools = new HashMap<>();
    private final Map<String, Integer> sfxPoolIndices = new HashMap<>();

    // Loop background music continuously.
    // Stops any existing music clip before starting a new one.
    public void loopMusic(String filename)
    {
        Path path = getAssetPath(Path.of("assets", "music", filename));
        // Check to see if path == null.
        if (path == null)
            {
            // Outcome: handle when path == null is true.
                return;
            }
        stopMusic();
        try
        {
            musicClip = loadClip(path.toFile());
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
        catch (Exception ex)
        {
            // Ignore audio failures to keep gameplay running.
        }
    }

    // Play a single music track once from the start.
    // Stops any existing music clip before starting a new one.
    public void playMusicOnce(String filename)
    {
        Path path = getAssetPath(Path.of("assets", "music", filename));
        // Check to see if path == null.
        if (path == null)
                {
            // Outcome: handle when path == null is true.
                    return;
                }
        stopMusic();
        try
        {
            musicClip = loadClip(path.toFile());
            musicClip.start();
        }
        catch (Exception ex)
        {
            // Ignore audio failures.Allow game to proceed.
        }
    }

    // Build a pool of SFX clips up-front to avoid runtime IO.
    // Each filename gets a small ring buffer of decoded clips.
    public void initializeSfxPool(String[] filenames, int poolSize)
    {
        clearSfxPools();
        // Check to see if filenames == null || filenames.length == 0.
        if (filenames == null || filenames.length == 0)
        {
            // Outcome: handle when filenames == null || filenames.length == 0 is true.
            return;
        }

        int size = Math.max(1, poolSize);
        for (String filename : filenames)
        {
            // Check to see if filename == null || filename.isBlank().
            if (filename == null || filename.isBlank())
            {
                // Outcome: handle when filename == null || filename.isBlank() is true.
                continue;
            }

            Path path = getAssetPath(Path.of("assets", "sfx", filename));
            // Check to see if path == null.
            if (path == null)
            {
                // Outcome: handle when path == null is true.
                continue;
            }

            try
            {
                Clip[] pool = buildSfxPool(path.toFile(), size);
                // Check to see if pool.length > 0.
                if (pool.length > 0)
                {
                    // Outcome: handle when pool.length > 0 is true.
                    sfxPools.put(filename, pool);
                    sfxPoolIndices.put(filename, 0);
                }
            }
            catch (Exception ex)
            {
                // Ignore audio failures to keep gameplay running.
            }
        }
    }

    // Fetch the next available SFX clip from the pool (if any).
    // Prefers an idle clip but will still return one if all are running.
    public Clip getNextSfxClip(String filename)
    {
        // Check to see if filename == null.
        if (filename == null)
        {
            // Outcome: handle when filename == null is true.
            return null;
        }

        Clip[] pool = sfxPools.get(filename);
        // Check to see if pool == null || pool.length == 0.
        if (pool == null || pool.length == 0)
        {
            // Outcome: handle when pool == null || pool.length == 0 is true.
            return null;
        }

        int startIndex = sfxPoolIndices.getOrDefault(filename, 0);
        for (int i = 0; i < pool.length; i++)
        {
            int idx = (startIndex + i) % pool.length;
            Clip clip = pool[idx];
            // Check to see if clip != null && !clip.isRunning().
            if (clip != null && !clip.isRunning())
            {
                // Outcome: handle when clip != null && !clip.isRunning() is true.
                sfxPoolIndices.put(filename, (idx + 1) % pool.length);
                return clip;
            }
        }

        Clip clip = pool[startIndex % pool.length];
        sfxPoolIndices.put(filename, (startIndex + 1) % pool.length);
        return clip;
    }

    // Stop and release the current music clip.
    public void stopMusic()
    {
        // Check to see if musicClip != null.
        if (musicClip != null)
        {
            // Outcome: handle when musicClip != null is true.
            musicClip.stop();
            musicClip.close();
            musicClip = null;
        }
    }

    // Load a Clip instance from file.
    // Decodes the audio data into a Clip for playback.
    private Clip loadClip(File file) throws Exception
    {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file))
        {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        }
    }

    // Build a pool of clips by cloning the decoded audio data.
    // This avoids repeated disk IO during gameplay.
    private Clip[] buildSfxPool(File file, int poolSize) throws Exception
    {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file))
        {
            AudioFormat format = stream.getFormat();
            byte[] audioBytes = stream.readAllBytes();
            // Check to see if audioBytes.length == 0.
            if (audioBytes.length == 0)
            {
                // Outcome: handle when audioBytes.length == 0 is true.
                return new Clip[0];
            }

            Clip[] pool = new Clip[poolSize];
            for (int i = 0; i < poolSize; i++)
            {
                Clip clip = AudioSystem.getClip();
                clip.open(format, audioBytes, 0, audioBytes.length);
                pool[i] = clip;
            }
            return pool;
        }
    }

    // Close and clear any existing SFX pools.
    private void clearSfxPools()
    {
        for (Clip[] pool : sfxPools.values())
        {
            // Check to see if pool == null.
            if (pool == null)
            {
                // Outcome: handle when pool == null is true.
                continue;
            }
            for (Clip clip : pool)
            {
                // Check to see if clip == null.
                if (clip == null)
                {
                    // Outcome: handle when clip == null is true.
                    continue;
                }
                try
                {
                    clip.stop();
                    clip.close();
                }
                catch (Exception ex)
                {
                    // Ignore cleanup failures.
                }
            }
        }
        sfxPools.clear();
        sfxPoolIndices.clear();
    }

    // Get asset path - relative to the working directory or parent.
    // The relative path is checked against the current working directory first.
    private Path getAssetPath(Path relative)
    {
        // Check to see if relative == null.
        if (relative == null)
            {
            // Outcome: handle when relative == null is true.
                return null;
            }

        Path cwd = Path.of(System.getProperty("user.dir"));
        Path direct = cwd.resolve(relative);
            // Check to see if Files.exists(direct).
            if (Files.exists(direct))
            {
                // Outcome: handle when Files.exists(direct) is true.
                return direct;
            }
      
        Path parent = cwd.getParent();
       
        // Check to see if parent != null.
        if (parent != null)
            {
            // Outcome: handle when parent != null is true.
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
