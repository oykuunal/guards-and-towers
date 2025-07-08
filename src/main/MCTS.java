package main;

import org.w3c.dom.Node;
import piece.Guard;
import piece.Piece;
import piece.Tower;

import java.util.*;

import static main.AIPlayer.*;
import static main.GameSimulator.findPieceAt;

public class MCTS {

    private static final int SIMULATION_LIMIT = 1000;
    private static final Random random = new Random();

    public static Move findBestMove(ArrayList<Piece> initialState, int color) {
        MCTSNode root = new MCTSNode(initialState, null, null, color);

        for (int i = 0; i < SIMULATION_LIMIT; i++) {
            MCTSNode selectedNode = select(root);
            double result = simulate(selectedNode);
            backpropagate(selectedNode, result);
        }

        MCTSNode bestChild = root.children.stream()
                .max((a, b) -> Integer.compare(a.visits, b.visits))
                .orElse(null);

        return (bestChild != null) ? bestChild.move : null;
    }

    private static MCTSNode select(MCTSNode node) {
        while (!node.isTerminal()) {
            if (!node.isFullyExpanded()) return expand(node);
            node = node.children.stream().max((a, b) -> Double.compare(a.uctValue(), b.uctValue())).orElse(node);
        }
        return node;
    }

    private static MCTSNode expand(MCTSNode node) {
        List<Move> possibleMoves = MoveGenerator.generateMoves(node.state, node.player);
        for (Move move : possibleMoves) {
            if (node.children.stream().noneMatch(child -> child.move.equals(move))) {
                ArrayList<Piece> clonedState = GameSimulator.simulateMove(GameSimulator.cloneState(node.state), move);
                MCTSNode child = new MCTSNode(clonedState, move, node, 1 - node.player);
                node.children.add(child);
                return child;
            }
        }
        return node;
    }

    private static double simulate(MCTSNode node) {
        ArrayList<Piece> simulatedState = GameSimulator.cloneState(node.state);
        int currentPlayer = node.player;

        for (int turn = 0; turn < 30; turn++) { // Limit the simulation depth
            if (GameSimulator.isGameOver(simulatedState)) break;
            List<Move> moves = MoveGenerator.generateMoves(simulatedState, currentPlayer);
            if (moves.isEmpty()) break;
            Move randomMove = moves.get(random.nextInt(moves.size()));
            simulatedState = GameSimulator.simulateMove(GameSimulator.cloneState(simulatedState), randomMove);
            currentPlayer = 1 - currentPlayer;
        }

        // Simple win evaluation
        return Evaluation.evaluate(simulatedState, node.parent.player);
    }

    private static void backpropagate(MCTSNode node, double result) {
        while (node != null) {
            node.visits++;
            node.wins += result;
            node = node.parent;
        }
    }

    private static int rollout(ArrayList<Piece> simState, int color) {
        int winner = GameSimulator.checkWinner(simState);
        if (winner != -1) return winner == color ? 1 : -1;

        ArrayList<Move> moves = MoveGenerator.generateMoves(simState, color);

        // Prioritize safer moves for rollout
        Move bestMove = null;
        for (Move move : moves) {
            boolean danger = isDangerousPosition(simState, move.toCol, move.toRow, color);
            if (!danger) {
                bestMove = move;
                break;
            }
        }

        if (bestMove == null) bestMove = moves.get((int) (Math.random() * moves.size()));

        ArrayList<Piece> newSimState = deepClone(simState);
        newSimState = GameSimulator.simulateMove(newSimState, bestMove);

        return rollout(newSimState, 1 - color);
    }

    public static Move getOpeningMove(ArrayList<Piece> state, int color, int simulations) {
        ArrayList<Move> allMoves = MoveGenerator.generateMoves(state, color);
        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (Move move : allMoves) {
            Piece target = findPieceAt(state, move.toCol, move.toRow);

            // Ignore moves into danger
            if (isDangerousPosition(state, move.toCol, move.toRow, color)) continue;

            int score = 0;

            // Prioritize building towers early
            if (move.piece instanceof Tower) score += 100;

            // Bonus for stacking towers
            if (detectProactiveStacking(state, move)) score += 200;

            // Attack opponent's piece
            if (target != null && target.color != color) score += 150;

            // Discourage moving Guard unnecessarily
            if (move.piece instanceof Guard) score -= 300;

            // Keep best-scoring move
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    private static int playout(ArrayList<Piece> state, int color) {
        int steps = 0;
        int maxSteps = 10; // Only simulate few random moves

        int currentPlayer = color;

        while (steps < maxSteps && !GameSimulator.isGameOver(state)) {
            ArrayList<Move> moves = MoveGenerator.generateMoves(state, currentPlayer);
            if (moves.isEmpty()) break;

            Move randomMove = moves.get((int) (Math.random() * moves.size()));
            state = GameSimulator.simulateMove(deepClone(state), randomMove);

            currentPlayer = (currentPlayer == GamePanel.BLUE) ? GamePanel.RED : GamePanel.BLUE;
            steps++;
        }

        // Simple heuristic: Favor who has more pieces
        int myPieces = 0, oppPieces = 0;
        for (Piece p : state) {
            if (p.color == color) myPieces++;
            else oppPieces++;
        }
        return (myPieces >= oppPieces) ? color : 1 - color;
    }


    /**
     * Simulates a random playout until the game ends.
     */
    private static int simulatePlayout(ArrayList<Piece> state, int currentColor) {
        while (true) {
            if (GameSimulator.checkWinner(state) == GamePanel.RED) return GamePanel.RED;
            if (GameSimulator.checkWinner(state) == GamePanel.BLUE) return GamePanel.BLUE;

            ArrayList<Move> moves = MoveGenerator.generateMoves(state, currentColor);
            if (moves.isEmpty()) return -1; // Draw if no moves

            Move randomMove = moves.get((int) (Math.random() * moves.size()));
            state = GameSimulator.simulateMove(deepClone(state), randomMove);

            currentColor = (currentColor == GamePanel.RED) ? GamePanel.BLUE : GamePanel.RED;
        }
    }

}
