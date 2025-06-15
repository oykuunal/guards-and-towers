package piece;

import main.GamePanel;

public class Guard extends Piece {

    /**
     * Constructs a Guard with its color and board position,
     * and loads the appropriate image.
     */
    public Guard(int color, int col, int row) {
        super(color, col, row);

        // Set image based on team color
        if (color == GamePanel.BLUE) {
            image = getImage("/piece/b-guard");
        } else {
            image = getImage("/piece/r-guard");
        }
    }

    /**
     * Checks if the guard can move to the specified square.
     * Guards can move one square orthogonally.
     */
    public boolean canMove(int targetCol, int targetRow) {
        if (isWihinBoard(targetCol, targetRow)) {
            // Must move exactly one square in horizontal or vertical direction
            if (Math.abs(targetCol - preCol) + Math.abs(targetRow - preRow) == 1) {
                return isValidSquare(targetCol, targetRow);
            }
        }
        return false;
    }

    @Override
    public String toString() {
        String str = "Guard{" + "color=";
        if (color == 0) {
            str += " Blue";
        } else {
            str += " Red";
        }
        return str + '}';
    }
}
