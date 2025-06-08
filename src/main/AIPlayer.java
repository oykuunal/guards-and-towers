package main;

import piece.Piece;

import java.util.ArrayList;

public class AIPlayer {

    private static final int MAX_DEPTH = 10;
    private static Move[] pvArray = new Move[(MAX_DEPTH * MAX_DEPTH + MAX_DEPTH) / 2];

    private static void movcpy(Move[] target, Move[] source, int startTarget, int startSource, int length) {
        for (int i = 0; i < length; i++) {
            target[startTarget + i] = source[startSource + i];
        }
    }

    /**
     * Main entry point for the AI to find the best move for the given color.
     */
    public static Move findBestMove(ArrayList<Piece> state, int color) {
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int depth = MAX_DEPTH;
        int ply = 0;
        int pvIndex = 0;
        boolean maximizing = true;

        // Call the new alphaBeta method to fill pvArray
        alphaBeta(state, depth, alpha, beta, maximizing, color, ply, pvIndex);

        // Return the best move from principal variation
        return pvArray[0];
    }

    /**
     * Alpha-beta pruning to evaluate a game state recursively.
     */
    public static int alphaBeta(ArrayList<Piece> state, int depth, int alpha, int beta, boolean maximizing, int color, int ply, int pvIndex) {
        if (depth == 0 || GameSimulator.isGameOver(state)) {
            return Evaluation.evaluate(state, color);
        }

        pvArray[pvIndex] = null; // no PV yet
        int pvNextIndex = pvIndex + MAX_DEPTH - ply;

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int nextColor = (color == GamePanel.BLUE) ? GamePanel.RED : GamePanel.BLUE;

        for (Move move : MoveGenerator.generateMoves(state, maximizing ? color : nextColor)) {
            ArrayList<Piece> clonedState = deepClone(state);
            ArrayList<Piece> newState = GameSimulator.simulateMove(clonedState, move);

            int score = alphaBeta(newState, depth - 1, -beta, -alpha, !maximizing, color, ply + 1, pvNextIndex);
            score = -score;

            if (maximizing) {
                if (score > bestScore) {
                    bestScore = score;
                }
                if (score > alpha) {
                    alpha = score;
                    pvArray[pvIndex] = move;
                    movcpy(pvArray, pvArray, pvIndex + 1, pvNextIndex, MAX_DEPTH - ply - 1);
                }
            } else {
                if (score < bestScore) {
                    bestScore = score;
                }
                if (score < beta) {
                    beta = score;
                    pvArray[pvIndex] = move;
                    movcpy(pvArray, pvArray, pvIndex + 1, pvNextIndex, MAX_DEPTH - ply - 1);
                }
            }

            if (beta <= alpha) break; // pruning
        }

        return bestScore;
    }
    /**
     * Utility method to deep clone the list of pieces.
     */
    private static ArrayList<Piece> deepClone(ArrayList<Piece> original) {
        ArrayList<Piece> clone = new ArrayList<>();
        for (Piece p : original) {
            try {
                clone.add((Piece) p.clone());
            } catch (CloneNotSupportedException e) {
                e.printStackTrace();
            }
        }
        return clone;
    }

    /**
     * Detects whether a piece was captured.
     */
    private static boolean detectCapture(ArrayList<Piece> before, ArrayList<Piece> after, int color) {
        int opponentBefore = 0, opponentAfter = 0;
        for (Piece p : before) if (p.color != color) opponentBefore++;
        for (Piece p : after) if (p.color != color) opponentAfter++;
        return opponentAfter < opponentBefore;
    }

    /**
     * Detects if stacking (merging) of towers occurred.
     */
    private static boolean detectStacking(ArrayList<Piece> before, ArrayList<Piece> after, int color) {
        int towersBefore = 0, towersAfter = 0;
        for (Piece p : before) if (p.color == color && p instanceof piece.Tower) towersBefore++;
        for (Piece p : after) if (p.color == color && p instanceof piece.Tower) towersAfter++;
        return towersAfter < towersBefore;
    }

    /**
     * Detects proactive stacking: a tower moved to another friendly tower's square.
     */
    private static boolean detectProactiveStacking(ArrayList<Piece> state, Move move) {
        if (!(move.piece instanceof piece.Tower)) return false;

        for (Piece p : state) {
            if (p != move.piece &&
                    p instanceof piece.Tower &&
                    p.color == move.piece.color &&
                    p.col == move.toCol &&
                    p.row == move.toRow) {
                return true;
            }
        }
        return false;
    }

    /**
     * Detects if a tower kills a weaker or equal-height enemy tower.
     */
    private static boolean detectTowerKill(Move move, ArrayList<Piece> state) {
        Piece target = null;
        for (Piece p : state) {
            if (p.col == move.toCol && p.row == move.toRow) {
                target = p;
                break;
            }
        }

        return target instanceof piece.Tower &&
                move.piece instanceof piece.Tower &&
                target.color != move.piece.color &&
                move.piece.Height >= target.Height;
    }

    /**
     * Finds a piece located at the given board coordinates.
     */
    private static Piece findPieceAt(ArrayList<Piece> state, int col, int row) {
        for (Piece p : state) {
            if (p.col == col && p.row == row) return p;
        }
        return null;
    }
}
