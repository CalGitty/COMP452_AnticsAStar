package PathApp;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import Pathfinding.SearchStatus;
import Orchestration.Style;

// HudRenderer draws the HUD, legend, and completion summary overlays.
// It is used by PathfindingWorld to render overlay text and status information.
public class HudRenderer
{
    private final int hudLineCount;

    private static final String[] LEGEND_LABELS = new String[]
    {
        "Start",
        "Goal",
        "Current",
        "Open set",
        "Closed set",
        "Path",
        "Open terrain",
        "Grass",
        "Swamp",
        "Obstacle"
    };

    // Construct a HUD renderer with the expected number of HUD lines.
    public HudRenderer(int hudLineCount)
    {
        this.hudLineCount = Math.max(1, hudLineCount);
    }

    // Draw the search status HUD box.
    public void drawHud(Graphics2D graphics, Style style, String[] lines, int gridPixelWidth, Dimension viewport)
    {
// Check to see if required render inputs are missing.
        if (graphics == null || style == null || lines == null || viewport == null)
            {
            // Outcome: handle when graphics == null || style == null || lines == null || viewport == null is true.
                return;
            }
        int extraWidth = Math.max(0, viewport.width - gridPixelWidth);
        int padding = style.line;
        int panelWidth = Math.max(0, extraWidth - padding * 2);
        // Check to see if panelWidth == 0.
        if (panelWidth == 0)
            {
            // Outcome: handle when panelWidth == 0 is true.
                return;
            }
        graphics.setColor(style.hudPanelColor);
        int x = gridPixelWidth + padding;
        int y = style.line;
        // Compute HUD box size based on line count and padding.
        int height = hudLineCount * style.line + padding * 2;
        graphics.fillRect(x - padding, y - padding, panelWidth + padding * 2, height);
        graphics.setColor(style.hudTextColor);
        graphics.setFont(style.bodyFont);
        int lineY = y;
        for (String line : lines)
            {
// Check to see if the line has content.
                if (line != null)
                    {
                    // Outcome: handle when line != null is true.
                        graphics.drawString(line, x, lineY);
                    }
                lineY += style.line;
            }
    }

    // Draw the terrain and overlay legend.
    public void drawLegend(Graphics2D graphics, Style style, int gridPixelWidth, Dimension viewport)
    {
// Check to see if required render inputs are missing.
        if (graphics == null || style == null || viewport == null)
            {
            // Outcome: handle when graphics == null || style == null || viewport == null is true.
                return;
            }
        int extraWidth = Math.max(0, viewport.width - gridPixelWidth);
        int padding = style.line;
        int panelWidth = Math.max(0, extraWidth - padding * 2);
        // Check to see if panelWidth == 0.
        if (panelWidth == 0)
            {
            // Outcome: handle when panelWidth == 0 is true.
                return;
            }
        int x = gridPixelWidth + padding;
        int y = style.line + (hudLineCount * style.line + padding * 2) + style.line;
        int box = Math.max(10, style.fontSizeBody);
        // Compute legend box size from the number of labels.
        int height = LEGEND_LABELS.length * style.line + padding * 2;
        graphics.setColor(style.hudPanelColor);
        graphics.fillRect(x - padding, y - padding, panelWidth + padding * 2, height);
        graphics.setFont(style.bodyFont);
        graphics.setColor(style.hudTextColor);
        // Compute legend colors from the active style palette.
        Color[] colors = new Color[]
        {
            style.gridStartColor,
            style.gridGoalColor,
            style.gridCurrentColor,
            style.gridOpenSetColor,
            style.gridClosedSetColor,
            style.gridPathColor,
            style.gridOpenColor,
            style.gridGrassColor,
            style.gridSwampColor,
            style.gridObstacleColor
        };
        int lineY = y;
        for (int i = 0; i < LEGEND_LABELS.length; i++)
            {
                graphics.setColor(colors[i]);
                graphics.fillRect(x, lineY - box + 2, box, box);
                graphics.setColor(style.hudTextColor);
                graphics.drawString(LEGEND_LABELS[i], x + box + 6, lineY);
                lineY += style.line;
            }
    }

    // Draw the completion summary overlay after the search ends.
    public void drawCompletionSummary(
        Graphics2D graphics,
        Style style,
        Dimension viewport,
        SearchStatus status,
        double cost,
        double elapsedMs)
    {
// Check to see if required render inputs are missing.
        if (graphics == null || style == null || viewport == null || status == null)
            {
            // Outcome: handle when graphics == null || style == null || viewport == null || status == null is true.
                return;
            }
        // Compute the summary text for cost, time, and reset instructions.
        String costText = status == SearchStatus.FOUND
            ? "Total Cost: " + (Double.isInfinite(cost) ? "INF" : String.format("%.0f", cost))
            : "No path found.";
        String timeText = "Time: " + String.format("%.0f ms", elapsedMs);
        String resetText = "Press R to reset.";

        graphics.setFont(style.headerFont);
        FontMetrics titleMetrics = graphics.getFontMetrics(style.headerFont);
        FontMetrics bodyMetrics = graphics.getFontMetrics(style.bodyFont);
        // Compute the center point for the summary box.
        int centerX = viewport.width / 2;
        int centerY = viewport.height / 2;
        // Compute measured text widths for box sizing and alignment.
        int titleWidth = titleMetrics.stringWidth(costText);
        int timeWidth = bodyMetrics.stringWidth(timeText);
        int resetWidth = bodyMetrics.stringWidth(resetText);

        graphics.setColor(style.hudSummaryColor);
        // Compute the box dimensions from the widest line.
        int boxWidth = Math.max(titleWidth, Math.max(timeWidth, resetWidth)) + 40;
        int boxHeight = style.line * 4;
        int boxTop = centerY - boxHeight / 2;
        graphics.fillRect(centerX - boxWidth / 2, boxTop, boxWidth, boxHeight);
        int line1Y = boxTop + style.line;
        int line2Y = line1Y + style.line;
        int line3Y = line2Y + style.line;
        graphics.setColor(style.hudTextColor);
        graphics.drawString(costText, centerX - titleWidth / 2, line1Y);
        graphics.setFont(style.bodyFont);
        graphics.drawString(timeText, centerX - timeWidth / 2, line2Y);
        graphics.drawString(resetText, centerX - resetWidth / 2, line3Y);
    }
}
