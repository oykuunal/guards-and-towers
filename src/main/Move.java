
package main;

import piece.Piece;

public class Move {
    public Piece piece;
    public int fromCol, fromRow;
    public int toCol, toRow;
    public int moveHeight;

    public Move(Piece piece, int fromCol, int fromRow, int toCol, int toRow, int moveHeight) {
        this.piece = piece;
        this.fromCol = fromCol;
        this.fromRow = fromRow;
        this.toCol = toCol;
        this.toRow = toRow;
        this.moveHeight = moveHeight;
    }

    @Override
    public String toString() {
        // Convert column number to letter: 0 → A, 1 → B, ...
        char fromColChar = (char) ('A' + fromCol);
        char toColChar = (char) ('A' + toCol);

        // Convert row: 0 (top) to 6 (bottom) → 7 (top) to 1 (bottom)
        int fromRowBoard = 7 - fromRow;  // Top row is 0, maps to 7
        int toRowBoard = 7 - toRow;

        return String.format("%c%d-%c%d-%d", fromColChar, fromRowBoard, toColChar, toRowBoard, moveHeight);
    }

}

