package main;

import piece.Piece;

import java.util.ArrayList;

public class MoveGenerator {

    /**
     * Generates all legal moves for the given color in the current board state.
     */
    public static ArrayList<Move> generateMoves(ArrayList<Piece> state, int color) {
        ArrayList<Move> moves = new ArrayList<>();

        for (Piece piece : state) {
            if (piece.color == color) {
                int fromCol = piece.col;
                int fromRow = piece.row;

                if (piece instanceof piece.Guard) {
                    // Guards can only move one step in each direction
                    tryMove(state, moves, piece, fromCol + 1, fromRow, 1);
                    tryMove(state, moves, piece, fromCol - 1, fromRow, 1);
                    tryMove(state, moves, piece, fromCol, fromRow + 1, 1);
                    tryMove(state, moves, piece, fromCol, fromRow - 1, 1);
                } else {
                    // Towers can move multiple steps (up to their height)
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

    /**
     * Attempts to add a move to the list if it's valid (not blocked or illegal).
     */
    private static void tryMove(ArrayList<Piece> state, ArrayList<Move> moves, Piece piece,
                                int toCol, int toRow, int moveHeight) {

        // Reject out-of-bounds moves
        if (toCol < 0 || toCol >= 7 || toRow < 0 || toRow >= 7) return;

        int dCol = Integer.compare(toCol, piece.col);
        int dRow = Integer.compare(toRow, piece.row);

        int col = piece.col;
        int row = piece.row;

        // Check every square on the path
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

                // Blocked before final step: invalid
                if (!isFinalStep || (!isEnemy && !isStacking)) return;

                // Towers can't capture taller enemy towers
                if (isFinalStep &&
                        isEnemy &&
                        piece instanceof piece.Tower &&
                        blocking instanceof piece.Tower &&
                        piece.Height < blocking.Height) return;
            }
        }

        // Valid move → add to list
        moves.add(new Move(piece, piece.col, piece.row, toCol, toRow, moveHeight));
    }

    /**
     * Finds a piece at the specified coordinates.
     */
    private static Piece findPieceAt(ArrayList<Piece> state, int col, int row) {
        for (Piece p : state) {
            if (p.col == col && p.row == row) return p;
        }
        return null;
    }
}
