package test;

import main.*;
import piece.*;
import java.util.ArrayList;

public class MinimaxBenchmark {

    // Counter for total nodes visited during Minimax
    public static class Counter {
        public static long nodes = 0;
    }

    /**
     * Runs a timed benchmark for the Minimax algorithm (without alpha-beta pruning).
     */
    public static void main(String[] args) {
        benchmarkEvaluationFunction();
        ArrayList<ArrayList<Piece>> testPositions = new ArrayList<>();
        testPositions.add(loadStartPosition());
        //testPositions.add(loadWinningTestPosition());
        //testPositions.add(loadCustomTestPosition());
        //testPositions.add(loadTowerRacePosition());

        long totalTimeLimitMillis = 120_000; // 2 minutes overall
        long globalStart = System.currentTimeMillis();

        int testIndex = 1;

        for (ArrayList<Piece> startPosition : testPositions) {
            System.out.println("========== TEST POSITION " + testIndex + " ==========");
            System.out.println("DEPTH\tSCORE\t\tTIME(ms)\tNODES\t\tBEST MOVE");

            long perPositionStart = System.currentTimeMillis();
            long maxPerPositionMillis = 20_000; // 20 seconds per position

            for (int depth = 1; ; depth++) {
                long now = System.currentTimeMillis();

                if (now - perPositionStart > maxPerPositionMillis || now - globalStart > totalTimeLimitMillis)
                    break;

                Counter.nodes = 0;
                long start = System.currentTimeMillis();
                MinimaxResult result = minimaxWithBestMove(startPosition, depth, true, GamePanel.RED);
                long duration = System.currentTimeMillis() - start;

                String moveStr = (result.bestMove != null) ? formatMove(result.bestMove) : "–";
                System.out.printf("DEPTH %d: SCORE = %d, TIME = %d ms, NODES = %,d, BEST MOVE = %s\n",
                        depth, result.score, duration, Counter.nodes, moveStr);
            }

            testIndex++;
        }
    }



    /**
     * Standard Minimax algorithm without alpha-beta pruning.
     * Returns the best move and its evaluation score.
     */
    public static MinimaxResult minimaxWithBestMove(ArrayList<Piece> state, int depth, boolean maximizing, int color) {
        if (depth == 0 || GameSimulator.isGameOver(state)) {
            Counter.nodes++;
            //System.out.printf("Leaf node reached. Total nodes: %d\n", Counter.nodes);
            return new MinimaxResult(evaluate(state, color), null);
        }

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        Move bestMove = null;

        ArrayList<Move> moves = MoveGenerator.generateMoves(state, color);
        //System.out.printf("Depth %d | Color %s | Generated %d moves\n", depth,
        //        (color == GamePanel.RED ? "RED" : "BLUE"), moves.size());

        for (Move move : moves) {
        //    System.out.println("Exploring move: " + formatMove(move));
            ArrayList<Piece> newState = GameSimulator.simulateMove(state, move);
            int score = minimaxWithBestMove(newState, depth - 1, !maximizing, color).score;

            if ((maximizing && score > bestScore) || (!maximizing && score < bestScore)) {
                bestScore = score;
                bestMove = move;
            }
        }

        return new MinimaxResult(bestScore, bestMove);
    }

    /**
     * Simple evaluation function for benchmarking purposes.
     * Rewards forward Guards and high Towers, penalizes opponent pieces.
     */
    public static int evaluate(ArrayList<Piece> state, int color) {
        int score = 0;
        for (Piece p : state) {
            if (p.color == color) {
                if (p instanceof Guard) {
                    int forward = (color == GamePanel.BLUE) ? (6 - p.row) : p.row;
                    score += 100 + forward * 10;
                } else if (p instanceof Tower) {
                    score += p.Height * 20;
                }
            } else {
                score -= 30;
            }
        }
        return score;
    }

    /**
     * Formats a move in human-readable form, e.g., A2-B2-1
     */
    public static String formatMove(Move move) {
        char fromFile = (char) ('A' + move.fromCol);
        int fromRank = move.fromRow + 1;
        char toFile = (char) ('A' + move.toCol);
        int toRank = move.toRow + 1;
        return String.format("%c%d-%c%d-%d", fromFile, fromRank, toFile, toRank, move.moveHeight);
    }

