/*package test;

import main.AIPlayer;
import main.GameSimulator;
import main.Move;
import piece.Piece;

import java.util.ArrayList;

public class ZeitmanagmentTest {*/

    /*public static void main(String[] args) {
        int testRuns = 5;
        int color = 0; // BLUE

        ArrayList<Piece> initialState = GameSimulator.createInitialState();
        ArrayList<Piece> state = deepClone(initialState);

        long totalTime = 0;
        int successfulRuns = 0;

        for (int i = 0; i < testRuns; i++) {
            long start = System.nanoTime(); // ⏱️ daha hassas ölçüm
            Move bestMove = AIPlayer.findBestMove(state, color);
            long end = System.nanoTime();

            long duration = (end - start) / 1_000_000; // milisaniyeye çevir
            totalTime += duration;

            System.out.println("Test " + (i + 1) + ": Best Move = " + Move.formatMove(bestMove) + ", Time = " + duration + "ms");

            if (bestMove != null) successfulRuns++;
        }

        System.out.println("---------- Benchmark Result ----------");
        System.out.println("Average Time: " + (totalTime / testRuns) + " ms");
        System.out.println("Successful Runs: " + successfulRuns + " / " + testRuns);
    }*/

    /*public static void main(String[] args) {
        int testRuns = 5;
        int color = 0; // BLUE

        ArrayList<Piece> initialState = GameSimulator.createInitialState();
        ArrayList<Piece> state = deepClone(initialState);

        long totalTimeManaged = 0;
        int successfulRunsManaged = 0;

        for (int i = 0; i < testRuns; i++) {
            // --- managed test ---
            ArrayList<Piece> state2 = deepClone(initialState);
            long start2 = System.nanoTime();
            Move move2 = AIPlayer.findBestMoveManaged(state2, color);
            long duration2 = (System.nanoTime() - start2) / 1_000_000; // ms
            totalTimeManaged += duration2;
            if (move2 != null) successfulRunsManaged++;

            System.out.println("Test " + (i + 1) + " [Managed]:   Best Move = " + Move.formatMove(move2) + ", Time = " + duration2 + "ms");
            System.out.println();
        }

        System.out.println("Managed AI (with Zeitmanagement):");
        System.out.println("  Average Time: " + (totalTimeManaged / testRuns) + " ms");
        System.out.println("  Successful Runs: " + successfulRunsManaged + " / " + testRuns);
    }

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
}*/

package test;

import main.AIPlayer;
import main.GamePanel;
import main.GameSimulator;
import main.Move;
import piece.Guard;
import piece.Piece;
import piece.Tower;

import java.util.ArrayList;

public class AIBenchmark {

    public static void main(String[] args) {
        runTest("Early Game", createStartGameState());
        runTest("Mid Game", createMidGameState());
        runTest("End Game", createEndGameState());
        runTest("Last Game", createLastGameState());
    }

    private static void runTest(String label, ArrayList<Piece> state) {
        int testRuns = 4;
        int color = 0; // BLUE

        System.out.println("=== Testing: " + label + " ===");

        long totalTime = 0;
        int successful = 0;

        for (int i = 0; i < testRuns; i++) {
            ArrayList<Piece> cloned = deepClone(state);

            int phase = AIPlayer.evaluateGamePhase(cloned);
            int complexity = AIPlayer.estimateComplexity(cloned, color);
            System.out.println("Phase: " + phase + ", Complexity: " + complexity);

            long start = System.nanoTime();
            Move move = AIPlayer.findBestMoveManaged(cloned, color);
            long duration = (System.nanoTime() - start) / 1_000_000;

            totalTime += duration;
            if (move != null) successful++;

            System.out.println("  Test " + (i + 1) + ": Best Move = " + move + ", Time = " + duration + " ms");
        }

        System.out.println("Average Time: " + (totalTime / testRuns) + " ms");
        System.out.println("Successful Runs: " + successful + " / " + testRuns);
        System.out.println();
    }

    /*private static ArrayList<Piece> createMidGameState() {
        ArrayList<Piece> state = GameSimulator.createInitialState();
        // 10-15 taş bırakalım
        while (state.size() > 14) state.remove(state.size() - 1);
        return state;
    }*/

    public static ArrayList<Piece> createStartGameState() {
        ArrayList<Piece> pieces = new ArrayList<>();

        // Blue Team
        pieces.add(new Guard(GamePanel.BLUE, 3, 6));
        pieces.add(new Tower(GamePanel.BLUE, 0, 6, 1));
        pieces.add(new Tower(GamePanel.BLUE, 1, 6, 1));
        pieces.add(new Tower(GamePanel.BLUE, 2, 5, 1));
        pieces.add(new Tower(GamePanel.BLUE, 3, 4, 1));
        pieces.add(new Tower(GamePanel.BLUE, 4, 5, 1));
        pieces.add(new Tower(GamePanel.BLUE, 5, 6, 1));
        pieces.add(new Tower(GamePanel.BLUE, 6, 6, 1));

        // Red Team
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

    private static ArrayList<Piece> createMidGameState() {
        ArrayList<Piece> state = createStartGameState();

        // RED taşları azalt
        state.removeIf(p -> p.color == 1);

        // BLUE taşlardan bazılarını kaldır (örneğin 3 tanesini)
        int removed = 0;
        for (int i = state.size() - 1; i >= 0 && removed <= 4; i--) {
            if (state.get(i).color == 0) {
                state.remove(i);
                removed++;
            }
        }

        return state;
    }

    /*private static ArrayList<Piece> createEndGameState() {
        ArrayList<Piece> state = GameSimulator.createInitialState();
        // sadece 6-7 taş bırakalım
        while (state.size() > 7) state.remove(state.size() - 1);

        return state;
    }*/

    private static ArrayList<Piece> createEndGameState() {
        ArrayList<Piece> state = createStartGameState();

        // Tüm RED taşları kaldır
        state.removeIf(p -> p.color == 1);

        // BLUE taşlardan sadece 1 Guard ve 1 Tower kalsın
        state.removeIf(p -> p.color == 0 && !(p instanceof piece.Guard || p instanceof piece.Tower));

        return state;
    }

    private static ArrayList<Piece> createLastGameState() {
        ArrayList<Piece> state = createStartGameState();

        // 🔴 Tüm RED taşları kaldır (rakip olmasın)
        state.removeIf(p -> p.color == 1);

        // 🔵 Sadece 1 Guard bırak, tüm diğer BLUE taşları kaldır
        state.removeIf(p -> p.color == 0 && !(p instanceof piece.Guard));

        // 🔵 Guard'ı köşeye taşı → hamle sayısını ciddi azaltır
        for (Piece p : state) {
            if (p instanceof piece.Guard && p.color == 0) {
                p.col = 0;
                p.row = 0;
            }
        }

        return state;
    }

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
}


