package main;

import piece.Guard;
import piece.Piece;
import piece.Tower;

import java.util.ArrayList;

public class Evaluation {

    public static int evalCalls = 0;

    private static final int[][] TOWER_PST = {
            {10, 15, 20, 20, 20, 15, 10},
            {15, 25, 30, 30, 30, 25, 15},
            {20, 30, 40, 40, 40, 30, 20},
            {20, 30, 40, 50, 40, 30, 20},
            {20, 30, 40, 40, 40, 30, 20},
            {15, 25, 30, 30, 30, 25, 15},
            {10, 15, 20, 20, 20, 15, 10},
    };

    public static int evaluate(ArrayList<Piece> state, int color) {
        evalCalls++;
        int score = 0;

        Piece myGuard = null;
        Piece opponentGuard = null;
        int myPieces = 0;
        int opponentPieces = 0;
        int totalTowerHeight = 0;

        for (Piece p : state) {
            if (p.color == color) {
                myPieces++;
                if (p instanceof Guard) myGuard = p;
                if (p instanceof Tower) totalTowerHeight += p.Height;
            } else {
                opponentPieces++;
                if (p instanceof Guard) opponentGuard = p;
            }
        }

        if (myGuard == null || myPieces == 0) return Integer.MIN_VALUE + 1;
        if (opponentGuard == null || opponentPieces == 0) return Integer.MAX_VALUE;

        for (Piece p : state) {
            int value = 0;

            if (p instanceof Guard) {
                value = 1000;
                int forward = (p.color == GamePanel.BLUE) ? (6 - p.row) : p.row;
                value += forward * 20;

                if (p.color == color && opponentGuard != null) {
                    int distToGoal = Math.abs(p.row - ((color == GamePanel.BLUE) ? 0 : 6));
                    value += (6 - distToGoal) * 40;
                }
            }

            if (p instanceof Tower) {
                value = 100 * p.Height;
                value += TOWER_PST[p.row][p.col];
                if (p.col >= 2 && p.col <= 4 && p.row >= 2 && p.row <= 4) value += 20;

                if (opponentGuard != null && (p.row == opponentGuard.row || p.col == opponentGuard.col)) {
                    value += 40;
                }
            }

            if (p.color == color) score += value;
            else score -= value;
        }

        // Guard Safety & Local Control
        if (myGuard != null) {
            int allies = 0, enemies = 0;
            for (Piece p : state) {
                int dist = Math.abs(p.col - myGuard.col) + Math.abs(p.row - myGuard.row);
                if (dist == 1) {
                    if (p.color == color && p != myGuard) allies++;
                    if (p.color != color) enemies++;
                }
            }
            score += 50 * allies - 60 * enemies - 25 * Math.max(0, allies - 2);
        }

        // Detect if own pieces are exposed (orthogonal only)
        for (Piece p : state) {
            if (p.color == color) {
                if (isThreatened(p, state)) score -= (p instanceof Guard) ? 300 : 100;
            }
        }

        // Mobility
        ArrayList<Move> myMoves = MoveGenerator.generateMoves(GameSimulator.cloneState(state), color);
        ArrayList<Move> enemyMoves = MoveGenerator.generateMoves(GameSimulator.cloneState(state), 1 - color);

        score += myMoves.size() * 3;
        score -= enemyMoves.size() * 2;

        // Early game: Encourage building towers
        if (totalTowerHeight < 6) score += 100;

        // Endgame proximity bonus
        if (totalTowerHeight < 5 && myGuard != null && opponentGuard != null) {
            int dist = Math.abs(myGuard.col - opponentGuard.col) + Math.abs(myGuard.row - opponentGuard.row);
            score += (6 - dist) * 20;
        }

        return score;
    }

    private static boolean isThreatened(Piece piece, ArrayList<Piece> state) {
        for (Piece enemy : state) {
            if (enemy.color != piece.color) {
                int dx = Math.abs(enemy.col - piece.col);
                int dy = Math.abs(enemy.row - piece.row);
                if ((dx == 0 || dy == 0) && dx + dy != 0) return true;
            }
        }
        return false;
    }
}
