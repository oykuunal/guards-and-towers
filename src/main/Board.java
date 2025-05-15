package main;

import java.awt.*;

public class Board {
    // Board dimensions
    final int MAX_COL = 7;
    final int MAX_ROW = 7;

    // Square size in pixels
    public static final int SQUARE_SIZE = 100;
    public static final int HALF_SQUARE_SIZE = SQUARE_SIZE / 2;

    /**
     * Draws the game board on the screen.
     * Alternates between two brownish colors and highlights two yellow goal squares.
     */
    public void draw(Graphics2D g2) {
        boolean c = true; // Color toggle for checkerboard pattern

        // Draw 7x7 board squares with alternating colors
        for (int row = 0; row < MAX_ROW; row++) {
            for (int col = 0; col < MAX_COL; col++) {
                if (c) {
                    g2.setColor(new Color(230,180,135)); // Light brown
                } else {
                    g2.setColor(new Color(195,130,90));  // Darker brown
                }
                c = !c;
                g2.fillRect(col * SQUARE_SIZE, row * SQUARE_SIZE, SQUARE_SIZE, SQUARE_SIZE);
            }
        }

        // Highlight base squares for RED and BLUE teams
        g2.setColor(new Color(255, 255, 0)); // Yellow
        g2.fillRect(3 * SQUARE_SIZE, 0, SQUARE_SIZE, SQUARE_SIZE); // Top base (BLUE)
        g2.fillRect(3 * SQUARE_SIZE, 6 * SQUARE_SIZE, SQUARE_SIZE, SQUARE_SIZE); // Bottom base (RED)
    }
}
