package Orchestration;

import javax.sound.sampled.Clip;

// AudioAssistant provides lightweight helpers for SFX playback.
// It keeps AudioManager calls consistent across game systems.
public final class AudioAssistant
{
    // Construct the audio assistant.
    private AudioAssistant()
    {
    }

    // Play a one-shot SFX clip if available and not already running.
    public static void playSfx(Clip clip)
    {
        // Check to see if clip == null.
        if (clip == null)
        {
            // Outcome: handle when clip == null is true.
            return;
        }
        try
        {
            // Check to see if clip.isRunning().
            if (clip.isRunning())
            {
                // Outcome: handle when clip.isRunning() is true.
                return;
            }
            clip.setFramePosition(0);
            clip.start();
        }
        catch (Exception ex)
        {
            // Ignore audio failures to keep gameplay running.
        }
    }
}
