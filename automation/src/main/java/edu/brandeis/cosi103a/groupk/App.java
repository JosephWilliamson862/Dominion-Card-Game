package edu.brandeis.cosi103a.groupk;

import edu.brandeis.cosi103a.groupk.game.GameOrchestrator;

/**
 * Main entry point for Automation: The Game (ATG).
 * Delegates to GameOrchestrator to start the game.
 */
public class App 
{
    /**
     * Main game entry point
     */
    public static void main( String[] args )
    {
        GameOrchestrator.main(args);
    }
}