    /**
     * Sets up the initial board position (identical to GamePanel's setup).
     */
    public static ArrayList<Piece> loadStartPosition() {
        ArrayList<Piece> pieces = new ArrayList<>();
        pieces.add(new Guard(GamePanel.BLUE, 3, 6));
        pieces.add(new Tower(GamePanel.BLUE, 0, 6, 1));
        pieces.add(new Tower(GamePanel.BLUE, 1, 6, 1));
        pieces.add(new Tower(GamePanel.BLUE, 2, 5, 1));
        pieces.add(new Tower(GamePanel.BLUE, 3, 4, 1));
        pieces.add(new Tower(GamePanel.BLUE, 4, 5, 1));
        pieces.add(new Tower(GamePanel.BLUE, 5, 6, 1));
        pieces.add(new Tower(GamePanel.BLUE, 6, 6, 1));

        pieces.add(new Guard(GamePanel.RED, 3, 0));
        pieces.add(new Tower(GamePanel.RED, 0, 0, 1));
        pieces.add(new Tower(GamePanel.RED, 1, 0, 1));
        pieces.add(new Tower(GamePanel.RED, 2, 1, 1));
        pieces.add(new Tower(GamePanel.RED, 3, 2, 1));
        pieces.add(new Tower(GamePanel.RED, 4, 1, 1));
        pieces.add(new Tower(GamePanel.RED, 5, 0, 1));
        pieces.add(new Tower(GamePanel.RED, 6, 0, 1));
        return pieces;
    }

    /**
     * Stores the result of a minimax search: best score and move.
     */
    public static class MinimaxResult {
        public int score;
        public Move bestMove;

        public MinimaxResult(int score, Move bestMove) {
            this.score = score;
            this.bestMove = bestMove;
        }
    }

    public static ArrayList<Piece> loadWinningTestPosition() {
        ArrayList<Piece> pieces = new ArrayList<>();
        // Red Guard one move from victory
        pieces.add(new Guard(GamePanel.RED, 3, 5));
        pieces.add(new Guard(GamePanel.BLUE, 3, 6));
        return pieces;
    }

    public static ArrayList<Piece> loadTowerRacePosition() {
        ArrayList<Piece> pieces = new ArrayList<>();
        pieces.add(new Guard(GamePanel.RED, 3, 0));
        pieces.add(new Guard(GamePanel.BLUE, 3, 6));
        pieces.add(new Tower(GamePanel.RED, 1, 2, 3));
        pieces.add(new Tower(GamePanel.BLUE, 5, 4, 3));
        return pieces;
    }
    public static ArrayList<Piece> loadCustomTestPosition() {
        ArrayList<Piece> pieces = new ArrayList<>();

        // Row 0: 3RG3 → col 3 = Red Guard, col 4 = Red Tower
        pieces.add(new Guard(GamePanel.RED, 3, 0));
        pieces.add(new Tower(GamePanel.RED, 4, 0, 1));

        // Row 1: 2b11b12 → col 2 = Blue Tower, col 5 = Blue Tower
        pieces.add(new Tower(GamePanel.BLUE, 2, 1, 1));
        pieces.add(new Tower(GamePanel.BLUE, 5, 1, 1));

        // Row 5: 5b11 → col 5 = Blue Tower
        pieces.add(new Tower(GamePanel.BLUE, 5, 5, 1));

        // Row 6: 4BG2 → col 4 = Blue Guard, col 5 = Blue Tower
        pieces.add(new Guard(GamePanel.BLUE, 4, 6));
        pieces.add(new Tower(GamePanel.BLUE, 5, 6, 1));

        return pieces;
    }
    public static void benchmarkEvaluationFunction() {
        ArrayList<ArrayList<Piece>> testPositions = new ArrayList<>();
        testPositions.add(loadStartPosition());
        testPositions.add(loadWinningTestPosition());
        testPositions.add(loadCustomTestPosition());
        testPositions.add(loadTowerRacePosition());

        int repetitions = 10_000;
        int testIndex = 1;

        for (ArrayList<Piece> position : testPositions) {
            long start = System.nanoTime();
            int totalScore = 0;

            for (int i = 0; i < repetitions; i++) {
                totalScore += evaluate(position, GamePanel.RED); // or BLUE
            }

            long duration = System.nanoTime() - start;
            double avgTimeMicros = duration / 1_000.0 / repetitions;

            System.out.printf("Test Position %d → Total evals: %d | Avg time: %.2f µs | Example score: %d\n",
                    testIndex, repetitions, avgTimeMicros, totalScore / repetitions);
            testIndex++;
        }
    }


}
