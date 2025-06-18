package test;

import main.*;
import piece.*;

import java.util.ArrayList;

public class AlphaBetaBenchmark {

    public static class Counter {
        public static long nodes = 0;
    }

    public static void main(String[] args) {
        ArrayList<ArrayList<Piece>> testPositions = new ArrayList<>();
        testPositions.add(MinimaxBenchmark.loadMidPosition());
        testPositions.add(MinimaxBenchmark.loadEndPosition());
        //testPositions.add(MinimaxBenchmark.loadWinningTestPosition());
        //testPositions.add(MinimaxBenchmark.loadTowerRacePosition());
        //testPositions.add(MinimaxBenchmark.loadCustomTestPosition());


        //tests AiPlayer without TimeManagement
        runTransTableFixedDepthTest();

        long totalTimeLimitMillis = 120_000;
        long globalStart = System.currentTimeMillis();
        int testIndex = 1;

        for (ArrayList<Piece> position : testPositions) {
            System.out.println("========== ALPHABETA TEST POSITION " + testIndex + " ==========");
            System.out.println("DEPTH\tSCORE\t\tTIME(ms)\tNODES\t\tBEST MOVE");

            long perPositionStart = System.currentTimeMillis();
            long maxPerPositionMillis = 15_000;

            for (int depth = 1; ; depth++) {
                long now = System.currentTimeMillis();
                if (now - perPositionStart > maxPerPositionMillis || now - globalStart > totalTimeLimitMillis)
                    break;

                Counter.nodes = 0;
                long start = System.currentTimeMillis();
               // MinimaxBenchmark.MinimaxResult result = alphaBetaWithBestMove(position, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, true, GamePanel.RED);
                Move bestMove = AIPlayer.findBestMoveManaged(position, GamePanel.RED);
                int score = Evaluation.evaluate(GameSimulator.simulateMove(position, bestMove), GamePanel.RED);
                MinimaxBenchmark.MinimaxResult result = new MinimaxBenchmark.MinimaxResult(score, bestMove);
                long duration = System.currentTimeMillis() - start;

                String moveStr = (result.bestMove != null) ? MinimaxBenchmark.formatMove(result.bestMove) : "–";
                System.out.printf("DEPTH %d: SCORE = %d, TIME = %d ms, NODES = %,d, BEST MOVE = %s\n",
                        depth, result.score, duration, Counter.nodes, moveStr);
            }

            testIndex++;
        }
    }

    public static MinimaxBenchmark.MinimaxResult alphaBetaWithBestMove(ArrayList<Piece> state, int depth, int alpha, int beta, boolean maximizing, int color) {
        if (depth == 0 || GameSimulator.isGameOver(state)) {
            Counter.nodes++;
            return new MinimaxBenchmark.MinimaxResult(MinimaxBenchmark.evaluate(state, color), null);
        }

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        Move bestMove = null;

        ArrayList<Move> moves = MoveGenerator.generateMoves(state, color);

        for (Move move : moves) {
            ArrayList<Piece> newState = GameSimulator.simulateMove(state, move);
            int score = alphaBetaWithBestMove(newState, depth - 1, alpha, beta, !maximizing, color).score;

            if (maximizing) {
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = move;
                }
                alpha = Math.max(alpha, score);
            } else {
                if (score < bestScore) {
                    bestScore = score;
                    bestMove = move;
                }
                beta = Math.min(beta, score);
            }

            if (beta <= alpha) break;
        }

        return new MinimaxBenchmark.MinimaxResult(bestScore, bestMove);
    }

    //Test without TimeManagement
    public static void runTransTableFixedDepthTest() {
        ArrayList<ArrayList<Piece>> testPositions = new ArrayList<>();
        testPositions.add(MinimaxBenchmark.loadMidPosition());
        testPositions.add(MinimaxBenchmark.loadEndPosition());

        int testIndex = 1;
        for (ArrayList<Piece> position : testPositions) {
            System.out.println("========== TRANSPOSITION TABLE FIXED DEPTH TEST " + testIndex + " ==========");
            System.out.println("DEPTH\tSCORE\tTIME(ms)\tNODES\tBEST MOVE");

            for (int depth = 1; depth <= 5; depth++) {
                Counter.nodes = 0;
                long start = System.currentTimeMillis();

                Move bestMove = AIPlayer.findBestMoveFixedDepth(position, GamePanel.RED, depth);
                int score = Evaluation.evaluate(GameSimulator.simulateMove(position, bestMove), GamePanel.RED);
                long duration = System.currentTimeMillis() - start;
                String moveStr = (bestMove != null) ? MinimaxBenchmark.formatMove(bestMove) : "–";

                System.out.printf("DEPTH %d: SCORE = %d, TIME = %d ms, NODES = %,d, BEST MOVE = %s\n",
                        depth, score, duration, Counter.nodes, moveStr);
            }
            testIndex++;
        }
    }

}
