package src;
/**
 * Snake Game Project
 * 
 * Original Tutorial: Bro Code - https://youtu.be/dfhmTyRTCSQ
 * Modifications and new features implemented by Aland Abubakr
 * GitHub: https://github.com/Aland-Abubakr-Kurd
 * Features added:
 *  - Main menu
 *  - Difficulty selection
 *  - Reset game
 *  - AI Auto-Solve (A* algorithm)
 *  - Wrong Move Prevention
 *  - Improved controls and collision logic
 * 
 * AI tools were used to optimize and understand certain algorithms.
 * 
 * License: MIT
 */

// Main entry point for the program.
// Simply initializes the starting menu frame.

class SnakeGame {
    public static void main(String[] arg) {

        new GameStartFrame();

    }
}
