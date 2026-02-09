public class Graph {
    private final double[][] distanceMatrix; // Holds distances between cities in a 2D array
    private final int numCities;          // Total number of cities

    // Constructor initializes the graph with a given distance matrix
    public Graph(double[][] distanceMatrix) {
        this.distanceMatrix = distanceMatrix; // Set the distance matrix
        this.numCities = distanceMatrix.length; // Set the number of cities based on the matrix size
    }

    // Method to retrieve the distance between two cities
    public double getDistance(int city1, int city2) {
        return distanceMatrix[city1][city2]; // Return the distance from the matrix
    }

    // Method to get the total number of cities in the graph
    public int getNumCities() {
        return numCities; // Return the number of cities
    }
}
