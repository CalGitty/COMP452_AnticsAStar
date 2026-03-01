package Orchestration;

import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import Utility.AssetPathResolver;

// AudioManager drives music and builds reusable pools for SFX clips.
public class AudioManager
{
    private Clip musicClip;
    private final Map<String, Clip[]> sfxPools = new HashMap<>();
    private final Map<String, Integer> sfxPoolIndices = new HashMap<>();

    // Loop background music continuously by loading the named file from `assets/music`.
    public void loopMusic(String filename)
    {
        Path path = getAssetPath(Path.of("assets", "music", filename));
        if (path == null)
        {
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

    // Play a single music track once from the start (used for win/lose cues).
    public void playMusicOnce(String filename)
    {
        Path path = getAssetPath(Path.of("assets", "music", filename));
        if (path == null)
        {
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
            // Ignore audio failures. Allow game to proceed.
        }
    }

    // Build a pool of SFX clips up-front to avoid runtime IO; this mirrors the AssetManager habit of caching assets after the first load.
    public void initializeSfxPool(String[] filenames, int poolSize)
    {
        clearSfxPools();
        if (filenames == null || filenames.length == 0)
        {
            return;
        }

        int size = Math.max(1, poolSize);
        for (String filename : filenames)
        {
            if (filename == null || filename.isBlank())
            {
                continue;
            }

            Path path = getAssetPath(Path.of("assets", "sfx", filename));
            if (path == null)
            {
                continue;
            }

            try
            {
                Clip[] pool = buildSfxPool(path.toFile(), size);
                if (pool.length > 0)
                {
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
    public Clip getNextSfxClip(String filename)
    {
        if (filename == null)
        {
            return null;
        }

        Clip[] pool = sfxPools.get(filename);
        if (pool == null || pool.length == 0)
        {
            return null;
        }
        // Loop over the pool for a given SFX filename starting from the last index.
        int startIndex = sfxPoolIndices.getOrDefault(filename, 0);
        for (int i = 0; i < pool.length; i++)
        {
            int idx = (startIndex + i) % pool.length;
            Clip clip = pool[idx];

            // Check each clip and return the first one not playing.
            if (clip != null && !clip.isRunning())
            {
                // Set next index to try.
                sfxPoolIndices.put(filename, (idx + 1) % pool.length);
                return clip;
            }
        }

        Clip clip = pool[startIndex % pool.length];
        // Set the next index to prevent stalling on the next call.
        sfxPoolIndices.put(filename, (startIndex + 1) % pool.length);
        return clip;
    }

    // Stop and release the current music clip to swap tracks.
    public void stopMusic()
    {
        if (musicClip != null)
        {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
        }
    }

    // Load a Clip instance from file once so it can be cloned for pools.
    private Clip loadClip(File file) throws Exception
    {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file))
        {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        }
    }

    // Build a pool of cloned clips from decoded audio data so each playback can start independently.
    // Avoids resolving paths and instantiation during gameplay.
    private Clip[] buildSfxPool(File file, int poolSize) throws Exception
    {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file))
        {
            AudioFormat format = stream.getFormat();
            byte[] audioBytes = stream.readAllBytes();
            if (audioBytes.length == 0)
            {
                return new Clip[0];
            }

            // Initialize the pool clone and add.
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

    // Close and clear any existing SFX pools before reinitializing or exiting.
    private void clearSfxPools()
    {
        for (Clip[] pool : sfxPools.values())
        {
            if (pool == null)
            {
                continue;
            }
            for (Clip clip : pool)
            {
                // Safely reset each clip if valid.
                if (clip == null)
                {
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
        // Clean up.
        sfxPools.clear();
        sfxPoolIndices.clear();
    }

    // Resolve an asset path relative to the working directory or its parent.
    private Path getAssetPath(Path relative)
    {
        if (relative == null)
        {
            return null;
        }

        return AssetPathResolver.resolve(relative);
    }
}
