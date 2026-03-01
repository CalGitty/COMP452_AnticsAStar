package Orchestration;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.Map;

// ConfigScreen defines a reusable configuration flow before starting a World.
public interface ConfigScreen
{
    void update(double dt);

    void render(Graphics2D g2, OverlayRenderer overlayRenderer);

    void keyPressed(KeyEvent e);

    void keyTyped(KeyEvent e);

    boolean isComplete();

    Map<String, Object> getConfig();

    void reset();

    Dimension getPreferredSize();

    Color getBackgroundColor();

    Style getUiStyle();
}
