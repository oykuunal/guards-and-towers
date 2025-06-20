package main;

import org.json.JSONObject;
import piece.Piece;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class JavaMain {

    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 6001);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            int playerId = Integer.parseInt(reader.readLine().trim());
            System.out.println("Java AI is player " + playerId);

            final String myColorStr = "b";
            final int myColor = GamePanel.BLUE;

            boolean hasRedPlayed = false;
            String lastFen = "";

            while (true) {
                out.println("\"get\"");

                String jsonString = reader.readLine();
                if (jsonString == null || jsonString.isEmpty()) {
                    Thread.sleep(50);
                    continue;
                }

                JSONObject json = new JSONObject(jsonString);
                String boardFen = json.getString("board");
                String turn = json.getString("turn");
                boolean bothConnected = json.getBoolean("bothConnected");
                boolean gameEnded = json.getBoolean("end");

                if (gameEnded || !bothConnected) {
                    System.out.println("Game ended or not enough players.");
                    break;
                }

                // Blue should wait until red has moved once
                if (!hasRedPlayed && !turn.equals("r")) {
                    hasRedPlayed = true;
                }

                if (!hasRedPlayed) {
                    Thread.sleep(100);
                    continue;
                }

                if (!boardFen.equals(lastFen) && turn.equals(myColorStr)) {
                    ArrayList<Piece> pieces = FenParser.parse(boardFen);
                    GamePanel.pieces = pieces;

                    Move bestMove = AIPlayer.findBestMoveManaged(pieces, myColor);
                    if (bestMove != null) {
                        String moveString = bestMove.toString();
                        System.out.println("[JavaAI] Sending move: " + moveString);
                        out.println("\"" + moveString + "\"");
                        lastFen = boardFen;  // Update only if a move was sent
                    } else {
                        System.out.println("[JavaAI] No valid move found.");
                    }
                }

                Thread.sleep(200);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
