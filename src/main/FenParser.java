package main;

import piece.Guard;
import piece.Piece;
import piece.Tower;

import java.util.ArrayList;

public class FenParser {

    public static ArrayList<Piece> parse(String fen) {
        ArrayList<Piece> pieces = new ArrayList<>();
        String[] parts = fen.trim().split(" ");
        String board = parts[0];
        String[] rows = board.split("/");

        // Fix row mapping: FEN's top row is row 0; Java board top is also row 0
        for (int row = 0; row < rows.length; row++) {
            String r = rows[row];
            int col = 0;
            int actualRow = row; // already matches top-to-bottom mapping

            for (int i = 0; i < r.length(); ) {
                char c = r.charAt(i);

                if (Character.isDigit(c)) {
                    col += Character.getNumericValue(c);
                    i++;
                } else {
                    int color = -1;
                    Piece piece = null;

                    if (i + 1 < r.length()) {
                        String code = r.substring(i, i + 2);

                        if (code.equals("RG")) {
                            color = GamePanel.RED;
                            piece = new Guard(color, col, actualRow);
                            i += 2;
                        } else if (code.equals("BG")) {
                            color = GamePanel.BLUE;
                            piece = new Guard(color, col, actualRow);
                            i += 2;
                        } else if (code.charAt(0) == 'r' || code.charAt(0) == 'b') {
                            color = (code.charAt(0) == 'r') ? GamePanel.RED : GamePanel.BLUE;
                            int height = 1;

                            if (Character.isDigit(code.charAt(1))) {
                                height = Character.getNumericValue(code.charAt(1));
                                piece = new Tower(color, col, actualRow, height);
                                i += 2;
                            } else {
                                piece = new Tower(color, col, actualRow, 1);
                                i++;
                            }
                        } else {
                            i++;
                        }

                        if (piece != null) {
                            piece.setImage();
                            pieces.add(piece);
                            col++;
                        }
                    } else {
                        i++;
                    }
                }
            }
        }

        return pieces;
    }
}
