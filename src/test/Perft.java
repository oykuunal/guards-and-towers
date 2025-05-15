package test;

import main.*;
import piece.*;

import java.util.ArrayList;

public class Perft {

    public static class Counter {
        public static long nodes = 0;
    }

    public static void main(String[] args) {
        ArrayList<Piece> startPosition = createInitialPosition();
        long timeLimitMillis = 120_000;
        long globalStart = System.currentTimeMillis();

        System.out.println("ALPHA-BETA (Time-Limited)");
        System.out.println("DEPTH\tSCORE\t\tTIME(ms)\tNODES\t\tBEST MOVE");

        for (int depth = 1; ; depth++) {
            long now = System.currentTimeMillis();
            Counter.nodes = 0;
            if (now - globalStart > timeLimitMillis) break;

            long start = System.currentTimeMillis();
            int bestScore = Integer.MIN_VALUE;
            Move bestMove = null;
            boolean completed = true;

            ArrayList<Move> moves = MoveGenerator.generateMoves(startPosition, GamePanel.RED);
            try {
                for (Move move : moves) {
                    if (System.currentTimeMillis() - globalStart > timeLimitMillis) {
                        completed = false;
                        throw new RuntimeException("Time up");
                    }

                    ArrayList<Piece> newState = GameSimulator.simulateMove(startPosition, move);
                    int score = alphaBeta(newState, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE,
                            false, GamePanel.RED, globalStart, timeLimitMillis);

                    if (score > bestScore) {
                        bestScore = score;
                        bestMove = move;
                    }
                }
            } catch (RuntimeException e) {
                completed = false;
            }

            long duration = System.currentTimeMillis() - start;
            if (completed) {
                String moveStr = (bestMove != null) ? formatMove(bestMove) : "–";
                System.out.printf("DEPTH %d: SCORE = %d, TIME = %d ms, NODES = %,d, BEST MOVE = %s\n",
                        depth, bestScore, duration, Counter.nodes, moveStr);
            } else {
                System.out.printf("DEPTH %d: TIME LIMIT REACHED (%d ms), NODES = %,d → INCOMPLETE\n",
                        depth, duration, Counter.nodes);
                break;
            }
        }
    }

    public static int alphaBeta(ArrayList<Piece> state, int depth, int alpha, int beta, boolean maximizing, int rootColor, long globalStart, long timeLimit) {
        if (System.currentTimeMillis() - globalStart > timeLimit)
            throw new RuntimeException("Time up");
        Counter.nodes++;
        if (depth == 0 || GameSimulator.isGameOver(state)) {
            return evaluate(state, rootColor);
        }

        int color = maximizing ? rootColor : 1 - rootColor;
        int best = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        ArrayList<Move> moves = MoveGenerator.generateMoves(state, color);

        for (Move move : moves) {
            ArrayList<Piece> newState = GameSimulator.simulateMove(state, move);
            int score = alphaBeta(newState, depth - 1, alpha, beta, !maximizing, rootColor, globalStart, timeLimit);

            if (maximizing) {
                best = Math.max(best, score);
                alpha = Math.max(alpha, best);
            } else {
                best = Math.min(best, score);
                beta = Math.min(beta, best);
            }

            if (beta <= alpha) break;
        }

        return best;
    }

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

    public static String formatMove(Move move) {
        char fromFile = (char) ('A' + move.fromCol);
        int fromRank = move.fromRow + 1;
        char toFile = (char) ('A' + move.toCol);
        int toRank = move.toRow + 1;
        return String.format("%c%d-%c%d-%d", fromFile, fromRank, toFile, toRank, move.moveHeight);
    }

    public static ArrayList<Piece> createInitialPosition() {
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
}
