import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class MancalaGame {
    public static void main(String[] args) {
        Mancala mancala;
        int totalGames = 100;  // Total number of games to play
        Random random = new Random();  // Random generator for depth and heuristic

        int player1Wins = 0;
        int player2Wins = 0;
        int draws = 0;

        // Track wins by heuristic
        int[] heuristicWins = new int[4];  // Index 0 for Heuristic 1, 1 for Heuristic 2, and so on

        // Create a CSV file to log the results
        try (PrintWriter csvWriter = new PrintWriter(new FileWriter("Report.csv"));
             PrintWriter summaryWriter = new PrintWriter(new FileWriter("Summary.txt"))){
            // CSV header
            csvWriter.println("GameNumber,Depth,Player1,Player2,Winner");

            // Loop through and play 100 games
            for (int game = 1; game <= totalGames; game++) {
                // Randomly select heuristics (1 to 4) and depth (1 to 6) for both players
                int p1Heuristic = random.nextInt(4) + 1;  // Random heuristic for Player 1 (1 to 4)
                int p2Heuristic = random.nextInt(4) + 1;  // Random heuristic for Player 2 (1 to 4)
                int depth = random.nextInt(6) + 1;  // Random depth for both players (1 to 6)

                mancala = new Mancala();  // Initialize a new game for each iteration
                int currentTurn = 1;  // Start with Player 1

                // Create a new output file for the current game
                try (PrintWriter gameWriter = new PrintWriter(new FileWriter("output_game_" + game + ".txt"))) {
                    gameWriter.println("Game " + game + " - Depth: " + depth + " | Player 1: Heuristic " + p1Heuristic + " | Player 2: Heuristic " + p2Heuristic);
                    gameWriter.println("Initial Game State:");
                    mancala.printGameState(gameWriter);  // Print the initial game state

                    // Play the game until it ends
                    while (!mancala.rowEmpty()) {
                        int bestMove;

                        // Player 1's turn
                        if (currentTurn == 1) {
                            bestMove = mancala.chooseBestBin(depth, p1Heuristic);
                            gameWriter.println("Player 1 selects bin " + (bestMove + 1));  // Log player 1's move
                        } else {  // Player 2's turn
                            bestMove = mancala.chooseBestBin(depth, p2Heuristic);
                            gameWriter.println("Player 2 selects bin " + (bestMove - 6));  // Log player 2's move
                        }
                        mancala.distributeStones(bestMove);  // Apply the move
                        mancala.printGameState(gameWriter);  // Print the current game state after the move

                        // Switch turns unless the player gets an additional move (handled by `chooseBin`)
                        if (!mancala.hasAdditionalMove()) {
                            currentTurn = (currentTurn == 1) ? 2 : 1;
                        }
                    }
                    // Print the final winner and final state
                    gameWriter.println("Final Game State:");
                    mancala.printGameState(gameWriter);
                    mancala.getWinner(gameWriter);
                } catch (IOException e) {
                    System.out.println("Error writing game output file: " + e.getMessage());
                }

                // Determine the result of the game
                int winner;

                if (mancala.getMancala1Stones() > mancala.getMancala2Stones()) {
                    player1Wins++;
                    winner = 1;
                    heuristicWins[p1Heuristic - 1]++;
                } else if (mancala.getMancala1Stones() < mancala.getMancala2Stones()) {
                    player2Wins++;
                    winner = 2;
                    heuristicWins[p2Heuristic - 1]++;
                } else {
                    draws++;
                    winner = 0;  // It's a draw
                }
                // Log the result of the current game to the CSV file
                csvWriter.println(game + "," + depth + "," + "H" + p1Heuristic + "," + "H" + p2Heuristic + "," + (winner == 1 ? "Player1" : winner == 2 ? "Player2" : "Draw"));
            }
            // Calculate win ratios
            double player1WinRatio = (double) player1Wins / totalGames * 100;
            double player2WinRatio = (double) player2Wins / totalGames * 100;
            double drawRatio = (double) draws / totalGames * 100;

            // Log win/loss ratios in the Summary.txt file
            summaryWriter.println("Summary:");
            summaryWriter.println("Player 1 Win Ratio: " + String.format("%.2f", player1WinRatio) + "%");
            summaryWriter.println("Player 2 Win Ratio: " + String.format("%.2f", player2WinRatio) + "%");
            summaryWriter.println("Draw Ratio: " + String.format("%.2f", drawRatio) + "%");

            // Log heuristic win ratios
            summaryWriter.println("\nHeuristic Win Ratios:");
            for (int i = 0; i < heuristicWins.length; i++) {
                double heuristicWinRatio = (double) heuristicWins[i] / totalGames * 100;
                summaryWriter.println("Heuristic " + (i + 1) + " Win Ratio: " + String.format("%.2f", heuristicWinRatio) + "%");
            }

        } catch (IOException e) {
            System.out.println("Error writing to the CSV file.");
            e.printStackTrace();
        }
    }
}
