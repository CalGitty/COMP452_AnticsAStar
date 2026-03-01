package Orchestration;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import Data.Vector2;
import Entity.Agent;

// AgentRenderer draws agents using sprite frames when available.
// It is called by world renderers to keep sprite sizing consistent.
public class AgentRenderer
{
    private final int defaultSpriteSize;

    // Construct the renderer with a fallback sprite size.
    public AgentRenderer(int defaultSpriteSize)
    {
        this.defaultSpriteSize = defaultSpriteSize;
    }

    // Draw one Agent using animation frames when available.
    public void drawAgent(Graphics2D graphics, Agent agent, BufferedImage[] frames, int frameIndex, int renderSize)
    {
        if (graphics == null || agent == null)
            {
                return;
            }
        Vector2 pos = agent.getKinematic().state.position;
        if (frames != null && frames.length > 0)
            {
                BufferedImage frame = frames[frameIndex % frames.length];
                int size = renderSize > 0 ? renderSize : defaultSpriteSize;
                int x = (int) Math.round(pos.x - size / 2.0);
                int y = (int) Math.round(pos.y - size / 2.0);
                graphics.drawImage(frame, x, y, size, size, null);
                return;
            }
        int r = (int) GameConfig.AGENT_RADIUS;
        int x = (int) Math.round(pos.x - r);
        int y = (int) Math.round(pos.y - r);
        graphics.fillOval(x, y, r * 2, r * 2);
    }
}


