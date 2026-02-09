import java.util.ArrayList;

// Main class to run the program
public class CasperFinder {
    public static void main(String[] args) {
        FileManager fileManager = new FileManager("input.txt", "output.txt");
        ArrayList<String> inputLines = fileManager.readInput(); // Read input from file
        StringBuilder output = new StringBuilder(); // Prepare to collect output
        // Read grid dimensions and obstacles
        String[] firstLine = inputLines.getFirst().split(" ");
        int n = Integer.parseInt(firstLine[0]);
        int m = Integer.parseInt(firstLine[1]);
        int k = Integer.parseInt(firstLine[2]);
        GhostSensor ghostSensor = new GhostSensor(n, m, k); // Create GhostSensor instance
        // Read obstacles
        for (int i = 1; i <= k; i++) {
            String[] obstacle = inputLines.get(i).split(" ");
            int u = Integer.parseInt(obstacle[0]);
            int v = Integer.parseInt(obstacle[1]);
            ghostSensor.addObstacle(u, v); // Add obstacle to the grid
        }
        // Print the initial probability grid
        output.append("Initial Probability:\n");
        ghostSensor.printGrid(output); // Show grid after initialization
        // Process commands
        label:
        for (int i = k + 1; i < inputLines.size(); i++) {
            String commandLine = inputLines.get(i);
            String[] commandParts = commandLine.split(" ");
            String command = commandParts[0];
            output.append(String.format("Executing command: %s\n", command)); // Debug print for command execution
            switch (command) {
                case "Q":  // If command is to quit
                    output.append("Bye Casper!\n"); // Farewell message
                    break label; // Exit the loop
                case "C":  // If command is to check position
                    ghostSensor.findMostProbablePosition(output); // Find and print the most probable position
                    break;
                case "R":  // If command is to read sensor data
                    int u = Integer.parseInt(commandParts[1]);
                    int v = Integer.parseInt(commandParts[2]);
                    int b = Integer.parseInt(commandParts[3]);
                    // Apply transition before applying evidence
                    ghostSensor.applyTransition(output); // Update probabilities based on transitions
                    ghostSensor.printGrid(output); // Print grid after transition
                    // Apply evidence based on the sensor reading
                    ghostSensor.applyEvidence(u, v, b, output); // Update probabilities based on sensor data
                    ghostSensor.printGrid(output); // Print grid after evidence application
                    // Normalize probabilities
                    ghostSensor.normalize(output); // Ensure probabilities sum to 1
                    ghostSensor.printGrid(output); // Print normalized probabilities
                    break;
            }
        }
        fileManager.writeOutput(output.toString());
    }
}