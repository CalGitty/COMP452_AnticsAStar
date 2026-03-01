package PathApp;

import java.awt.Dimension;
import java.awt.Graphics2D;

import Orchestration.Style;
import Pathfinding.AStarSearch;
import Pathfinding.GridMap;
import Pathfinding.GridPos;
import Pathfinding.SearchStatus;

// WorldView exposes read-only world state needed by renderers.
// It mirrors Bombardment's context-first rendering approach.
public interface WorldView
{
    GridMap getGrid();

    GridPos getStart();

    GridPos getGoal();

    AStarSearch getSearch();

    SearchStatus getSearchStatus();

    GridRenderer getGridRenderer();

    HudRenderer getHudRenderer();

    Style getStyle();

    int getCellSize();

    Dimension getPreferredSize();

    boolean isBatchAwaitingAdvance();

    double getSummaryCost();

    double getElapsedMs();

    void drawAgentOverlay(Graphics2D graphics);
}
