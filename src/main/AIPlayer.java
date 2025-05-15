package main;

import piece.Piece;

import java.util.ArrayList;

public class AIPlayer {

    private static final int MAX_DEPTH = 3;

    /**
     * Main entry point for the AI to find the best move for the given color.
     */
    public static Move findBestMove(ArrayList<Piece> state, int color) {
        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        ArrayList<Move> allMoves = MoveGenerator.generateMoves(state, color);
        ArrayList<Move> attackMoves = new ArrayList<>();

        // Filter for strong/valid attacking moves
        for (Move move : allMoves) {
            Piece target = findPieceAt(state, move.toCol, move.toRow);
            if (target != null && target.color != color) {
                if (move.piece instanceof piece.Tower && target instanceof piece.Tower) {
                    if (move.moveHeight >= target.Height) {
                        attackMoves.add(move);
                    }
                } else {
                    attackMoves.add(move);
                }
            }
        }

        // Prefer attack moves if any, else consider all moves
        ArrayList<Move> consideredMoves = attackMoves.isEmpty() ? allMoves : attackMoves;

        for (Move move : consideredMoves) {
            ArrayList<Piece> clonedState = deepClone(state);
            ArrayList<Piece> newState = GameSimulator.simulateMove(clonedState, move);

            // Prioritize instant win by reaching enemy base with a guard
            if (move.piece instanceof piece.Guard) {
                if ((move.piece.color == GamePanel.RED && move.toCol == 3 && move.toRow == 6) ||
                        (move.piece.color == GamePanel.BLUE && move.toCol == 3 && move.toRow == 0)) {
                    return move;
                }
            }

            // Heuristic bonuses
            int bonus = 0;
            bonus += detectCapture(state, newState, color) ? 500 : 0;
            bonus += detectStacking(state, newState, color) ? 100 : 0;
            bonus += detectProactiveStacking(state, move) ? 200 : 0;
            bonus += detectTowerKill(move, state) ? 300 : 0;

            // Recursive evaluation using alpha-beta pruning
            int score = bonus + alphaBeta(newState, MAX_DEPTH - 1, alpha, beta, false, color);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    /**
     * Alpha-beta pruning to evaluate a game state recursively.
     */
    private static int alphaBeta(ArrayList<Piece> state, int depth, int alpha, int beta, boolean maximizing, int color) {
        if (depth == 0 || GameSimulator.isGameOver(state)) {
            return Evaluation.evaluate(state, color);
        }

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int nextColor = (color == GamePanel.BLUE) ? GamePanel.RED : GamePanel.BLUE;

        for (Move move : MoveGenerator.generateMoves(state, maximizing ? color : nextColor)) {
            ArrayList<Piece> clonedState = deepClone(state);
            ArrayList<Piece> newState = GameSimulator.simulateMove(clonedState, move);

            int score = alphaBeta(newState, depth - 1, alpha, beta, !maximizing, color);

            if (maximizing) {
                bestScore = Math.max(score, bestScore);
                alpha = Math.max(alpha, score);
            } else {
                bestScore = Math.min(score, bestScore);
                beta = Math.min(beta, score);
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
