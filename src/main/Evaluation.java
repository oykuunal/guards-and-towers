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

        boolean opponentGuardAlive = false;
        boolean myGuardAlive = false;

        int myPieceCount = 0;
        int opponentPieceCount = 0;

        Piece myGuard = null;
        Piece opponentGuard = null;

        int totalTowerHeight = 0;

        for (Piece p : state) {
            if (p.color == color) {
                myPieceCount++;
                if (p instanceof Guard) {
                    myGuardAlive = true;
                    myGuard = p;
                }
                if (p instanceof Tower) {
                    totalTowerHeight += p.Height;
                }
            } else {
                opponentPieceCount++;
                if (p instanceof Guard) {
                    opponentGuardAlive = true;
                    opponentGuard = p;
                }
            }
        }

        if (!myGuardAlive || myPieceCount == 0) return Integer.MIN_VALUE + 1;
        if (!opponentGuardAlive || opponentPieceCount == 0) return Integer.MAX_VALUE;

        for (Piece p : state) {
            int value = 0;

            if (p instanceof Guard) {
                value = 1000;
                int forward = (p.color == GamePanel.BLUE) ? (6 - p.row) : p.row;
                value += forward * 20;

                if (p.color == color && opponentGuard != null) {
                    int distToGoal = Math.abs(p.row - ((color == GamePanel.BLUE) ? 0 : 6));
                    value += (6 - distToGoal) * 30;
                }
            }

            if (p instanceof Tower) {
                value = 100 * p.Height;
                if (p.col >= 2 && p.col <= 4 && p.row >= 2 && p.row <= 4) value += 25;
                value += TOWER_PST[p.row][p.col];

                if (opponentGuard != null && (p.row == opponentGuard.row || p.col == opponentGuard.col)) {
                    value += 40;
                }
            }

            if (p.color == color) {
                score += value;
            } else {
                score -= value;
            }
        }

        if (myGuard != null) {
            int friendlyNearby = 0;
            int enemyNearby = 0;

            for (Piece p : state) {
                int dist = Math.abs(p.col - myGuard.col) + Math.abs(p.row - myGuard.row);
                if (dist <= 1) {
                    if (p.color == color && p != myGuard) friendlyNearby++;
                    if (p.color != color) enemyNearby++;
                }
            }

            score += 40 * friendlyNearby;
            score -= 50 * enemyNearby;
            score -= 20 * Math.max(0, friendlyNearby - 2);
        }

        ArrayList<Piece> myCopy = GameSimulator.cloneState(state);
        ArrayList<Piece> enemyCopy = GameSimulator.cloneState(state);
        ArrayList<Move> myMoves = MoveGenerator.generateMoves(myCopy, color);
        ArrayList<Move> enemyMoves = MoveGenerator.generateMoves(enemyCopy, 1 - color);

        score += myMoves.size() * 4;
        score -= enemyMoves.size() * 3;

        for (Move m : myMoves) {
            Piece target = GameSimulator.findPieceAt(state, m.toCol, m.toRow);
            if (target != null && target.color != color) {
                score += (target instanceof Guard) ? 150 : 30;
            }
        }

        for (Piece p : state) {
            if (p.color == color && p instanceof Tower) {
                boolean hasMove = false;
                for (Move m : myMoves) {
                    if (m.fromCol == p.col && m.fromRow == p.row) {
                        hasMove = true;
                        break;
                    }
                }
                if (!hasMove) score -= 30;
            }
        }

        boolean endgame = totalTowerHeight < 5;
        if (endgame && myGuard != null && opponentGuard != null) {
            int dist = Math.abs(myGuard.col - opponentGuard.col) + Math.abs(myGuard.row - opponentGuard.row);
            score += (6 - dist) * 20;
        }

        return score;
    }
}