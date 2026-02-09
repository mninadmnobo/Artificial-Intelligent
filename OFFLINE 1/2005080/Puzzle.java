import java.io.IOException;
import java.util.*;

public class Puzzle {
    private final Board board; // The current state of the board
    private final int k; // Size of the board (k x k)
    private int explored = 0; // Counter for total nodes explored
    private int expanded = 0; // Counter for nodes expanded
    private final int[] dx = {1, -1, 0, 0}; // Direction vectors for moving up, down, left, right
    private final int[] dy = {0, 0, 1, -1}; // Direction vectors for moving up, down, left, right

    // Constructor to initialize the graph with a board size k
    public Puzzle(int k) {
        this.k = k;
        this.board = new Board(k); // Create a new Board object with size k
    }

    // Inserts a value into the board at a specified position
    public void insertValue(int row, int col, int val) {
        board.insertValue(row, col, val);
    }

    // Prints the current state of the board
    public void printBoard() throws IOException {
        board.printBoard();
    }

    // Checks if the current board configuration is solvable
    public boolean isSolvable() {
        return board.isSolvable();
    }

    // Recursively prints the path from the start board to the given board
    public void printPath(Board b) {
        if (b.getParent() != null) {
            printPath(b.getParent()); // Recursive call to print the path from the parent
        }
        b.printBoard(); // Print the current board
    }

    // Prints a message indicating which heuristic is being used
    private void printHeuristicMessage(int heuristic) {
        switch (heuristic) {
            case 1:
                System.out.println("Performing A* Search using Hamming distance heuristic");
                break;
            case 2:
                System.out.println("Performing A* Search using Manhattan distance heuristic");
                break;
            default:
                throw new IllegalArgumentException("Invalid heuristic value");
        }
    }

    // Checks if the given board is the goal state
    private boolean isGoal(Board board) {
        int[][] goal = new int[k][k]; // Create a goal board with values in order
        for (int i = 0; i < k * k - 1; i++) {
            goal[i / k][i % k] = i + 1; // Fill the goal board with values 1 through k*k-1
        }
        return Arrays.deepEquals(board.getGrid(), goal); // Check if current board matches goal
    }

    // Prints the result after the search is completed
    private void printResult(Board board, int expanded, int explored) {
        System.out.println("Cost: " + board.getGn()); // Cost to reach the goal
        System.out.println("Expanded: " + expanded); // Number of nodes expanded
        System.out.println("Explored: " + explored); // Number of nodes explored
    }
    public void AStarSearch(int heuristic) throws IOException {
        printHeuristicMessage(heuristic); // Print which heuristic is used
        expanded = 0;
        // Priority queue to store the boards based on their f(n) = g(n) + h(n) value
        PriorityQueue<Board> openList = new PriorityQueue<>((b1, b2) -> {
            int f1 = b1.getGn() + b1.getHn();
            int f2 = b2.getGn() + b2.getHn();

            // Primary comparison by f(n)
            if (f1 != f2) {
                return Integer.compare(f1, f2);
            }
            // Secondary comparison by h(n) if f(n) is the same
            return Integer.compare(b1.getHn(), b2.getHn());
        });
        openList.add(board); // Add the starting board to the priority queue
        explored = 1;

        Set<Board> closedSet = new HashSet<>(); // Set to keep track of closed (expanded) boards
        Set<Board> visited = new HashSet<>(); // Set to keep track of visited boards (to avoid revisiting)

        while (!openList.isEmpty()) {
            // Find and remove the board with the lowest cost from the open list
            Board topBoard = openList.poll();
            expanded++;

            if (closedSet.contains(topBoard)) {
                // Skip this board if it has already been expanded
                continue;
            }

            // Mark this board as expanded and update counters
            closedSet.add(topBoard);

            if (isGoal(topBoard)) {
                printResult(topBoard, expanded, explored);
                printPath(topBoard);
                return;
            }

            // Process neighbors and add valid new boards to the open list
            processNeighbours(topBoard, heuristic, openList, visited);
        }
    }
    // Checks if the given position is outside the board boundaries
    private boolean isOutSide(int x, int y) {
        return x < 0 || x >= k || y < 0 || y >= k;
    }

    // Processes all valid neighbors of the current board
    private void processNeighbours(Board topBoard, int heuristic, PriorityQueue<Board> openList, Set<Board> visited) {
        int zeroX = -1, zeroY = -1;

        // Locate the position of the empty tile (0) on the board
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                if (topBoard.getGrid()[i][j] == 0) {
                    zeroX = i;
                    zeroY = j;
                    break; // Exit the loop once the empty tile is found
                }
            }
            if (zeroX != -1) break; // Exit the outer loop if the empty tile is found
        }

        // Iterate through possible moves (up, down, left, right)
        for (int i = 0; i < 4; i++) {
            int newX = zeroX + dx[i]; // Calculate new x position
            int newY = zeroY + dy[i]; // Calculate new y position

            // Skip if the new position is outside the board boundaries
            if (isOutSide(newX, newY)) continue;

            // Create a copy of the current board
            Board newBoard = new Board(k);
            for (int j = 0; j < k; j++) {
                System.arraycopy(topBoard.getGrid()[j], 0, newBoard.getGrid()[j], 0, k);
            }
            newBoard.swapVal(zeroX, newX, zeroY, newY); // Move the empty tile to the new position

            // Skip if the new board is the same as the parent board (to avoid revisiting)
            if (topBoard.getParent() != null && newBoard.equals(topBoard.getParent())) {
                continue;
            }

            // Set the parent, cost, and heuristic for the new board
            newBoard.setParent(topBoard);
            newBoard.setGn(topBoard.getGn() + 1); // Increment the path cost
            setHeuristic(newBoard, heuristic); // Compute heuristic for the new board

            // Skip if the new board was already visited
            if (visited.contains(newBoard)) continue;

            // Add the new board to the open list for further exploration
            openList.add(newBoard);
            explored++;
            visited.add(newBoard); // Mark this new board as visited
        }
    }

    // Sets the heuristic value for a given board based on the specified heuristic
    private void setHeuristic(Board board, int heuristic) {
        switch (heuristic) {
            case 1:
                board.setHn(board.hammingDistance()); // Set Hamming distance heuristic
                break;
            case 2:
                board.setHn(board.manhattan()); // Set Manhattan distance heuristic
                break;
            default:
                throw new IllegalArgumentException("Invalid heuristic value");
        }
    }
}
