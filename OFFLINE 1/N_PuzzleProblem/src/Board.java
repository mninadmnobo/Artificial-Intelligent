import java.util.Arrays;

public class Board {
    private final int k; // Size of the board (k x k)
    private final int[][] square; // 2D array representing the board
    private int Gn; // Cost to reach this board (g(n))
    private int Hn; // Heuristic estimate from this board to goal (h(n))
    private Board parent; // Parent board for tracking the path

    // Constructor to initialize the board with size k
    public Board(int k) {
        this.k = k;
        this.square = new int[k][k];
        this.parent = null;
    }

    // Setter and Getter methods
    public void setParent(Board b) { this.parent = b; }
    public Board getParent() { return parent; }
    public void setGn(int gn) { this.Gn = gn; }
    public void setHn(int hn) { this.Hn = hn; }
    public int getGn() { return Gn; }
    public int getHn() { return Hn; }

    // Insert a value into the board at a specified position
    public void insertValue(int row, int col, int value) {
        this.square[row][col] = value;
    }

    // Get the board grid
    public int[][] getGrid() {
        return square;
    }

    // Counts the number of inversions in the given 1D array
    public int getInverseCount(int[] arr) {
        int invCount = 0; // Initialize the inversion count to 0

        // Loop through each pair of tiles in the array
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = i + 1; j < arr.length; j++) {
                // Check if arr[i] and arr[j] are non-zero and arr[i] is greater than arr[j]
                if (arr[i] != 0 && arr[j] != 0 && arr[i] > arr[j]) {
                    invCount++; // Increment the inversion count
                }
            }
        }
        return invCount; // Return the total number of inversions
    }

    // Checks if the board configuration is solvable
    public boolean isSolvable() {
        int[] arr = new int[k * k]; // Create a 1D array to hold the board values
        int index = 0; // Index for the 1D array

        // Flatten the 2D board into the 1D array
        for (int[] row : square) { // Iterate over each row in the board
            for (int val : row) { // Iterate over each value in the row
                arr[index++] = val; // Add the value to the 1D array
            }
        }

        // Get the number of inversions in the flattened array
        int invCount = getInverseCount(arr);

        // Determine solvability based on the size of the board
        if (k % 2 != 0) { // If the board size is odd
            return invCount % 2 == 0; // Solvable if the number of inversions is even
        } else { // If the board size is even
            int zeroRow = -1; // Variable to store the row index of the blank tile

            // Find the row index of the blank tile (0)
            for (int i = 0; i < k; i++) { // Iterate over each row
                for (int j = 0; j < k; j++) { // Iterate over each column in the row
                    if (square[i][j] == 0) { // Check if the current tile is the blank tile
                        zeroRow = i; // Store the row index of the blank tile
                        break; // Exit the column loop
                    }
                }
                if (zeroRow != -1) break; // Exit the row loop if blank tile is found
            }

            // Solvability condition for even-sized boards
            // Solvable if the number of inversions is even and the blank tile row index is odd, or vice versa
            return (invCount % 2 == 0) != (zeroRow % 2 == 0);
        }
    }


    // Calculate the Hamming distance heuristic
    public int hammingDistance() {
        int hammingDistance = 0;
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                if (square[i][j] != 0 && square[i][j] != (i * k + j + 1)) {
                    hammingDistance++;
                }
            }
        }
        return hammingDistance;
    }

    // Get correct row and column for a value
    public int getCorrectRow(int val) { return (val - 1) / k; }
    public int getCorrectColumn(int val) { return (val - 1) % k; }

    // Calculate the Manhattan distance heuristic
    public int manhattan() {
        int manhattanDist = 0;
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                if (square[i][j] != 0) {
                    manhattanDist += Math.abs(getCorrectRow(square[i][j]) - i) +
                            Math.abs(getCorrectColumn(square[i][j]) - j);
                }
            }
        }
        return manhattanDist;
    }

    // Print the board
    public void printBoard() {
        System.out.println("----");
        for (int[] row : square) {
            for (int val : row) {
                System.out.print((val == 0 ? "*" : val) + " ");
            }
            System.out.println();
        }
        System.out.println("----");
    }

    // Swap two values on the board
    public void swapVal(int rowSrc, int rowDest, int colSrc, int colDest) {
        int temp = square[rowSrc][colSrc];
        square[rowSrc][colSrc] = square[rowDest][colDest];
        square[rowDest][colDest] = temp;
    }

    // Override equals and hashCode for proper functioning in HashSet and HashMap
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Board board = (Board) o;
        return k == board.k && Arrays.deepEquals(square, board.square);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(square);
    }
}
