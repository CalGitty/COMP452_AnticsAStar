package Runtime;

import javax.swing.JFrame;

import Orchestration.AudioManager;
import Orchestration.WorldAdmin;

import PathApp.PathfindingConfigScreen;
import PathApp.PathfindingWorld;



// Main launches the Swing window.

// It keeps startup logic small so the UI and test harness remain independent.

public class Main {

    // Application entry point.
    public static void main(String[] args)
    {
        JFrame frame = new JFrame(getWindowTitle());

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Exit cleanly when the window closes.

        frame.setResizable(false); // Lock the window size to the designed viewport.

        frame.add(createPanel()); // WorldLoopPanel owns the update/render loop.

        frame.pack(); // Size the window to fit the panel.

        frame.setLocationRelativeTo(null); // Center the window on screen.

        frame.setVisible(true); // Show the window after configuration.

    }



    // Create the pathfinding panel (default mode).

    private static WorldLoopPanel createPanel()

    {

        String[] startLines = new String[]
        {
            "Press SPACE to begin configuration.",
            "Configure grid size, start/goal, and terrain."
        };
        AudioManager audio = new AudioManager();
        audio.loopMusic("main.wav");
        WorldAdmin worldAdmin = new WorldAdmin(
            "PATHFINDING",
            "Start",
            startLines,
            new PathfindingConfigScreen(),
            config -> new PathfindingWorld(config, audio)
        );

        worldAdmin.setStartSprites(loadStartSprites());

        return new WorldLoopPanel(worldAdmin);

    }

    private static java.awt.image.BufferedImage[] loadStartSprites()
    {
        Orchestration.AssetManager assets = new Orchestration.AssetManager();
        return assets.loadPlayerFrames(4, 96);
    }



    // Window title for the default UI mode.

    private static String getWindowTitle()

    {

        return "Pathfinding";

    }

}

