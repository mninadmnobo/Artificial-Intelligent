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
    // Count the number of inversions in a 1D array
    public int getInverseCount(int[] arr) {
        int invCount = 0;
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = i + 1; j < arr.length; j++) {
                if (arr[i] != 0 && arr[j] != 0 && arr[i] > arr[j]) {
                    invCount++;
                }
            }
        }
        return invCount;
    }

    // Check if the board is solvable
    public boolean isSolvable() {
        int[] arr = new int[k * k];
        int index = 0;
        for (int[] row : square) {
            for (int val : row) {
                arr[index++] = val;
            }
        }
        int invCount = getInverseCount(arr);
        if (k % 2 != 0) {
            return invCount % 2 == 0;
        } else {
            int zeroRow = -1;
            for (int i = 0; i < k; i++) {
                for (int j = 0; j < k; j++) {
                    if (square[i][j] == 0) {
                        zeroRow = i;
                        break;
                    }
                }
                if (zeroRow != -1) break;
            }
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

    // Calculate linear conflict heuristic
    public int linearConflict() {
        int count = 0;
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k - 1; j++) {
                for (int l = j + 1; l < k; l++) {
                    if (square[i][j] != 0 && square[i][l] != 0 &&
                            square[i][j] > square[i][l] &&
                            getCorrectRow(square[i][j]) == i &&
                            getCorrectRow(square[i][l]) == i) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    // Calculate linear conflict heuristic as part of the total heuristic
    public int linearConflictHeuristic() {
        return manhattan() + 2 * linearConflict();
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
