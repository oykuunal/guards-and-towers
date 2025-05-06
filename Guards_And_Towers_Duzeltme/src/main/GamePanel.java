package main;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.JPanel;
import piece.Guard;
import piece.Piece;
import piece.Tower;

public class GamePanel extends JPanel implements Runnable {
    public static final int WIDTH = 1000;
    public static final int HEIGHT = 700;
    final int FPS = 60;
    Thread gameThread;
    Board board = new Board();
    Mouse mouse = new Mouse();
    private boolean aiRunning = false;

    //Pieces
    public static ArrayList<Piece> pieces = new ArrayList<>();
    public static ArrayList<Piece> simPieces = new ArrayList<>();
    Piece activeP;

    //Color
    public static final int BLUE = 0;
    public static final int RED = 1;
    int currentColor = RED;

    //Booleans
    boolean canMove;
    boolean validSquare;
    boolean gameover = false;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH,HEIGHT));
        setBackground(Color.black);
        addMouseMotionListener(mouse);
        addMouseListener(mouse);

        setPieces();
        copyPieces(pieces, simPieces);
    }

    public void launchGame() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void setPieces() {
        //Blue Team
        pieces.add(new Guard(BLUE,3,6));
        pieces.add(new Tower(BLUE,0,6, 1));
        pieces.add(new Tower(BLUE,1,6, 1));
        pieces.add(new Tower(BLUE,2,5, 1));
        pieces.add(new Tower(BLUE,3,4, 1));
        pieces.add(new Tower(BLUE,4,5, 1));
        pieces.add(new Tower(BLUE,5,6, 1));
        pieces.add(new Tower(BLUE,6,6, 1));

        //Red Team
        pieces.add(new Guard(RED,3,0));
        pieces.add(new Tower(RED,0,0, 1));
        pieces.add(new Tower(RED,1,0, 1));
        pieces.add(new Tower(RED,2,1, 1));
        pieces.add(new Tower(RED,3,2, 1));
        pieces.add(new Tower(RED,4,1, 1));
        pieces.add(new Tower(RED,5,0, 1));
        pieces.add(new Tower(RED,6,0, 1));
    }

    private void copyPieces(ArrayList<Piece> source, ArrayList<Piece> target) {
        target.clear();
        target.addAll(source);
    }

    @Override
    public void run() {
        //Game Loop
        double drawInterval = 1000000000/FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();

            delta += (currentTime - lastTime)/drawInterval;
            lastTime = currentTime;

            if(delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    private void update() {
        if (!gameover) {
            if (mouse.pressed) {
                if(activeP == null) {
                    for (Piece piece : simPieces) {
                        if (piece.color == currentColor && piece.col == mouse.x / Board.SQUARE_SIZE && piece.row == mouse.y / Board.SQUARE_SIZE) {
                            activeP = piece;
                        }
                    }
                }
                else {
                    simulate();
                }
            }

            if (!mouse.pressed) {
                if (activeP != null) {
                    if (validSquare) {
                        int prevHeight = activeP.Height;
                        int steps = Math.abs(activeP.preRow - activeP.row) + Math.abs(activeP.preCol - activeP.col);
                        activeP.Height = steps;

                        if (prevHeight > steps) {
                            simPieces.add(new Tower(activeP.color, activeP.preCol, activeP.preRow, prevHeight - steps));
                        }

                        if (activeP.hittingP != null && activeP.color == activeP.hittingP.color && activeP instanceof Tower && activeP.hittingP instanceof Tower) {
                            activeP.Height += activeP.hittingP.Height;
                            simPieces.remove(activeP.hittingP.getIndex());
                        }

                        activeP.setImage();
                        copyPieces(simPieces, pieces);
                        activeP.updatePosition();

                        gameover = gameIsOver();

                        if (!gameover) {
                            changePlayer();
                        }
                    }
                    else {
                        copyPieces(pieces, simPieces);
                        activeP.resetPosition();
                    }
                    activeP = null;
                }

                if (currentColor == BLUE && !gameover && !aiRunning) {
                    aiRunning = true;

                    new javax.swing.Timer(500, e -> {
                        Move bestMove = AIPlayer.findBestMove(pieces, BLUE);
                        if (bestMove != null) {
                            GameSimulator.applyMove(pieces, bestMove);
                            copyPieces(pieces, simPieces);
                            repaint();
                        }

                        gameover = gameIsOver();
                        if (!gameover) {
                            changePlayer();
                        }

                        aiRunning = false;
                        ((javax.swing.Timer) e.getSource()).stop();
                    }).start();
                }
            }
        }
    }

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

            if (activeP.hittingP != null && activeP.hittingP.color != activeP.color) {
                if (activeP instanceof Guard) {
                    // Guard can capture anything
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

    private void changePlayer() {
        if (currentColor == BLUE) {
            currentColor = RED;
        }
        else {
            currentColor = BLUE;
        }
        activeP = null;
    }

    private boolean gameIsOver() {
        boolean redGuardAlive = false;
        boolean blueGuardAlive = false;
    
        for (Piece piece : pieces) {
            if (piece instanceof Guard) {
                if (piece.color == RED) {
                    redGuardAlive = true;
                    // Red Guard in Blue's base?
                    if (piece.col == 3 && piece.row == 6) return true;
                }
                if (piece.color == BLUE) {
                    blueGuardAlive = true;
                    // Blue Guard in Red's base?
                    if (piece.col == 3 && piece.row == 0) return true;
                }
            }
        }
    
        // If a Guard has been captured
        return !redGuardAlive || !blueGuardAlive;
    }
    

    public void paintComponent (Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
           // Side panel background
        g2.setColor(new Color(245, 222, 179)); // beige
        g2.fillRect(700, 0, WIDTH - 700, HEIGHT);

        //Board
        board.draw(g2);

        //Pieces
        for (Piece p: simPieces) {
            p.draw(g2);
        }

        if (activeP != null) {
            if (canMove) {
                g2.setColor(Color.white);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                g2.fillRect(activeP.col * Board.SQUARE_SIZE, activeP.row * Board.SQUARE_SIZE, Board.SQUARE_SIZE, Board.SQUARE_SIZE);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            }

            activeP.draw(g2);
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font("Helvatica Neue", Font.PLAIN, 45));

        if (currentColor == BLUE) {
            g2.setColor(Color.blue);
            g2.drawString("Blue's turn", 750, 550);
        }
        else {
            g2.setColor(Color.red);
            g2.drawString("Red's turn", 750, 170);
        }
        

        if (gameover) {
            String s = "";
            if (currentColor == BLUE) {
                g2.setColor(Color.blue);
                s = "Blue Wins!";
            } else {
                g2.setColor(Color.red);
                s = "Red Wins!";
                
            }
            g2.setFont(new Font("Helvatica Neue", Font.PLAIN, 50));
            g2.drawString(s, 730, 350);
        }
    }
}
