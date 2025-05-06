
package main;

import java.util.ArrayList;
import piece.Guard;
import piece.Piece;
import piece.Tower;

public class Evaluation {

    public static int evaluate(ArrayList<Piece> state, int color) {
        int score = 0;
        int myGuardMoves = 0;

        boolean opponentGuardAlive = false;
        boolean myGuardAlive = false;

        int myTowerPower = 0;
        int myPieceCount = 0;
        int opponentPieceCount = 0;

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

        if (!myGuardAlive || myPieceCount == 0) return Integer.MIN_VALUE + 1;
        if (!opponentGuardAlive || opponentPieceCount == 0) return Integer.MAX_VALUE;

        for (Piece p : state) {
            int value = 0;

            if (p instanceof Guard) {
                value = 400; // Reduced value to prevent over-prioritizing
                int forward = (color == GamePanel.BLUE) ? (6 - p.row) : p.row;
                value += forward * 10;
            } else if (p instanceof Tower) {
                value = 50 * p.Height; // Stronger scaling for height
                if (p.col >= 2 && p.col <= 4) value += 10; // Center control
            }

            score += (p.color == color) ? value : -value;
        }

        // Bonus for power tower building
        score += myTowerPower * 3;

        return score;
    }
}
