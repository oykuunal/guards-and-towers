
package main;

import java.util.ArrayList;
import piece.Piece;

public class MoveGenerator {

    public static ArrayList<Move> generateMoves(ArrayList<Piece> state, int color) {
        ArrayList<Move> moves = new ArrayList<>();
        for (Piece piece : state) {
            if (piece.color == color) {
                int fromCol = piece.col;
                int fromRow = piece.row;

                if (piece instanceof piece.Guard) {
                    tryMove(state, moves, piece, fromCol + 1, fromRow, 1);
                    tryMove(state, moves, piece, fromCol - 1, fromRow, 1);
                    tryMove(state, moves, piece, fromCol, fromRow + 1, 1);
                    tryMove(state, moves, piece, fromCol, fromRow - 1, 1);
                } else {
                    for (int moveHeight = 1; moveHeight <= piece.Height; moveHeight++) {
                        tryMove(state, moves, piece, fromCol + moveHeight, fromRow, moveHeight);
                        tryMove(state, moves, piece, fromCol - moveHeight, fromRow, moveHeight);
                        tryMove(state, moves, piece, fromCol, fromRow + moveHeight, moveHeight);
                        tryMove(state, moves, piece, fromCol, fromRow - moveHeight, moveHeight);
                    }
                }
            }
        }
        return moves;
    }

    private static void tryMove(ArrayList<Piece> state, ArrayList<Move> moves, Piece piece, int toCol, int toRow, int moveHeight) {
        if (toCol < 0 || toCol >= 7 || toRow < 0 || toRow >= 7) return;

        int dCol = Integer.compare(toCol, piece.col);
        int dRow = Integer.compare(toRow, piece.row);

        int col = piece.col;
        int row = piece.row;

        for (int step = 0; step < moveHeight; step++) {
            col += dCol;
            row += dRow;
            Piece blocking = findPieceAt(state, col, row);

            if (blocking != null) {
                boolean isFinalStep = (step == moveHeight - 1);
                boolean isEnemy = (blocking.color != piece.color);
                boolean isStacking = (blocking.color == piece.color &&
                        piece instanceof piece.Tower &&
                        blocking instanceof piece.Tower);

                if (!isFinalStep || (!isEnemy && !isStacking)) {
                    return;
                }

                if (isFinalStep &&
                        isEnemy &&
                        piece instanceof piece.Tower &&
                        blocking instanceof piece.Tower &&
                        piece.Height < blocking.Height) {
                    return;
                }
            }
        }

        moves.add(new Move(piece, piece.col, piece.row, toCol, toRow, moveHeight));
    }

    private static Piece findPieceAt(ArrayList<Piece> state, int col, int row) {
        for (Piece p : state) {
            if (p.col == col && p.row == row) return p;
        }
        return null;
    }
}
