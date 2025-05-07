package test;

import java.util.ArrayList;
import java.util.Arrays;

import piece.*;
import main.*;

public class BenchmarkTest {

    public static void main(String[] args) {
        System.out.println("Benchmarking Zuggenerator...\n");


        benchmarkStartstellung();
        benchmarkMittelspiel();
        benchmarkEndspiel();
        //Hallo das ist ein Test
        //Test2
        //Test3
        //test4
        //Test5
    }


    public static void benchmarkStartstellung() {
        GamePanel gp = new GamePanel();
        gp.setPieces();
        ArrayList<Piece> state = new ArrayList<>(GamePanel.pieces);

        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            MoveGenerator.generateMoves(state, GamePanel.BLUE);
        }
        long endTime = System.nanoTime();
        double seconds = (endTime - startTime) / 1_000_000_000.0;

        System.out.printf("Startstellung (BLUE): %.3f s / 10000 Ausführungen\n", seconds);
    }

    public static void benchmarkMittelspiel() {
        ArrayList<Piece> state = new ArrayList<>();
        state.add(new Guard(GamePanel.RED, 3, 0));
        state.add(new Tower(GamePanel.RED, 2, 2, 1));
        state.add(new Tower(GamePanel.RED, 4, 1, 2));
        state.add(new Tower(GamePanel.RED, 1, 3, 1));

        state.add(new Guard(GamePanel.BLUE, 3, 6));
        state.add(new Tower(GamePanel.BLUE, 2, 4, 2));
        state.add(new Tower(GamePanel.BLUE, 5, 5, 1));
        state.add(new Tower(GamePanel.BLUE, 6, 6, 1));

        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            MoveGenerator.generateMoves(state, GamePanel.BLUE);
        }
        long endTime = System.nanoTime();
        double seconds = (endTime - startTime) / 1_000_000_000.0;

        System.out.printf("Mittelspiel (BLUE): %.3f s / 10000 Ausführungen\n", seconds);
    }

    public static void benchmarkEndspiel() {
        ArrayList<Piece> state = new ArrayList<>();
        state.add(new Guard(GamePanel.RED, 3, 0));
        state.add(new Tower(GamePanel.RED, 2, 1, 2));

        state.add(new Guard(GamePanel.BLUE, 3, 6));
        state.add(new Tower(GamePanel.BLUE, 3, 4, 1));

        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            MoveGenerator.generateMoves(state, GamePanel.BLUE);
        }
        long endTime = System.nanoTime();
        double seconds = (endTime - startTime) / 1_000_000_000.0;

        System.out.printf("Endspiel (BLUE): %.3f s / 10000 Ausführungen\n", seconds);
    }
}
