package piece;

import main.GamePanel;

public class Tower extends Piece {

    /**
     * Constructs a tower with given color, position, and height.
     * Automatically loads its image.
     */
    public Tower(int color, int col, int row, int height) {
        super(color, col, row, height);
        setImage();
    }

    /**
     * Sets the image for the tower based on color and height.
     * Assumes images are named like: /piece/b-tower-1.png
     */
    @Override
    public void setImage() {
        if (color == GamePanel.BLUE) {
            image = getImage("/piece/b-tower-" + Height);
        } else {
            image = getImage("/piece/r-tower-" + Height);
        }
    }

    /**
     * Checks whether the tower can legally move to the target square.
     * Rules:
     * - Move must stay in bounds.
     * - Move must be strictly horizontal or vertical (not diagonal).
     * - Distance must be less than or equal to height.
     * - Path must be clear (no pieces in between).
     * - If hitting a piece:
     *   - Cannot hit friendly guard.
     *   - Can only hit an enemy tower if its height is ≤ move distance.
     */
    @Override
    public boolean canMove(int targetCol, int targetRow) {
        if (isWihinBoard(targetCol, targetRow) && !isSameSquare(targetCol, targetRow)) {
            // Must move in a straight line
            if (targetCol == preCol || targetRow == preRow) {
                // Path must be unobstructed
                if (!pieceIsOnLine(targetCol, targetRow)) {
                    hittingP = getHittingP(targetCol, targetRow);

                    // Can move if square is empty or legal target
                    boolean canCapture = hittingP == null ||
                            (!(hittingP instanceof Guard) && hittingP.color == this.color) ||
                            hittingP.Height <= Math.abs(targetRow - preRow) + Math.abs(targetCol - preCol);

                    // Final conditions: range & enemy guard protection
                    if (canCapture &&
                            (Math.abs(targetCol - preCol) + Math.abs(targetRow - preRow) <= Height) &&
                            !(hittingP instanceof Guard && hittingP.color == color)) {

                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public String toString() {
        String str = "Tower{" + "color=";
        if (color == 0) {
            str += " Blue";
        } else {
            str += " Red";
        }
        return str + '}';
    }
}
