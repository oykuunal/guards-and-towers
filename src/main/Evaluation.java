package main;

import piece.Guard;
import piece.Piece;
import piece.Tower;

import java.util.ArrayList;

public class Evaluation {

    public static int evalCalls = 0;

    /**
     * Simple evaluation function.
     * Gives points for piece type, guard advancement, and tower height.
     */
    public static int evaluateSimple(ArrayList<Piece> state, int color) {
        evalCalls++;
        int score = 0;

        for (Piece p : state) {
            if (p.color == color) {
                if (p instanceof Guard) {
                    // Reward guards moving forward
                    int forward = (color == GamePanel.BLUE) ? (6 - p.row) : p.row;
                    score += 100 + forward * 10;
                } else if (p instanceof Tower) {
                    // Tower score based on height
                    score += p.Height * 20;
                }
            } else {
                // Penalize opponent presence
                score -= 30;
            }
        }

        return score;
    }

    /**
     * More advanced evaluation function.
     * Considers survival, position, central control, tower power, and endgame conditions.
     */
    public static int evaluate(ArrayList<Piece> state, int color) {
        int score = 0;
        int myGuardMoves = 0;

        boolean opponentGuardAlive = false;
        boolean myGuardAlive = false;

        int myTowerPower = 0;
        int myPieceCount = 0;
        int opponentPieceCount = 0;

        // Count pieces, check survival, and accumulate tower power
        for (Piece p : state) {
            if (p.color == color) {
                myPieceCount++;
                if (p instanceof Tower) {
                    myTowerPower += p.Height * p.Height;
                }
                if (p instanceof Guard) {
                    myGuardAlive = true;
                }
            } else {
                opponentPieceCount++;
                if (p instanceof Guard) {
                    opponentGuardAlive = true;
                }
            }
        }

        // Losing state: no guards or no pieces left
        if (!myGuardAlive || myPieceCount == 0) return Integer.MIN_VALUE + 1;

        // Winning state: opponent has no guards or no pieces left
        if (!opponentGuardAlive || opponentPieceCount == 0) return Integer.MAX_VALUE;

        // Piece-based scoring with bonuses
        for (Piece p : state) {
            int value = 0;

            if (p instanceof Guard) {
                value = 400; // Base guard value
                int forward = (color == GamePanel.BLUE) ? (6 - p.row) : p.row;
                value += forward * 10; // Reward for forward positioning
            } else if (p instanceof Tower) {
                value = 50 * p.Height; // Tower value based on height
                if (p.col >= 2 && p.col <= 4) value += 10; // Central column bonus
            }

            score += (p.color == color) ? value : -value;
        }

        // Bonus for having strong/high towers
        score += myTowerPower * 3;

        return score;
    }
}

