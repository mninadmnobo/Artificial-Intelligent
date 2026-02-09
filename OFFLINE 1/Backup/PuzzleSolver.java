import java.io.IOException;

public class PuzzleSolver {

    public static void main(String[] args) {
        FileManager fileManager = new FileManager();
        try {
            // Read puzzle size and grid from the file
            int k = fileManager.readPuzzleSize();
            int[][] grid = fileManager.readPuzzleGrid(k);

            // Create and initialize the puzzle
            Puzzle puzzle = new Puzzle(k);
            for (int i = 0; i < k; i++) {
                for (int j = 0; j < k; j++) {
                    puzzle.insertValue(i, j, grid[i][j]);
                }
            }
            // Print the initial board state
            puzzle.printBoard();

            // Check if the puzzle is solvable and write result to output
            if (puzzle.isSolvable()) {
                System.out.println("Puzzle is Solvable");
                // Perform A* search with different heuristics
                puzzle.AStarSearch(1);  // Hamming distance heuristic
                puzzle.AStarSearch(2);  // Manhattan distance heuristic
            } else {
                System.out.println("Puzzle is NOT Solvable");
            }
        } catch (IOException e) {
            System.err.println("An error occurred during file operations: " + e.getMessage());
        }
    }
}
