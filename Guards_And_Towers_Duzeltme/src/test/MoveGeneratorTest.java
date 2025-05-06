package test;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import piece.*;
import main.GamePanel;
import main.Move;
import main.MoveGenerator;

public class MoveGeneratorTest {

    @Test
    public void testStartPositionRed() {
        ArrayList<Piece> state = new ArrayList<>();
        GamePanel gp = new GamePanel();
        gp.setPieces();
        state.addAll(GamePanel.pieces);

        ArrayList<Move> moves = MoveGenerator.generateMoves(state, GamePanel.RED);
        assertTrue("Startstellung RED should have enough moves", moves.size() >= 12);
    }

    @Test
    public void testMittelspiel() {
        ArrayList<Piece> state = new ArrayList<>();

        // Red Spieler
        state.add(new Guard(GamePanel.RED, 3, 0));
        state.add(new Tower(GamePanel.RED, 2, 2, 2));
        state.add(new Tower(GamePanel.RED, 1, 3, 1));

        // Blue Gegner
        state.add(new Guard(GamePanel.BLUE, 3, 6));
        state.add(new Tower(GamePanel.BLUE, 3, 4, 1));

        ArrayList<Move> moves = MoveGenerator.generateMoves(state, GamePanel.RED);
        assertTrue("Mittelspiel RED should have reasonable moves", moves.size() >= 6);
    }

    @Test
    public void testEndspielFewPieces() {
        ArrayList<Piece> state = new ArrayList<>();

        state.add(new Guard(GamePanel.RED, 3, 0));
        state.add(new Tower(GamePanel.RED, 2, 1, 2));
        state.add(new Guard(GamePanel.BLUE, 3, 6));

        ArrayList<Move> moves = MoveGenerator.generateMoves(state, GamePanel.RED);

        assertTrue("Endspiel RED should generate some moves", moves.size() > 0);
        assertTrue("Endspiel RED should not exceed 10 moves", moves.size() <= 10);
    }

    @Test
    public void testNoMoveAvailable() {
        ArrayList<Piece> state = new ArrayList<>();
        ArrayList<Move> moves = MoveGenerator.generateMoves(state, GamePanel.RED);
        assertEquals("Empty board should yield 0 moves", 0, moves.size());
    }

    @Test
    public void testCustomSituation1() {
        ArrayList<Piece> state = new ArrayList<>();

        state.add(new Tower(GamePanel.RED, 0, 0, 1)); // A1
        state.add(new Tower(GamePanel.RED, 1, 1, 1)); // B2
        state.add(new Tower(GamePanel.RED, 3, 0, 1)); // D1
        state.add(new Tower(GamePanel.RED, 5, 0, 1)); // F1
        state.add(new Tower(GamePanel.RED, 6, 0, 1)); // G1
        state.add(new Tower(GamePanel.RED, 3, 2, 2)); // D3
        state.add(new Guard(GamePanel.RED, 3, 6));     // D7

        ArrayList<Move> moves = MoveGenerator.generateMoves(state, GamePanel.RED);
        ArrayList<String> moveStrs = new ArrayList<>();
        for (Move m : moves) {
            moveStrs.add(String.format("%c%d-%c%d-%d",
                    (char)(m.fromCol + 'A'), m.fromRow + 1,
                    (char)(m.toCol + 'A'), m.toRow + 1,
                    m.moveHeight));
        }

        String[] expected = {
                "A1-A2-1", "A1-B1-1", "B2-B1-1", "B2-C2-1", "B2-A2-1", "B2-B3-1",
                "D1-C1-1", "D1-D2-1", "D1-E1-1",
                "F1-E1-1", "F1-F2-1", "F1-G1-1", "G1-G2-1", "G1-F1-1",
                "D3-D2-1", "D3-C3-1", "D3-D4-1", "D3-E3-1", "D3-D5-2", "D3-F3-2", "D3-B3-2"
        };

        for (String exp : expected) {
            assertTrue("Should contain move: " + exp, moveStrs.contains(exp));
        }
    }

    @Test
    public void testCustomSituation2() {
        ArrayList<Piece> state = new ArrayList<>();

        state.add(new Guard(GamePanel.RED, 3, 6)); // D7

        state.add(new Tower(GamePanel.BLUE, 2, 5, 1)); // C6
        state.add(new Tower(GamePanel.BLUE, 4, 5, 1)); // E6
        state.add(new Guard(GamePanel.BLUE, 3, 0));    // D1

        ArrayList<Move> moves = MoveGenerator.generateMoves(state, GamePanel.RED);
        ArrayList<String> moveStrs = new ArrayList<>();
        for (Move m : moves) {
            moveStrs.add(String.format("%c%d-%c%d-%d",
                    (char)(m.fromCol + 'A'), m.fromRow + 1,
                    (char)(m.toCol + 'A'), m.toRow + 1,
                    m.moveHeight));
        }

        String[] expected = { "D7-C7-1", "D7-E7-1", "D7-D6-1" };

        for (String exp : expected) {
            assertTrue("Should contain move: " + exp, moveStrs.contains(exp));
        }
    }
}
