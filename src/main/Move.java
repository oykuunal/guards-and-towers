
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
        return "Move{" +
                "piece=" + piece.toString() +
                ", fromCol=" + fromCol +
                ", fromRow=" + fromRow +
                ", toCol=" + toCol +
                ", toRow=" + toRow +
                ", moveHeight=" + moveHeight +
                '}';
    }
}
