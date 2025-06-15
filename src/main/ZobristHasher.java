package main;

import piece.Piece;
import piece.Tower;
import piece.Guard;

import java.util.ArrayList;
import java.util.Random;

public class ZobristHasher {

    private static final int MAX_POSITIONS = 100; // 10x10 board
    private static final int MAX_TYPES = 20;
    private static final long[][] zobristTable = new long[MAX_POSITIONS][MAX_TYPES];
    private static final Random random = new Random(123456); // deterministik

    static {
        for (int i = 0; i < MAX_POSITIONS; i++) {
            for (int j = 0; j < MAX_TYPES; j++) {
                zobristTable[i][j] = random.nextLong();
            }
        }
    }

    public static long hash(ArrayList<Piece> state) {
        long h = 0L;
        for (Piece piece : state) {
            int row = piece.row;
            int col = piece.col;
            int posIndex = row * 10 + col;
            int typeIndex = getPieceTypeIndex(piece);
            h ^= zobristTable[posIndex][typeIndex];
        }
        return h;
    }

    private static int getPieceTypeIndex(Piece piece) {
        int base = piece.color == 0 ? 0 : 10;
        if (piece instanceof Guard) return base;
        if (piece instanceof Tower) return base + piece.Height; // assume 1-9
        return base + 9; // fallback
    }
}

