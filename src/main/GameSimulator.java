package main;

import piece.Piece;
import piece.Tower;
import piece.Guard;

import java.util.*;

public class GameSimulator {

    private static final Map<String, Integer> fenHistory = new HashMap<>();

    public static void recordBoardState(String fen) {
        fenHistory.put(fen, fenHistory.getOrDefault(fen, 0) + 1);
    }

    public static boolean isThreefoldRepetition(String fen) {
        return fenHistory.getOrDefault(fen, 0) >= 3;
    }

    public static boolean isStalemate(ArrayList<Piece> pieces, int currentPlayer) {
        for (Piece p : pieces) {
            if (p.color == currentPlayer) {
                List<Move> legalMoves = MoveGenerator.generateMoves(pieces, p.color);
                if (!legalMoves.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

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

        if (movingPiece instanceof Tower && move.moveHeight < prevHeight) {
            movingPiece.Height = prevHeight - move.moveHeight;
            movingPiece.setImage();

            Tower movingPart = new Tower(movingPiece.color, move.toCol, move.toRow, move.moveHeight);
            movingPart.setImage();
            copy.add(movingPart);
            movingPart.updatePosition();

            if (target != null && target.color != movingPiece.color && canCapture(movingPart, target)) {
                copy.remove(target);
            }

        } else {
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

    public static void applyMove(ArrayList<Piece> pieces, Move move) {

        Piece target = findPieceAt(pieces, move.toCol, move.toRow);
        int prevHeight = move.piece.Height;

        if (target != null &&
                target.color == move.piece.color &&
                target instanceof Tower &&
                move.piece instanceof Tower) {

            target.Height += move.moveHeight;
            target.setImage();
            target.updatePosition();
            pieces.remove(move.piece);
            return;
        }

        if (move.piece instanceof Tower && move.moveHeight < prevHeight) {
            move.piece.Height = prevHeight - move.moveHeight;
            move.piece.setImage();

            if (target != null && target.color != move.piece.color && canCapture(move.piece, target)) {
                pieces.remove(target);
            }

            Tower movingPart = new Tower(move.piece.color, move.toCol, move.toRow, move.moveHeight);
            movingPart.setImage();
            pieces.add(movingPart);
            movingPart.updatePosition();

        } else {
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

    private static String formatMove(Move move) {
        char fromFile = (char) ('A' + move.fromCol);
        int fromRank = move.fromRow + 1;
        char toFile = (char) ('A' + move.toCol);
        int toRank = move.toRow + 1;
        return String.format("%c%d-%c%d-%d", fromFile, fromRank, toFile, toRank, move.moveHeight);
    }

    private static boolean canCapture(Piece attacker, Piece target) {
        if (attacker instanceof Guard) return true;

        if (attacker instanceof Tower) {
            if (target instanceof Guard) return true;
            if (target instanceof Tower) return attacker.Height >= target.Height;
        }

        return false;
    }

    static Piece findPieceAt(ArrayList<Piece> state, int col, int row) {
        for (Piece p : state) {
            if (p.col == col && p.row == row) return p;
        }
        return null;
    }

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

    private static Piece findPieceByPosition(ArrayList<Piece> list, int col, int row) {
        for (Piece p : list) {
            if (p.col == col && p.row == row) return p;
        }
        return null;
    }

    public static ArrayList<Piece> cloneState(ArrayList<Piece> original) {
        ArrayList<Piece> copy = new ArrayList<>();
        for (Piece p : original) {
            try {
                copy.add((Piece) p.clone());
            } catch (CloneNotSupportedException e) {
                e.printStackTrace();
            }
        }
        return copy;
    }
    public static int checkWinner(ArrayList<Piece> state) {
        boolean redGuardAlive = false;
        boolean blueGuardAlive = false;

        for (Piece piece : state) {
            if (piece instanceof Guard) {
                if (piece.color == GamePanel.RED) {
                    redGuardAlive = true;
                    if (piece.col == 3 && piece.row == 6) return GamePanel.RED; // Red wins
                }
                if (piece.color == GamePanel.BLUE) {
                    blueGuardAlive = true;
                    if (piece.col == 3 && piece.row == 0) return GamePanel.BLUE; // Blue wins
                }
            }
        }

        if (!redGuardAlive) return GamePanel.BLUE;
        if (!blueGuardAlive) return GamePanel.RED;
        return -1; // No winner yet
    }

}
