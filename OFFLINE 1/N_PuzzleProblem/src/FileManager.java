import java.io.*;
public class FileManager {
    private final String inputFile;
    public FileManager() {
        this.inputFile = "input.txt";
    }
    // Reads the size of the puzzle from the input file
    public int readPuzzleSize() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            return Integer.parseInt(reader.readLine());
        }
    }
    // Reads the puzzle grid from the input file
    public int[][] readPuzzleGrid(int size) throws IOException {
        int[][] grid = new int[size][size];
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            // Skip the size line
            reader.readLine();
            for (int i = 0; i < size; i++) {
                String[] line = reader.readLine().split(" ");
                for (int j = 0; j < size; j++) {
                    grid[i][j] = line[j].equals("*") ? 0 : Integer.parseInt(line[j]);
                }
            }
        }
        return grid;
    }
}
