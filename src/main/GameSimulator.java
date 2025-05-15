package main;

import piece.Piece;
import piece.Tower;
import piece.Guard;
import test.Perft;

import java.util.ArrayList;

public class GameSimulator {

    /**
     * Simulates a move on a cloned state without modifying the original.
     */
    public static ArrayList<Piece> simulateMove(ArrayList<Piece> original, Move move) {
        ArrayList<Piece> copy = new ArrayList<>();
        for (Piece p : original) {
            try {
                copy.add((Piece) p.clone());
            } catch (CloneNotSupportedException e) {
                e.printStackTrace();
            }
        }

        Piece movingPiece = findPieceByPosition(copy, move.fromCol, move.fromRow);
        int prevHeight = movingPiece.Height;
        Piece target = findPieceAt(copy, move.toCol, move.toRow);

        // Case: tower splits and sends a part
        if (movingPiece instanceof Tower && move.moveHeight < prevHeight) {
            movingPiece.Height = prevHeight - move.moveHeight;
            movingPiece.setImage();

            Tower movingPart = new Tower(movingPiece.color, move.toCol, move.toRow, move.moveHeight);
            movingPart.setImage();
            copy.add(movingPart);
            movingPart.updatePosition();

            // Capture with moving part if valid
            if (target != null && target.color != movingPiece.color && canCapture(movingPart, target)) {
                copy.remove(target);
            }

        } else {
            // Full move (either full tower or guard)
            if (target != null && target != movingPiece && target.color != movingPiece.color && canCapture(movingPiece, target)) {
                copy.remove(target);
            }
            movingPiece.col = move.toCol;
            movingPiece.row = move.toRow;
            movingPiece.Height = (movingPiece instanceof Tower) ? move.moveHeight : 1;
            movingPiece.setImage();
            movingPiece.updatePosition();
        }

        return copy;
    }

    /**
     * Applies the actual move to the live game state.
     */
    public static void applyMove(ArrayList<Piece> pieces, Move move) {
        System.out.println("applyMove was called!");

        Piece target = findPieceAt(pieces, move.toCol, move.toRow);
        int prevHeight = move.piece.Height;

        // Case: merging with friendly tower
        if (target != null &&
                target.color == move.piece.color &&
                target instanceof Tower &&
                move.piece instanceof Tower) {

            target.Height += move.moveHeight;
            target.setImage();
            target.updatePosition();
            pieces.remove(move.piece); // Original tower removed (merged)
            return;
        }

        // Case: tower splits and sends a piece
        if (move.piece instanceof Tower && move.moveHeight < prevHeight) {
            move.piece.Height = prevHeight - move.moveHeight;
            move.piece.setImage();

            // Capture enemy if allowed
            if (target != null && target.color != move.piece.color && canCapture(move.piece, target)) {
                pieces.remove(target);
            }

            Tower movingPart = new Tower(move.piece.color, move.toCol, move.toRow, move.moveHeight);
            movingPart.setImage();
            pieces.add(movingPart);
            movingPart.updatePosition();

        } else {
            // Full move
            if (target != null && target != move.piece && target.color != move.piece.color && canCapture(move.piece, target)) {
                pieces.remove(target);
            }

            move.piece.col = move.toCol;
            move.piece.row = move.toRow;
            move.piece.Height = (move.piece instanceof Tower) ? move.moveHeight : 1;
            move.piece.setImage();
            move.piece.updatePosition();
        }
    }

    /**
     * Converts a move to a readable string, e.g., "A1-B2-1".
     */
    private static String formatMove(Move move) {
        char fromFile = (char) ('A' + move.fromCol);
        int fromRank = move.fromRow + 1;
        char toFile = (char) ('A' + move.toCol);
        int toRank = move.toRow + 1;
        return String.format("%c%d-%c%d-%d", fromFile, fromRank, toFile, toRank, move.moveHeight);
    }

    /**
     * Checks if a capture is allowed based on game rules.
     */
    private static boolean canCapture(Piece attacker, Piece target) {
        if (attacker instanceof Guard) return true;

        if (attacker instanceof Tower) {
            if (target instanceof Guard) return true;
            if (target instanceof Tower) return attacker.Height >= target.Height;
        }

        return false;
    }

    /**
     * Finds a piece at the given board coordinates.
     */
    static Piece findPieceAt(ArrayList<Piece> state, int col, int row) {
        for (Piece p : state) {
            if (p.col == col && p.row == row) return p;
        }
        return null;
    }

    /**
     * Checks if the game is over based on Guard survival.
     */
    public static boolean isGameOver(ArrayList<Piece> state) {
        boolean redGuardAlive = false;
        boolean blueGuardAlive = false;

        for (Piece p : state) {
            if (p instanceof Guard) {
                if (p.color == GamePanel.RED) redGuardAlive = true;
                if (p.color == GamePanel.BLUE) blueGuardAlive = true;
            }
        }

        return !(redGuardAlive && blueGuardAlive);
    }

    /**
     * Finds a piece by position (clone-safe version).
     */
    private static Piece findPieceByPosition(ArrayList<Piece> list, int col, int row) {
        for (Piece p : list) {
            if (p.col == col && p.row == row) return p;
        }
        return null;
    }
}
