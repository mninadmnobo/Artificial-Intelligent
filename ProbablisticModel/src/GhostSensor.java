import java.util.ArrayList;
// GhostSensor class to manage Casper's probabilities
class GhostSensor {
    private final int n;
    private final int m;
    private final int k;  // Grid dimensions and number of obstacles
    private double[][] grid;   // Grid to hold probabilities of Casper's location
    private final ArrayList<int[]> obstacles; // List to store positions of obstacles
    // Constructor to initialize grid and obstacles
    public GhostSensor(int n, int m, int k) {
        this.n = n;  // Set the number of rows
        this.m = m;  // Set the number of columns
        this.k = k;  // Set the number of obstacles
        this.grid = new double[n][m]; // Initialize the probability grid
        this.obstacles = new ArrayList<>(); // Initialize the list for obstacles
        initializeGrid(); // Initialize the grid probabilities
    }
    // Initialize the grid with equal probabilities for all non-obstacle cells
    private void initializeGrid() {
        double initialProbability = 1.0 / (n * m - k); // Calculate initial probability for each empty cell
        for (int i = 0; i < n; i++) { // Iterate over rows
            for (int j = 0; j < m; j++) { // Iterate over columns
                grid[i][j] =  (isObstacle(i, j)) ? 0 : initialProbability; // Set probability based on obstacle presence
            }
        }
    }
    // Function to add obstacles to the grid
    public void addObstacle(int u, int v) {
        obstacles.add(new int[]{u, v}); // Add the obstacle position to the list
        grid[u][v] = 0; // Set probability of obstacle cell to 0
    }
    // Check if a cell is an obstacle
    private boolean isObstacle(int u, int v) {
        for (int[] obstacle : obstacles) { // Check against all obstacles
            if (obstacle[0] == u && obstacle[1] == v) { // If the cell matches an obstacle
                return true; // It's an obstacle
            }
        }
        return false; // It's not an obstacle
    }
    // Print the current probability grid
    public void printGrid(StringBuilder output) {
        output.append("Current Probability Grid:\n");
        for (double[] row : grid) { // Iterate over each row
            for (double value : row) { // Print each cell value
                output.append(String.format("%.4f\t", value)); // Format output
            }
            output.append("\n"); // New line after each row
        }
        output.append("\n"); // Additional newline for better readability
    }
    // Apply the transition model based on Casper's movements
    public void applyTransition(StringBuilder output) {
        output.append("Applying transition model...\n");
        double[][] newGrid = new double[n][m]; // Create a new grid to store updated probabilities
        for (int i = 0; i < n; i++) { // Iterate over rows
            for (int j = 0; j < m; j++) { // Iterate over columns
                if (!isObstacle(i, j)) { // Only process non-obstacle cells
                    newGrid[i][j] = calculateTransition(i, j); // Calculate new probability for the cell
                    output.append(String.format("Transition applied at (%d, %d): %.4f\n", i, j, newGrid[i][j]));
                }
            }
        }
        grid = newGrid; // Update the grid with new probabilities
    }
    // Calculate the new probability for a cell based on its neighbors
    private double calculateTransition(int u, int v) {
        double totalProbability = 0; // Initialize total probability
        int validEdges = countEdges(u,v);
        // Probability of moving to an adjacent cell
        double p = 0.9;
        if(validEdges == 0) {
            return grid[u][v];
        }
        // Directions for edge movements (up, down, left, right)
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] dir : directions) { // Iterate over each direction
            int newU = u + dir[0]; // New row index
            int newV = v + dir[1]; // New column index
            // Check if the new position is within bounds and not an obstacle
            if (isInBounds(newU, newV) && !isObstacle(newU, newV)) {
                // Update total probability considering the edge movement probability
                totalProbability += grid[newU][newV] * (p / countEdges(u, v));
            }
        }
        // Stay in the same cell (add that probability)
        totalProbability += grid[u][v] * (1 - p); // Add the probability of staying in the same cell
        return totalProbability; // Return the calculated probability
    }
    // Count edges around a cell (how many adjacent cells are non-obstacle)
    private int countEdges(int u, int v) {
        int count = 0; // Initialize edge count
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; // Directions for edge checking
        for (int[] dir : directions) { // Iterate over each direction
            int newU = u + dir[0]; // New row index
            int newV = v + dir[1]; // New column index
            // Check if the new position is within bounds and not an obstacle
            if (isInBounds(newU, newV) && !isObstacle(newU, newV)) {
                count++; // Increment count for valid edges
            }
        }
        // Ensure that we have at least one edge to avoid division by zero
        return count > 0 ? count : 1;
    }
    // Check if a cell is within the grid bounds
    private boolean isInBounds(int u, int v) {
        return u >= 0 && u < n && v >= 0 && v < m; // Return true if within bounds
    }
    // Apply evidence based on sensor readings
    public void applyEvidence(int u, int v, int b,StringBuilder output) {
        output.append(String.format("Applying evidence at (%d, %d) with value %d.\n", u, v, b));
        // Sensor accuracy (85%)
        double r = 0.85;
        double evidenceMultiplier = (b == 1) ? r : (1 - r); // Multiplier for detected cell
        double nonEvidenceMultiplier = (b == 1) ? (1 - r) : r; // Multiplier for non-detected cells
        // Update grid based on the sensor reading
        for (int i = 0; i < n; i++) { // Iterate over rows
            for (int j = 0; j < m; j++) { // Iterate over columns
                // Check if cell is around the detected cell
                double distance = Math.abs(i - u) + Math.abs(j - v);
                if (distance <= 1) {
                    // Cells around (u, v) get adjusted probabilities
                    grid[i][j] *= (i == u && j == v) ? evidenceMultiplier : nonEvidenceMultiplier; // Adjust based on detection
                    output.append(String.format("Evidence applied at (%d, %d): new probability = %.4f\n", i, j, grid[i][j]));
                } else {
                    grid[i][j] *= (1 - r); // Apply default multiplier for non-surrounding cells
                    output.append(String.format("Non-evidence applied at (%d, %d): new probability = %.4f\n", i, j, grid[i][j]));
                }
            }
        }
    }
    // Normalize the grid so that probabilities sum to 1
    public void normalize(StringBuilder output) {
        output.append("Normalizing the grid...");
        double sum = 0; // Initialize sum for normalization
        for (double[] row : grid) { // Iterate over each row
            for (double value : row) { // Sum all values
                sum += value; // Accumulate total probability
            }
        }
        if(sum > 0) {
            for (int i = 0; i < n; i++) { // Iterate over rows for normalization
                for (int j = 0; j < m; j++) { // Iterate over columns
                    grid[i][j] /= sum; // Normalize each cell
                }
            }
            output.append("Grid normalized.");
        }else{
            output.append("Normalization skipped: sum is 0.");
        }
    }
    // Find the most probable position of Casper
    public void findMostProbablePosition(StringBuilder output) {
        double maxProb = -1; // Initialize max probability
        int posX = -1, posY = -1; // Initialize position
        for (int i = 0; i < n; i++) { // Iterate over rows
            for (int j = 0; j < m; j++) { // Iterate over columns
                if (grid[i][j] > maxProb) { // Check for a new max probability
                    maxProb = grid[i][j]; // Update max probability
                    posX = i; // Update position
                    posY = j; // Update position
                }
            }
        }
        // Print the most probable position found
        output.append(String.format("Casper is most probably at (%d, %d) with probability %.4f\n", posX, posY, maxProb)); // Output position
    }
}