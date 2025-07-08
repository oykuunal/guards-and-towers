package main;

import piece.Piece;
import test.AlphaBetaBenchmark;
import piece.*;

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

     * Find the best move according to priority:
     * 1. Attack opponent Guard
     * 2. Attack opponent's piece safely
     * 3. Build or stack Towers
     * 4. Escape from danger
     * 5. Fallback move
     */
    public static Move findBestMoveManaged(ArrayList<Piece> state, int color) {
        Move guardEscape = null;
        Move pieceEscape = null;
        Move bestAttackGuard = null;
        Move safeAttack = null;
        Move earlyTowerMove = null;
        Move goodTowerMove = null;
        Move safeFallback = null;
        Move riskyFallback = null;

        ArrayList<Move> allMoves = MoveGenerator.generateMoves(state, color);
        int phase = evaluateGamePhase(state);

        for (Move move : allMoves) {
            Piece target = findPieceAt(state, move.toCol, move.toRow);
            boolean inDangerBefore = isDangerousPosition(state, move.fromCol, move.fromRow, color);

            ArrayList<Piece> clonedState = deepClone(state);
            ArrayList<Piece> newState = GameSimulator.simulateMove(clonedState, move);

            boolean inDangerAfter = isDangerousPosition(newState, move.toCol, move.toRow, color);


            // 1. Guard escape from danger
            if (move.piece instanceof Guard && inDangerBefore && !inDangerAfter) {
                guardEscape = move;
                continue;
            }

            // 2. Attack opponent Guard (avoid danger)
            if (target instanceof Guard && target.color != color && !inDangerAfter) {
                bestAttackGuard = move;
                continue;
            }
            // 3. Other pieces escape from danger if possible
            if (inDangerBefore && !inDangerAfter && !(move.piece instanceof Guard)) {
                pieceEscape = move;
                continue;
            }

            // 4. Safe attack on opponent pieces (with valid tower attack conditions)
            if (target != null && target.color != color && !inDangerAfter) {
                if (move.piece instanceof Tower) {
                    int dx = Math.abs(move.fromCol - move.toCol);
                    int dy = Math.abs(move.fromRow - move.toRow);
                    int dist = dx + dy;

                    // Check if the distance is within attack range
                    if (dist <= move.piece.Height) {
                        if (target instanceof Tower) {
                            if (move.piece.Height >= target.Height) {
                                safeAttack = move;
                                continue;
                            }
                        } else {
                            // Attacking a Guard
                            safeAttack = move;
                            continue;
                        }
                    }
                } else {
                    // For non-Tower pieces
                    safeAttack = move;
                    continue;
                }
            }


            // 5. Early game: promote tower movement forward
            if (phase == 0 && move.piece instanceof Tower && !inDangerAfter) {
                boolean movingForward = (color == GamePanel.RED && move.toRow > move.fromRow) ||
                        (color == GamePanel.BLUE && move.toRow < move.fromRow);

                if (movingForward) {
                    earlyTowerMove = move;
                    continue;
                }
            }

            // 6. Tower stacking/center building safely
            if (move.piece instanceof Tower && !inDangerAfter) {
                boolean stacking = detectProactiveStacking(state, move);
                boolean centerField = move.toCol >= 2 && move.toCol <= 4 && move.toRow >= 2 && move.toRow <= 4;

                if (stacking || centerField) {
                    goodTowerMove = move;
                    continue;
                }
            }

            // 7. Safe fallback
            if (!inDangerAfter) {
                safeFallback = move;
                continue;
            }

            // 8. Risky fallback
            riskyFallback = move;

        }
        // Reactive defense: attack enemy that is threatening our piece
        for (Piece ally : state) {
            if (ally.color != color) continue;
            if (!isDangerousPosition(state, ally.col, ally.row, color)) continue;

            for (Move move : allMoves) {
                Piece target = findPieceAt(state, move.toCol, move.toRow);
                if (target == null || target.color == color) continue;

                // Can this move kill a piece threatening our endangered ally?
                ArrayList<Piece> simState = deepClone(state);
                ArrayList<Piece> newSimState = GameSimulator.simulateMove(simState, move);

                boolean stillThreatens = isThreateningPiece(newSimState, ally.col, ally.row, color);
                boolean safeAfter = !isDangerousPosition(newSimState, move.toCol, move.toRow, color);

                if (!stillThreatens && safeAfter) {
                    return move;
                }
            }
        }

// Prio: Guard escape > Attack Guard > Safe Attack > Early Towers > Other Piece escape > Good Towers > Safe Fallback > Risky Move
        if (guardEscape != null) return guardEscape;
        if (bestAttackGuard != null) return bestAttackGuard;
        if (safeAttack != null) return safeAttack;
        if (earlyTowerMove != null) return earlyTowerMove;
        if (pieceEscape != null) return pieceEscape;
        if (goodTowerMove != null) return goodTowerMove;
        if (safeFallback != null) return safeFallback;
        if (riskyFallback != null) return riskyFallback;

        return null;
    }


    private static boolean detectCapture(ArrayList<Piece> before, ArrayList<Piece> after, int color) {
        int opponentBefore = 0, opponentAfter = 0;
        for (Piece p : before) if (p.color != color) opponentBefore++;
        for (Piece p : after) if (p.color != color) opponentAfter++;
        return opponentAfter < opponentBefore;
    }

    private static boolean detectStacking(ArrayList<Piece> before, ArrayList<Piece> after, int color) {
        int towersBefore = 0, towersAfter = 0;
        for (Piece p : before) if (p.color == color && p instanceof Tower) towersBefore++;
        for (Piece p : after) if (p.color == color && p instanceof Tower) towersAfter++;
        return towersAfter < towersBefore;
    }

    private static boolean detectTowerKill(Move move, ArrayList<Piece> state) {
        Piece target = findPieceAt(state, move.toCol, move.toRow);
        return target instanceof Tower &&
                move.piece instanceof Tower &&
                target.color != move.piece.color &&
                move.moveHeight >= target.Height;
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

    protected static boolean isDangerousPosition(ArrayList<Piece> state, int col, int row, int color) {
        for (Piece enemy : state) {
            if (enemy.color != color) {
                ArrayList<Move> enemyMoves = MoveGenerator.generateMoves(state, enemy.color);
                for (Move m : enemyMoves) {
                    if (m.toCol == col && m.toRow == row) {
                        return true;
                    }
                }
            }
        }
        return false;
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
        if (totalPieces >= 14) return 0;      // Early-game
        else if (totalPieces >= 10) return 1; // Mid-game
        else return 2;                        // End-game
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
    protected static ArrayList<Piece> deepClone(ArrayList<Piece> original) {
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

            if (beta <= alpha) break;
        }

        return bestScore;
    }

    /**
     * Detects proactive stacking: a tower moved to another friendly tower's square.
     */
    protected static boolean detectProactiveStacking(ArrayList<Piece> state, Move move) {
        if (!(move.piece instanceof Tower)) return false;
        for (Piece p : state) {
            if (p != move.piece && p instanceof Tower && p.color == move.piece.color && p.col == move.toCol && p.row == move.toRow) {
                return true;
            }
        }
        return false;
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
    private static boolean isThreateningPiece(ArrayList<Piece> state, int col, int row, int friendlyColor) {
        for (Piece p : state) {
            if (p.color != friendlyColor) {
                ArrayList<Move> enemyMoves = MoveGenerator.generateMoves(state, p.color);
                for (Move m : enemyMoves) {
                    if (m.toCol == col && m.toRow == row) return true;
                }
            }
        }
        return false;
    }

}