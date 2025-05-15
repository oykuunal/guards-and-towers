package piece;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

import main.Board;
import main.GamePanel;

public class Piece implements Cloneable {

    public BufferedImage image;
    public int x, y;               // Pixel coordinates
    public int col, row;           // Current board position
    public int preCol, preRow;     // Previous board position
    public int color;              // RED or BLUE
    public Piece hittingP;         // Piece being hit (if any)
    public int Height;             // Height (for Towers)

    // Constructor for Tower (with height)
    public Piece(int color, int col, int row, int height) {
        this.color = color;
        this.col = col;
        this.row = row;
        x = getX(col);
        y = getY(row);
        preCol = col;
        preRow = row;
        Height = height;
    }

    // Constructor for Guard (no height needed)
    public Piece(int color, int col, int row) {
        this.color = color;
        this.col = col;
        this.row = row;
        x = getX(col);
        y = getY(row);
        preCol = col;
        preRow = row;
    }

    /**
     * Loads an image from the resource folder.
     */
    public BufferedImage getImage(String imagePath) {
        BufferedImage image = null;
        try {
            image = ImageIO.read(new File("res" + imagePath + ".png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }

    // Coordinate conversion helpers
    public int getX(int col) {
        return col * Board.SQUARE_SIZE;
    }

    public int getY(int row) {
        return row * Board.SQUARE_SIZE;
    }

    public int getCol(int x) {
        return (x + Board.HALF_SQUARE_SIZE) / Board.SQUARE_SIZE;
    }

    public int getRow(int y) {
        return (y + Board.HALF_SQUARE_SIZE) / Board.SQUARE_SIZE;
    }

    /**
     * Gets this piece's index in the GamePanel's piece list.
     */
    public int getIndex() {
        for (int index = 0; index < GamePanel.pieces.size(); index++) {
            if (GamePanel.pieces.get(index) == this) {
                return index;
            }
        }
        return 0;
    }

    /**
     * Updates pixel and previous coordinates after a move.
     */
    public void updatePosition() {
        x = getX(col);
        y = getY(row);
        preCol = getCol(x);
        preRow = getRow(y);
    }

    /**
     * Resets this piece back to its previous board position.
     */
    public void resetPosition() {
        col = preCol;
        row = preRow;
        x = getX(col);
        y = getY(row);
    }

    /**
     * Default movement rule – overridden by subclasses.
     */
    public boolean canMove(int targetCol, int targetRow) {
        return false;
    }

    /**
     * Checks if a square is inside the board boundaries.
     */
    public boolean isWihinBoard(int targetCol, int targetRow) {
        return targetCol >= 0 && targetCol <= 6 && targetRow >= 0 && targetRow <= 6;
    }

    /**
     * Checks if the target square is the same as the current one.
     */
    public boolean isSameSquare(int targetCol, int targetRow) {
        return targetCol == preCol && targetRow == preRow;
    }

    /**
     * Finds the piece (if any) occupying the given square.
     */
    public Piece getHittingP(int targetCol, int targetRow) {
        for (Piece piece : GamePanel.pieces) {
            if (piece.col == targetCol && piece.row == targetRow && piece != this) {
                return piece;
            }
        }
        return null;
    }

    /**
     * Checks if the square is empty or contains an opponent.
     */
    public boolean isValidSquare(int targetCol, int targetRow) {
        hittingP = getHittingP(targetCol, targetRow);

        if (hittingP == null) {
            return true;
        } else if (hittingP.color != this.color) {
            return true;
        } else {
            hittingP = null;
        }

        return false;
    }

    /**
     * Checks if there’s a piece on the direct path to the target square.
     * (Used by Towers for unobstructed straight-line movement.)
     */
    public boolean pieceIsOnLine(int targetCol, int targetRow) {
        // Horizontal left
        for (int c = preCol - 1; c > targetCol; c--) {
            for (Piece piece : GamePanel.pieces) {
                if (piece.col == c && piece.row == targetRow) {
                    hittingP = piece;
                    return true;
                }
            }
        }

        // Horizontal right
        for (int c = preCol + 1; c < targetCol; c++) {
            for (Piece piece : GamePanel.pieces) {
                if (piece.col == c && piece.row == targetRow) {
                    hittingP = piece;
                    return true;
                }
            }
        }

        // Vertical up
        for (int r = preRow - 1; r > targetRow; r--) {
            for (Piece piece : GamePanel.pieces) {
                if (piece.col == targetCol && piece.row == r) {
                    hittingP = piece;
                    return true;
                }
            }
        }

        // Vertical down
        for (int r = preRow + 1; r < targetRow; r++) {
            for (Piece piece : GamePanel.pieces) {
                if (piece.col == targetCol && piece.row == r) {
                    hittingP = piece;
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Subclass override to set image.
     */
    public void setImage() {}

    /**
     * Draws the piece on the board.
     */
    public void draw(Graphics2D g2) {
        g2.drawImage(image, x, y, Board.SQUARE_SIZE, Board.SQUARE_SIZE, null);
    }

    /**
     * Creates a shallow clone (used in simulations).
     */
    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
