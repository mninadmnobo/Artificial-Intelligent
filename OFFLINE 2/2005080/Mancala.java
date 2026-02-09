import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mancala {
    private static final int NUM_OF_BINS = 14; // Total number of bins (6 for each player + 1 Mancala per player)
    private static final int MANCALA_1 = 6; // Index of Player 1's storage bin
    private static final int MANCALA_2 = 13; // Index of Player 2's storage bin
    public int getMancala1Stones() {
        return bins.get(MANCALA_1);
    }
    public int getMancala2Stones() {
        return bins.get(MANCALA_2);
    }
    // Weights for different heuristics
    private static final int W1 = 10; // Weight for heuristic 1
    private static final int W2 = 15; // Weight for heuristic 2
    private static final int W3 = 20; // Weight for heuristic 3
    private static final int W4 = 25; // Weight for heuristic 4

    // Game state variables
    private List<Integer> bins; // Holds the number of stones in each bin
    public int turn; // Represents whose turn it is (1 for Player 1, 2 for Player 2)
    public boolean gameOver; // Becomes true when the game is over
    private int additionalMove; // Tracks additional moves earned
    private boolean hasAdditionalMove;

    public boolean hasAdditionalMove() {
        return hasAdditionalMove;
    }
    private int capture; // Tracks captured stones for the current move

    // Constructor to initialize the game board
    public Mancala() {
        int INITIAL_STONES = 4;
        bins = new ArrayList<>(Collections.nCopies(NUM_OF_BINS, INITIAL_STONES));

        // Set the Mancala (Player 1's and Player 2's storage bins) to 0
        bins.set(MANCALA_1, 0);
        bins.set(MANCALA_2, 0);

        // Initialize the game state
        turn = 1; // Player 1 starts
        gameOver = false;
        additionalMove = 0;
        capture = 0;
    }

    // Print the current game state to a file
    public void printGameState(PrintWriter writer) {
        writer.println("\t6\t5\t4\t3\t2\t1\t");
        writer.println("---\t---\t---\t---\t---\t---\t---\t");
        // Player 2's bins (reverse order)
        writer.print("\t");
        for (int i = MANCALA_2 - 1; i > MANCALA_1; i--) {
            writer.print(bins.get(i) + "\t");
        }
        writer.println("\t-->P2");
        // Player 1 and Player 2 Mancala
        writer.println(bins.get(MANCALA_2) + "\t\t\t\t\t\t\t" + bins.get(MANCALA_1));
        // Player 1's bins
        writer.print("\t");
        for (int i = 0; i < MANCALA_1; i++) {
            writer.print(bins.get(i) + "\t");
        }
        writer.println("\t-->P1");

        writer.println("---\t---\t---\t---\t---\t---\t---\t");
        writer.println("\t1\t2\t3\t4\t5\t6\t");
        writer.println();
    }
    private Mancala deepCopy() {
        Mancala copy = new Mancala();
        copy.bins = new ArrayList<>(this.bins);
        copy.turn = this.turn;
        copy.gameOver = this.gameOver;
        copy.additionalMove = this.additionalMove;
        copy.capture = this.capture;
        copy.hasAdditionalMove = this.hasAdditionalMove;
        return copy;
    }
    public int chooseBestBin(int depth, int heuristicNo) {
        int bestMove = -1;
        int bestValue = Integer.MIN_VALUE;

        // Determine range of bins based on the current player's turn
        int startBin = (turn == 1) ? 0 : 7;
        int endBin = (turn == 1) ? 5 : 12;

        // Iterate through the bins of the current player
        for (int i = startBin; i <= endBin; i++) {
            if (bins.get(i) == 0) continue;  // Skip empty bins
            // Make a deep copy of the current game state
            Mancala gameStateCopy = this.deepCopy();
            gameStateCopy.distributeStones(i);
            // Evaluate the move using minimax
            int moveValue = gameStateCopy.minimax(depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false, heuristicNo);
            if (moveValue > bestValue) {
                bestValue = moveValue;
                bestMove = i;
            }
        }
        return bestMove;
    }
    public int minimax(int depth, int alpha, int beta, boolean maximizingPlayer, int heuristicNo) {
        if (depth == 0 || gameOver || rowEmpty()) {
            return evaluateHeuristic(heuristicNo, additionalMove, capture);
        }
        int value;
        int startBin = (turn == 1) ? 0 : 7;
        int endBin = (turn == 1) ? 5 : 12;

        if (maximizingPlayer) {
            value = Integer.MIN_VALUE;
            for (int i = startBin; i <= endBin; i++) {
                if (bins.get(i) == 0) continue;  // Skip empty bins
                Mancala gameStateCopy = this.deepCopy();
                // Apply the move and recursively call minimax
                gameStateCopy.distributeStones(i);
                int eval = gameStateCopy.minimax(depth - 1, alpha, beta, false, heuristicNo);
                value = Math.max(value, eval);
                alpha = Math.max(alpha, value);
                if (beta <= alpha) {
                    break;  // Beta cut-off
                }
            }
        } else {
            value = Integer.MAX_VALUE;
            for (int i = startBin; i <= endBin; i++) {
                if (bins.get(i) == 0) continue;  // Skip empty bins
                // Make a deep copy of the current game state
                Mancala gameStateCopy = this.deepCopy();
                // Apply the move and recursively call minimax
                gameStateCopy.distributeStones(i);
                int eval = gameStateCopy.minimax(depth - 1, alpha, beta, true, heuristicNo);
                value = Math.min(value, eval);
                beta = Math.min(beta, value);
                if (beta <= alpha) {
                    break;  // Alpha cut-off
                }
            }
        }
        return value;
    }
    // Core game mechanics: choose a bin and distribute stones
    public void distributeStones(int input) {
        int val = bins.get(input);  // Get the number of stones from the selected bin

        if (val == 0) {
            System.out.println("Bin " + input + " is empty, no move made.");
            return;
        }
        bins.set(input, 0);  // Clear the selected bin
        int currentIndex = input;

        // Distribute stones across the bins
        while (val > 0) {
            currentIndex = (currentIndex + 1) % 14;  // 14 is total of 12 bins and 2 mancala storages

            // Skip the opponent's storage bin
            if (turn == 1 && currentIndex == MANCALA_2) continue;
            if (turn == 2 && currentIndex == MANCALA_1) continue;

            bins.set(currentIndex, bins.get(currentIndex) + 1);
            val--;
        }

        // Capture mechanic: If last stone lands in an empty bin on player's side
        if (turn == 1 && currentIndex <= 5 || turn == 2 && currentIndex >= 7 && currentIndex <= 12) {
            if (bins.get(currentIndex) == 1) {
                int oppositeIndex = 12 - currentIndex;
                if (bins.get(oppositeIndex) > 0) {
                    capture = bins.get(oppositeIndex) + bins.get(currentIndex);
                    if (turn == 1) {
                        bins.set(MANCALA_1, bins.get(MANCALA_1) + capture);
                    } else {
                        bins.set(MANCALA_2, bins.get(MANCALA_2) + capture);
                    }
                    bins.set(oppositeIndex, 0);
                    bins.set(currentIndex, 0);
                }
            }
        }
        // Check if the last stone was placed in the player's own storage bin (Mancala)
        if ((turn == 1 && currentIndex == MANCALA_1) || (turn == 2 && currentIndex == MANCALA_2)) {
            additionalMove++;
            hasAdditionalMove = true;  // Player gets an extra turn
        } else {
            turn = (turn == 1) ? 2 : 1;
            hasAdditionalMove = false;
        }
    }
    // Method to check if the game is over (i.e., if one side's pits are empty)
    public boolean rowEmpty() {
        int sumPlayer1 = 0, sumPlayer2 = 0; // Initialize counters for Player 1's and Player 2's sides

        // Count the total number of stones on Player 1's side (bins 0 to 5)
        for (int i = 0; i < 6; i++) {
            sumPlayer1 += bins.get(i);
        }
        // Count the total number of stones on Player 2's side (bins 7 to 12)
        for (int i = 7; i < 13; i++) {
            sumPlayer2 += bins.get(i);
        }
        // If Player 1's side is empty, move remaining stones to Player 2's Mancala
        if (sumPlayer1 == 0) {
            for (int i = 7; i < 13; i++) {
                bins.set(MANCALA_2, bins.get(MANCALA_2) + bins.get(i)); // Move remaining stones to Player 2's Mancala
                bins.set(i, 0); // Clear Player 2's pits
            }
            gameOver = true;
        }
        // If Player 2's side is empty, move remaining stones to Player 1's Mancala
        else if (sumPlayer2 == 0) {
            for (int i = 0; i < 6; i++) {
                bins.set(MANCALA_1, bins.get(MANCALA_1) + bins.get(i)); // Move remaining stones to Player 1's Mancala
                bins.set(i, 0); // Clear Player 1's pits
            }
            gameOver = true;
        }
        return gameOver; // Return whether the game is over
    }
    // Method to print the winner to the output file
    public void getWinner(PrintWriter writer) {
        writer.println("Player 1: " + bins.get(MANCALA_1)); // Player 1's score
        writer.println("Player 2: " + bins.get(MANCALA_2)); // Player 2's score

        // Determine the winner
        if (bins.get(MANCALA_1) > bins.get(MANCALA_2)) {
            writer.println("Player 1 is the winner");
        } else if (bins.get(MANCALA_1) < bins.get(MANCALA_2)) {
            writer.println("Player 2 is the winner");
        } else {
            writer.println("It's a tie!");
        }
    }
    // Heuristic 1: Difference between the players' storage bins (Mancala)
    public int heuristic1() {
        return bins.get(MANCALA_2) - bins.get(MANCALA_1);
    }
    // Heuristic 2: Storage difference and stone counts
    public int heuristic2() {
        int player1Stones = 0;
        int player2Stones = 0;

        // Count Player 1's stones
        for (int i = 0; i < 6; i++) {
            player1Stones += bins.get(i);
        }
        // Count Player 2's stones
        for (int i = 7; i < 13; i++) {
            player2Stones += bins.get(i);
        }

        return W1 * (bins.get(MANCALA_1) - bins.get(MANCALA_2)) + W2 * (player1Stones - player2Stones);
    }
    // Heuristic 3: Adds the impact of additional moves into the heuristic
    public int heuristic3(int additionalMoves) {
        return heuristic2() + W3 * additionalMoves;
    }
    // Heuristic 4: Includes both additional moves and captured stones
    public int heuristic4(int additionalMoves, int capturedStones) {
        return heuristic3(additionalMoves) + W4 * capturedStones;
    }
    // Evaluate the board state based on the selected heuristic
    public int evaluateHeuristic(int heuristicNo, int additionalMoves, int capturedStones) {
        return switch (heuristicNo) {
            case 2 -> heuristic2();
            case 3 -> heuristic3(additionalMoves);
            case 4 -> heuristic4(additionalMoves, capturedStones);
            default -> heuristic1(); // Default to heuristic 1
        };
    }
}
