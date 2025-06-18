package main;

import piece.Piece;
import test.AlphaBetaBenchmark;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class AIPlayer {

    private static final int MAX_DEPTH = 10;
    private static final int MAX_TABLE_SIZE = 10000;
    private static Move[] pvArray = new Move[(MAX_DEPTH * MAX_DEPTH + MAX_DEPTH) / 2];

    private static final Map<Long, Integer> transpositionTable = new LinkedHashMap<>(MAX_TABLE_SIZE, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Integer> eldest) {
            return size() > MAX_TABLE_SIZE;
        }
    };

    private static void movcpy(Move[] target, Move[] source, int startTarget, int startSource, int length) {
        for (int i = 0; i < length; i++) {
            target[startTarget + i] = source[startSource + i];
        }
    }

    /**
     * Main entry point for the AI to find the best move for the given color.
     */
    public static Move findBestMoveManaged(ArrayList<Piece> state, int color) {
        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        int phase = evaluateGamePhase(state);
        int complexity = estimateComplexity(state, color);
        long timeLimit = allocateTimePerMove(state, color, phase, 10); // estimated 10 moves left

        System.out.println("[Zeitmanagement] Phase = " + phase + ", Complexity = " + complexity + ", Allocated TimeLimit (ms) = " + (timeLimit / 1_000_000));

        long startTime = System.nanoTime();
        int maxDepth = 1;

        while (System.nanoTime() - startTime < timeLimit) {
            Move currentBest = null;
            int currentBestScore = Integer.MIN_VALUE;

            ArrayList<Move> allMoves = MoveGenerator.generateMoves(state, color);
            ArrayList<Move> attackMoves = new ArrayList<>();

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

            ArrayList<Move> consideredMoves = attackMoves.isEmpty() ? allMoves : attackMoves;

            for (Move move : consideredMoves) {
                if (System.nanoTime() - startTime >= timeLimit * 0.9) break;

                ArrayList<Piece> clonedState = deepClone(state);
                ArrayList<Piece> newState = GameSimulator.simulateMove(clonedState, move);

                int bonus = 0;
                bonus += detectCapture(state, newState, color) ? 500 : 0;
                bonus += detectStacking(state, newState, color) ? 100 : 0;
                bonus += detectProactiveStacking(state, move) ? 200 : 0;
                bonus += detectTowerKill(move, state) ? 300 : 0;

                long deadlineTime = startTime + timeLimit;
                int score = alphaBeta(newState, maxDepth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false, color, deadlineTime);
                score += bonus;

                if (score > currentBestScore) {
                    currentBestScore = score;
                    currentBest = move;
                }

                if (System.nanoTime() - startTime >= timeLimit * 0.95) break;
            }

            if (System.nanoTime() - startTime < timeLimit && currentBest != null) {
                bestMove = currentBest;
                bestScore = currentBestScore;
            }

            maxDepth++;
        }

        return bestMove;
    }

    public static int estimateComplexity(ArrayList<Piece> state, int color) {
        int moveCount = MoveGenerator.generateMoves(state, color).size();
        int pieceCount = 0;

        for (Piece piece : state) {
            if (piece.color == color) {
                pieceCount++;
            }
        }

        return moveCount + pieceCount;
    }

    private static long allocateTimePerMove(ArrayList<Piece> state, int color, int phase, int estimatedMovesLeft) {
        long totalTime;
        if (phase == 0) totalTime = 60_000_000_000L;
        else if (phase == 1) totalTime = 30_000_000_000L;
        else totalTime = 20_000_000_000L;

        int complexity = estimateComplexity(state, color);

        double multiplier;
        if (complexity < 10) multiplier = 0.5;
        else if (complexity < 20) multiplier = 1.0;
        else multiplier = 1.5;

        long baseTime = totalTime / estimatedMovesLeft;
        long allocatedTime = (long)(baseTime * multiplier);

        return Math.min(allocatedTime, 2_500_000_000L); // max 2.5s per move
    }

    public static int evaluateGamePhase(ArrayList<Piece> state) {
        int totalPieces = state.size();
        if (totalPieces >= 20) return 0;      // Early game
        else if (totalPieces >= 10) return 1; // Mid game
        else return 2;                        // End game
    }


    /**
     * Alpha-beta pruning to evaluate a game state recursively.
     */
    private static int alphaBeta(ArrayList<Piece> state, int depth, int alpha, int beta, boolean maximizing, int color, long deadlineTime) {
        AlphaBetaBenchmark.Counter.nodes++; // direkt am Anfang jeder alphaBeta-Methode

        if (System.nanoTime() > deadlineTime) {
            return Evaluation.evaluate(state, color);
        }

        long hash = ZobristHasher.hash(state);
        if (transpositionTable.containsKey(hash)) {
            return transpositionTable.get(hash);
        }

        if (depth == 0 || GameSimulator.isGameOver(state)) {
            int eval = Evaluation.evaluate(state, color);
            transpositionTable.put(hash, eval);
            return eval;
        }

        if (depth >= 3 && maximizing) {
            int nullEval = alphaBeta(state, depth - 2, alpha, beta, false, color, deadlineTime);
            if (nullEval >= beta) {
                return nullEval;
            }
        }

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int nextColor = (color == GamePanel.BLUE) ? GamePanel.RED : GamePanel.BLUE;

        for (Move move : MoveGenerator.generateMoves(state, maximizing ? color : nextColor)) {
            ArrayList<Piece> clonedState = deepClone(state);
            ArrayList<Piece> newState = GameSimulator.simulateMove(clonedState, move);

            int score = alphaBeta(newState, depth - 1, alpha, beta, !maximizing, color, deadlineTime);

            if (maximizing) {
                bestScore = Math.max(score, bestScore);
                alpha = Math.max(alpha, score);
            } else {
                bestScore = Math.min(score, bestScore);
                beta = Math.min(beta, score);
            }

            if (beta <= alpha) break;
        }

        transpositionTable.put(hash, bestScore);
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

    //TranspositionTable without TimeManagement for Testing

    /**
     * Find the best move using a fixed search depth (no time management) and transposition table.
     */
    public static Move findBestMoveFixedDepth(ArrayList<Piece> state, int color, int depth) {
        pvArray = new Move[(MAX_DEPTH * MAX_DEPTH + MAX_DEPTH) / 2]; // reset PV array
        transpositionTable.clear(); // Optionally clear TT before each search

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int ply = 0;
        int pvIndex = 0;
        boolean maximizing = true;

        alphaBetaFixedDepth(state, depth, alpha, beta, maximizing, color, ply, pvIndex);

        return pvArray[0];
    }

    /**
     * Alpha-beta with fixed depth and transposition table. No time check!
     */
    private static int alphaBetaFixedDepth(ArrayList<Piece> state, int depth, int alpha, int beta, boolean maximizing, int color, int ply, int pvIndex) {
        test.AlphaBetaBenchmark.Counter.nodes++; // For benchmarking node count

        // 1. Transposition Table Lookup (Hash)
       long hash = ZobristHasher.hash(state); // Wenn du einen eigenen Hash verwendest, dann anpassen!
        if (transpositionTable.containsKey(hash)) {
            return transpositionTable.get(hash);
        }

        // 2. Leaf node / Game Over
        if (depth == 0 || GameSimulator.isGameOver(state)) {
            int eval = Evaluation.evaluate(state, color);
            transpositionTable.put(hash, eval); // Store result
            return eval;
        }

        // 3. Standard Alpha-Beta-Pruning
        pvArray[pvIndex] = null; // no PV yet
        int pvNextIndex = pvIndex + MAX_DEPTH - ply;

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int nextColor = (color == GamePanel.BLUE) ? GamePanel.RED : GamePanel.BLUE;

        for (Move move : MoveGenerator.generateMoves(state, maximizing ? color : nextColor)) {
            ArrayList<Piece> clonedState = deepClone(state);
            ArrayList<Piece> newState = GameSimulator.simulateMove(clonedState, move);

            int score = alphaBetaFixedDepth(newState, depth - 1, -beta, -alpha, !maximizing, color, ply + 1, pvNextIndex);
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

            if (beta <= alpha) break;
        }

        transpositionTable.put(hash, bestScore); // Store in TT
        return bestScore;
    }


}
