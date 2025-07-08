package main;

import piece.Guard;
import piece.Piece;
import piece.Tower;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable {

    // Panel and Game Settings
    public static final int WIDTH = 1000;
    public static final int HEIGHT = 700;
    final int FPS = 60;
    Thread gameThread;

    // Game Components
    Board board = new Board();
    Mouse mouse = new Mouse();
    private boolean aiRunning = false;

    // Game State
    public static ArrayList<Piece> pieces = new ArrayList<>();
    public static ArrayList<Piece> simPieces = new ArrayList<>();
    Piece activeP;

    // Color Identifiers
    public static final int BLUE = 0;
    public static final int RED = 1;
    int currentColor = RED;

    // Movement Flags
    boolean canMove;
    boolean validSquare;
    boolean gameover = false;

    /**
     * Initializes game panel, listeners, and pieces.
     */
    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.black);
        addMouseMotionListener(mouse);
        addMouseListener(mouse);

        setPieces(); // Initial placement
        copyPieces(pieces, simPieces); // Copy for simulation
    }

    /**
     * Starts the game loop in a new thread.
     */
    public void launchGame() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    /**
     * Places initial pieces for both teams.
     */
    public void setPieces() {
        // Blue Team
        pieces.add(new Guard(BLUE, 3, 6));
        pieces.add(new Tower(BLUE, 0, 6, 1));
        pieces.add(new Tower(BLUE, 1, 6, 1));
        pieces.add(new Tower(BLUE, 2, 5, 1));
        pieces.add(new Tower(BLUE, 3, 4, 1));
        pieces.add(new Tower(BLUE, 4, 5, 1));
        pieces.add(new Tower(BLUE, 5, 6, 1));
        pieces.add(new Tower(BLUE, 6, 6, 1));

        // Red Team
        pieces.add(new Guard(RED, 3, 0));
        pieces.add(new Tower(RED, 0, 0, 1));
        pieces.add(new Tower(RED, 1, 0, 1));
        pieces.add(new Tower(RED, 2, 1, 1));
        pieces.add(new Tower(RED, 3, 2, 1));
        pieces.add(new Tower(RED, 4, 1, 1));
        pieces.add(new Tower(RED, 5, 0, 1));
        pieces.add(new Tower(RED, 6, 0, 1));
    }

    /**
     * Utility to clone a list of pieces.
     */
    private void copyPieces(ArrayList<Piece> source, ArrayList<Piece> target) {
        target.clear();
        target.addAll(source);
    }

    /**
     * Main game loop – maintains FPS and calls update and repaint.
     */
    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    /**
     * Updates game state, processes mouse input, and runs AI turn.
     */
    private void update() {
        if (!gameover) {
            if (mouse.pressed) {
                if (activeP == null) {
                    // Select a piece
                    for (Piece piece : simPieces) {
                        if (piece.color == currentColor &&
                                piece.col == mouse.x / Board.SQUARE_SIZE &&
                                piece.row == mouse.y / Board.SQUARE_SIZE) {
                            activeP = piece;
                        }
                    }
                } else {
                    simulate(); // Drag to simulate move
                }
            }

            if (!mouse.pressed) {
                if (activeP != null) {
                    if (validSquare) {
                        // Apply real move
                        int prevHeight = activeP.Height;
                        int steps = Math.abs(activeP.preRow - activeP.row) + Math.abs(activeP.preCol - activeP.col);
                        activeP.Height = steps;

                        // Leave a part of tower behind if shortened
                        if (prevHeight > steps) {
                            simPieces.add(new Tower(activeP.color, activeP.preCol, activeP.preRow, prevHeight - steps));
                        }

                        // Merge friendly towers
                        if (activeP.hittingP != null &&
                                activeP.color == activeP.hittingP.color &&
                                activeP instanceof Tower &&
                                activeP.hittingP instanceof Tower) {
                            activeP.Height += activeP.hittingP.Height;
                            simPieces.remove(activeP.hittingP.getIndex());
                        }

                        activeP.setImage();
                        copyPieces(simPieces, pieces);
                        activeP.updatePosition();
                        gameover = gameIsOver();

                        if (!gameover) changePlayer();
                    } else {
                        // Invalid move → revert
                        copyPieces(pieces, simPieces);
                        activeP.resetPosition();
                    }
                    activeP = null;
                }

                // Trigger AI move (BLUE)
                if (currentColor == BLUE && !gameover && !aiRunning) {
                    aiRunning = true;
                    new javax.swing.Timer(500, e -> {

                        Move bestMove = null;

                        if (AIPlayer.evaluateGamePhase(pieces) == 0) {
                            bestMove = MCTS.getOpeningMove(pieces, BLUE, 50); // Low for fast UI
                            System.out.println("[MCTS] Opening Move: " + bestMove);
                        }

                        if (bestMove == null) {
                            bestMove = AIPlayer.findBestMoveManaged(pieces, BLUE);
                            System.out.println("[AI] AlphaBeta Move: " + bestMove);
                        }

                        if (bestMove != null) {
                            GameSimulator.applyMove(pieces, bestMove);
                            copyPieces(pieces, simPieces);
                            repaint();
                        }

                        gameover = gameIsOver();
                        if (!gameover) changePlayer();
                        aiRunning = false;
                        ((javax.swing.Timer) e.getSource()).stop();
                    }).start();
                }

            }
        }
    }

    /**
     * Simulates move logic on drag, including combat rules.
     */
    private void simulate() {
        canMove = false;
        validSquare = false;

        copyPieces(pieces, simPieces);

        activeP.x = mouse.x - Board.HALF_SQUARE_SIZE;
        activeP.y = mouse.y - Board.HALF_SQUARE_SIZE;
        activeP.col = activeP.getCol(activeP.x);
        activeP.row = activeP.getRow(activeP.y);

        if (activeP.canMove(activeP.col, activeP.row)) {
            canMove = true;

            // Simulate combat
            if (activeP.hittingP != null && activeP.hittingP.color != activeP.color) {
                if (activeP instanceof Guard) {
                    simPieces.remove(activeP.hittingP.getIndex());
                } else if (activeP instanceof Tower) {
                    int dx = Math.abs(activeP.col - activeP.hittingP.col);
                    int dy = Math.abs(activeP.row - activeP.hittingP.row);
                    int dist = dx + dy;

                    if (dist <= activeP.Height) {
                        if (activeP.hittingP instanceof Guard ||
                                (activeP.hittingP instanceof Tower && activeP.Height >= activeP.hittingP.Height)) {
                            simPieces.remove(activeP.hittingP.getIndex());
                        }
                    }
                }
            }

            validSquare = true;
        }
    }

    /**
     * Switches current player after a valid move.
     */
    private void changePlayer() {
        currentColor = (currentColor == BLUE) ? RED : BLUE;
        activeP = null;
    }

    /**
     * Checks win condition (guard reaches base or is eliminated).
     */
    private boolean gameIsOver() {
        boolean redGuardAlive = false;
        boolean blueGuardAlive = false;

        for (Piece piece : pieces) {
            if (piece instanceof Guard) {
                if (piece.color == RED) {
                    redGuardAlive = true;
                    if (piece.col == 3 && piece.row == 6) return true;
                }
                if (piece.color == BLUE) {
                    blueGuardAlive = true;
                    if (piece.col == 3 && piece.row == 0) return true;
                }
            }
        }

        return !redGuardAlive || !blueGuardAlive;
    }

    /**
     * Draws the board, pieces, UI text, and turn/winner info.
     */
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Sidebar
        g2.setColor(new Color(245, 222, 179)); // Beige side panel
        g2.fillRect(700, 0, WIDTH - 700, HEIGHT);

        // Board
        board.draw(g2);

        // Pieces
        for (Piece p : simPieces) {
            p.draw(g2);
        }

        // Ghost piece while dragging
        if (activeP != null) {
            if (canMove) {
                g2.setColor(Color.white);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                g2.fillRect(activeP.col * Board.SQUARE_SIZE, activeP.row * Board.SQUARE_SIZE, Board.SQUARE_SIZE, Board.SQUARE_SIZE);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            }

            activeP.draw(g2);
        }

        // Turn and winner text
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font("Helvatica Neue", Font.PLAIN, 45));

        if (currentColor == BLUE) {
            g2.setColor(Color.blue);
            g2.drawString("Blue's turn", 750, 550);
        } else {
            g2.setColor(Color.red);
            g2.drawString("Red's turn", 750, 170);
        }

        if (gameover) {
            g2.setFont(new Font("Helvatica Neue", Font.PLAIN, 50));
            String s = (currentColor == BLUE) ? "Blue Wins!" : "Red Wins!";
            g2.setColor(currentColor == BLUE ? Color.blue : Color.red);
            g2.drawString(s, 730, 350);
        }
    }


}
