package main;

import piece.Piece;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MCTSNode {
    public ArrayList<Piece> state;
    public Move move;
    public MCTSNode parent;
    public List<MCTSNode> children = new ArrayList<>();
    public int visits = 0;
    public double wins = 0;
    public int player;

    public MCTSNode(ArrayList<Piece> state, Move move, MCTSNode parent, int player) {
        this.state = state;
        this.move = move;
        this.parent = parent;
        this.player = player;
    }

    public boolean isFullyExpanded() {
        return children.size() == MoveGenerator.generateMoves(state, player).size();
    }

    public boolean isTerminal() {
        return GameSimulator.isGameOver(state);
    }

    public double uctValue() {
        if (visits == 0) return Double.MAX_VALUE;
        return (wins / visits) + Math.sqrt(2) * Math.sqrt(Math.log(parent.visits) / visits);
    }
}
