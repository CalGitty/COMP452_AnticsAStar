package Orchestration;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import Runtime.GameState;

// OverlayRenderer draws optional overlays (debug text, powerup flash, start screen),
// providing focused methods for each overlay type.
public class OverlayRenderer
{
    private final Style uiStyle;
    private final Font titleFont;
    private final Font headerFont;
    private final Font bodyFont;
    private float gameOverAlpha = 0.0f;
    private float winAlpha = 0.0f;
    private static final float GAME_OVER_FADE_STEP = 6.0f;

    public OverlayRenderer(Style uiStyle)
    {
        Style resolved = uiStyle != null ? uiStyle : new Style();
        this.uiStyle = resolved;
        this.titleFont = new Font(resolved.fontName, Font.BOLD, resolved.fontSizeTitle);
        this.headerFont = new Font(resolved.fontName, Font.BOLD, resolved.fontSizeHeader);
        this.bodyFont = new Font(resolved.fontName, Font.PLAIN, resolved.fontSizeBody);
    }

    public OverlayRenderer()
    {
        this(new Style());
    }

    // Draw a generic instruction overlay with title + optional header + lines.
    public void drawInstructionOverlay(Graphics2D g2, int width, int height, String title, String header, String[] lines)
    {
        if (g2 == null)
            {
                return;
            }
        Color overlay = new Color(255, 255, 255, 178); // ~70% opacity

        g2.setColor(overlay);
        g2.fillRect(0, 0, width, height);
        g2.setColor(Color.BLACK);

        int x = uiStyle.instructX;
        int y = uiStyle.instructY;

        if (title != null && !title.isEmpty())
            {
                g2.setFont(titleFont);
                g2.drawString(title, x, y - uiStyle.line * 2);
            }
        if (header != null && !header.isEmpty())
            {
                g2.setFont(headerFont);
                g2.drawString(header, x, y - uiStyle.line);
            }

        if (lines == null)
            {
                return;
            }
        g2.setFont(bodyFont);
        int lineY = y;
        for (String line : lines)
            {
                if (line != null && !line.isEmpty())
                    {
                        g2.drawString(line, x, lineY);
                    }
                lineY += uiStyle.line;
            }
    }

    // Draw a row of sprites centered horizontally.
    public void drawSpriteRow(Graphics2D g2, java.awt.image.BufferedImage[] sprites, int centerY, int maxSize)
    {
        if (g2 == null || sprites == null || sprites.length == 0)
            {
                return;
            }
        int size = Math.max(8, maxSize);
        int count = sprites.length;
        int totalWidth = count * size + (count - 1) * size / 4;
        int startX = (GameConfig.WORLD_WIDTH - totalWidth) / 2;
        int y = centerY - size / 2;

        for (int i = 0; i < count; i++)
            {
                java.awt.image.BufferedImage sprite = sprites[i];
                if (sprite != null)
                    {
                        g2.drawImage(sprite, startX, y, size, size, null);
                    }
                startX += size + size / 4;
            }
    }

    // Draw a fade-in overlay for end-of-round states.
    public void drawGameOverOverlay(Graphics2D g2, GameState current, int width, int height)
    {
        if (g2 == null || current == null)
            {
                return;
            }
        if (current == GameState.LOSE)
            {
                winAlpha = 0.0f;
                gameOverAlpha = Math.min(255.0f, gameOverAlpha + GAME_OVER_FADE_STEP);
                int alpha = (int) gameOverAlpha;
                Color fade = new Color(0, 0, 0, alpha);
                g2.setColor(fade);
                g2.fillRect(0, 0, width, height);
                drawEndText(g2, "MISSION FAILED", Color.WHITE, width, height);
                return;
            }

        if (current == GameState.WIN)
            {
                gameOverAlpha = 0.0f;
                winAlpha = Math.min(255.0f, winAlpha + GAME_OVER_FADE_STEP);
                int alpha = (int) winAlpha;
                Color fade = new Color(255, 255, 255, alpha);
                g2.setColor(fade);
                g2.fillRect(0, 0, width, height);
                drawEndText(g2, "MISSION SUCCESS", Color.BLACK, width, height);
                return;
            }

        gameOverAlpha = 0.0f;
        winAlpha = 0.0f;
    }

    // Draw centered end-state text on top of the fade overlay.
    private void drawEndText(Graphics2D g2, String text, Color color, int width, int height)
    {
        if (g2 == null || text == null)
            {
                return;
            }
        g2.setColor(color == null ? Color.WHITE : color);
        g2.setFont(titleFont);
        FontMetrics metrics = g2.getFontMetrics(titleFont);
        int textWidth = metrics.stringWidth(text);
        int textHeight = metrics.getAscent();
        int x = (width - textWidth) / 2;
        int y = (height + textHeight) / 2;
        g2.drawString(text, x, y);
    }
}
