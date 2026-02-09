import java.io.*;

public class PuzzleSolver {

    public static void main(String[] args) {
        String inputFile = "input.txt";
        String outputFile = "output.txt";

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            // Read the size of the puzzle
            int k = Integer.parseInt(reader.readLine());
            Puzzle puzzle = new Puzzle(k);

            // Read the puzzle grid from the file and populate the puzzle
            for (int i = 0; i < k; i++) {
                String[] line = reader.readLine().split(" ");
                for (int j = 0; j < k; j++) {
                    int val = line[j].equals("*") ? 0 : Integer.parseInt(line[j]);
                    puzzle.insertValue(i,j, val);
                }
            }
            // Print the initial board state
            puzzle.printBoard();

            // Check if the puzzle is solvable and write result to output
            if (puzzle.isSolvable()) {
                writer.write("Puzzle is Solvable\n");
                System.out.println("Puzzle is Solvable");
                // Perform A* search with different heuristics
                puzzle.AStarSearch(1);  // Hamming distance heuristic
                puzzle.AStarSearch(2);  // Manhattan distance heuristic
                puzzle.AStarSearch(3);  // Linear conflict heuristic
            } else {
                writer.write("Puzzle is NOT Solvable\n");
                System.out.println("Puzzle is NOT Solvable");
            }

        } catch (IOException ignored) {
        }
    }
}
