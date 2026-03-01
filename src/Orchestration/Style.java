package Orchestration;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;

// Style centralizes shared UI layout, colors, and font sizing.
public final class Style
{
    public final int instructX = 20;
    public final int instructY = 170;
    public final int line = 25;
    public final int hudX = 20;
    public final int hudTopY = 30;
    public final int hudLine = line;
    public final int powerupTextX = 170;
    public final int powerupTextY = 300;
    public final int arenaBorderInset = 2;
    public final int playerImmunityPadding = 5;
    public final String fontName = "Arial";
    public final int fontSizeBody = 12;
    public final int fontSizeHeader = 16;
    public final int fontSizeTitle = 30;
    // AnticsAStar keeps concrete Font instances for pathfinding HUD/UI rendering.
    public final Font bodyFont = new Font(fontName, Font.PLAIN, fontSizeBody);
    public final Font bodyBoldFont = new Font(fontName, Font.BOLD, fontSizeBody);
    public final Font headerFont = new Font(fontName, Font.BOLD, fontSizeHeader);
    public final Font titleFont = new Font(fontName, Font.BOLD, fontSizeTitle);
    public final Color hudTextColor = Color.WHITE;
    // AnticsAStar-specific HUD panel colors retained for compatibility.
    public final Color hudPanelColor = Color.BLACK;
    public final Color hudSummaryColor = Color.BLACK;
    public final Color overlayFillColor = new Color(255, 255, 255, 178);
    public final Color overlayTextColor = Color.BLACK;
    public final Color winTextColor = Color.BLACK;
    public final Color loseTextColor = Color.WHITE;
    public final Color fadeLoseBaseColor = Color.BLACK;
    public final Color fadeWinBaseColor = Color.WHITE;
    public final Color panelBackgroundColor = Color.BLACK;
    public final Color arenaFallbackColor = Color.BLACK;
    public final Color arenaBorderColor = Color.RED;
    public final Color powerupFallbackColor = Color.YELLOW;
    public final Color collectableFallbackColor = Color.CYAN;
    // Backward-compatible aliases used by existing AnticsAStar renderers.
    public final Color arenaBackupColor = arenaFallbackColor;
    public final Color powerupBackupColor = powerupFallbackColor;
    public final Color collectableBackupColor = collectableFallbackColor;
    public final Color playerImmuneColor = Color.YELLOW;
    public final Color playerNormalColor = Color.LIGHT_GRAY;
    public final Color gridOpenColor = new Color(60, 62, 70);
    public final Color gridGrassColor = new Color(56, 92, 64);
    public final Color gridSwampColor = new Color(68, 70, 92);
    public final Color gridObstacleColor = new Color(18, 18, 22);
    public final Color gridLineColor = new Color(36, 38, 44);
    public final Color gridOpenSetColor = new Color(220, 170, 60);
    public final Color gridClosedSetColor = new Color(90, 140, 200);
    public final Color gridCurrentColor = new Color(40, 220, 220);
    public final Color gridPathColor = new Color(160, 90, 220);
    public final Color gridStartColor = new Color(60, 200, 90);
    public final Color gridGoalColor = new Color(220, 70, 70);
    public final Color gridPointerColor = new Color(210, 210, 210);
    public final Color gridScoreColor = new Color(230, 230, 230);
    public final BasicStroke arenaBorderStroke = new BasicStroke(3f);
    public final BasicStroke playerImmunityStroke = new BasicStroke(2f);
    public final double shieldPulseHz = 0.8;
    public final double shieldAlphaMin = 0.10;
    public final double shieldAlphaRange = 0.75;
    // AnticsAStar placeholder palette helpers retained for AssetAssistant integration.
    public final int placeholderBaseR = 120;
    public final int placeholderStepR = 25;
    public final int placeholderModR = 135;
    public final int placeholderBaseG = 80;
    public final int placeholderStepG = 35;
    public final int placeholderModG = 175;
    public final int placeholderBaseB = 80;
    public final int placeholderStepB = 45;
    public final int placeholderModB = 175;

    public Style()
    {
    }

    // Build a font using the configured family and requested size/style.
    public Font buildFont(int fontStyle, int size)
    {
        return new Font(fontName, fontStyle, size);
    }

    // Build a placeholder color using an index-based offset for variety.
    public Color buildPlaceholderColor(int index)
    {
        // Compute per-channel offsets using the index with wraparound.
        int red = placeholderBaseR + (index * placeholderStepR) % placeholderModR;
        int green = placeholderBaseG + (index * placeholderStepG) % placeholderModG;
        int blue = placeholderBaseB + (index * placeholderStepB) % placeholderModB;
        return new Color(red, green, blue);
    }
}
