package Orchestration;

import javax.sound.sampled.Clip;

// AudioAssistant provides SFX playback.
public final class AudioAssistant
{
    private AudioAssistant()
    {
    }

    // Play a one-shot SFX clip if available and not already running.
    public static void playSfx(Clip clip)
    {
        // Check if clip is valid exit on null.
        if (clip == null)
        {
            return;
        }
        try
        {
            // Check clips not running.
            if (clip.isRunning())
            {
                return;
            }
            // Ensure the clip plays from the start and play.
            clip.setFramePosition(0);
            clip.start();
        }
        catch (Exception ex)
        {
            // Ignore audio failures to keep gameplay running.
        }
    }
}
