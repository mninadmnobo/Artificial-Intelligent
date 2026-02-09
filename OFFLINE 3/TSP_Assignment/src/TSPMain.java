import java.io.*;
import java.util.*;

public class TSPMain {
    public static final String DATA_FOLDER = "src/data";       // Folder containing .tsp input files
    public static final String REPORT_FOLDER = "src/report";   // Folder for storing output reports
    public static final String CSV_FILE = "src/summary.csv"; // CSV file for summary

    public static void main(String[] args) throws IOException {
        System.out.println("Starting TSP processing...");

        // Create report directory if it doesn't exist
        File reportDir = new File(REPORT_FOLDER);
        if (!reportDir.exists()) {
            if (reportDir.mkdirs()) {
                System.out.println("Created report folder: " + REPORT_FOLDER);
            } else {
                System.err.println("Failed to create report folder: " + REPORT_FOLDER);
                return;
            }
        }
        // Initialize the CSV file and write headers
        try (BufferedWriter csvWriter = new BufferedWriter(new FileWriter(CSV_FILE))) {
            csvWriter.write("File Name,Number of Cities,Constructive Heuristic,Perturbative Heuristic,Semi-Greedy Degree,Initial Distance,Optimized Distance\n");

            // Process each TSP file in the data folder
            File dataDir = new File(DATA_FOLDER);
            File[] tspFiles = dataDir.listFiles((dir, name) -> name.endsWith(".tsp"));
            if (tspFiles == null || tspFiles.length == 0) {
                System.out.println("No .tsp files found in the data folder: " + DATA_FOLDER);
                return;
            }
            List<Thread> threads = getThreads(tspFiles, csvWriter);

            // Wait for all threads to finish
            for (Thread thread : threads) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("All files processed.");
        }
    }

    private static List<Thread> getThreads(File[] tspFiles, BufferedWriter csvWriter) {
        List<Thread> threads = new ArrayList<>();
        for (File tspFile : tspFiles) {
            Thread thread = new Thread(() -> {
                try {
                    StringBuilder localCsvData = new StringBuilder();
                    System.out.println("Processing file: " + tspFile.getName());

                    processTSPFile(tspFile, localCsvData); // Each thread writes to its own buffer
                    synchronized (csvWriter) {
                        csvWriter.write(localCsvData.toString()); // Merge results
                        csvWriter.flush();
                    }
                    System.out.println("Completed processing: " + tspFile.getName());

                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            threads.add(thread);
            thread.start();
        }
        return threads;
    }

    // Process the TSP file, calculate distances, and run heuristics
    private static void processTSPFile(File tspFile, StringBuilder csvWriter) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(tspFile));
        String line;
        String name = null, comment = null, type = null, edgeWeightType = null;
        int dimension = 0;
        List<double[]> coordinates = new ArrayList<>();

        // Read metadata and coordinates from the .tsp file
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("NAME")) {
                name = line.split(":")[1].trim();
            } else if (line.startsWith("COMMENT")) {
                comment = line.split(":")[1].trim();
            } else if (line.startsWith("TYPE")) {
                type = line.split(":")[1].trim();
            } else if (line.startsWith("DIMENSION")) {
                dimension = Integer.parseInt(line.split(":")[1].trim());
            } else if (line.startsWith("EDGE_WEIGHT_TYPE")) {
                edgeWeightType = line.split(":")[1].trim();
            } else if (line.startsWith("NODE_COORD_SECTION")) {
                break;
            }
        }

        // Read coordinates
        while ((line = reader.readLine()) != null && !line.equals("EOF")) {
            String[] parts = line.trim().split("\\s+");
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            coordinates.add(new double[]{x, y});
        }
        reader.close();

        if (name == null) {
            name = tspFile.getName().replace(".tsp", "");
        }
        File outputFile = new File(REPORT_FOLDER, name + "_report.txt");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            writer.write("NAME: " + name + "\n");
            writer.write("COMMENT: " + comment + "\n");
            writer.write("TYPE: " + type + "\n");
            writer.write("DIMENSION: " + dimension + "\n");
            writer.write("EDGE_WEIGHT_TYPE: " + edgeWeightType + "\n\n");

            writer.write("COORDINATES:\n");
            for (int i = 0; i < coordinates.size(); i++) {
                double[] coord = coordinates.get(i);
                writer.write((i + 1) + ": " + coord[0] + " " + coord[1] + "\n");
            }
            writer.write("\n");

            double[][] distanceMatrix = calculateDistanceMatrix(coordinates);
            writer.write("DISTANCE MATRIX:\n");
            for (double[] row : distanceMatrix) {
                for (double value : row) {
                    writer.write(String.format("%.1f ", value));
                }
                writer.write("\n");
            }
            writer.write("\n");

            Graph graph = new Graph(distanceMatrix);
            TSPHeuristics heuristics = new TSPHeuristics(graph);

            //String[] heuristicsNames = {"Nearest Neighbour Heuristic", "Nearest Insertion", "Cheapest Insertion", "Farthest Insertion", "Random Insertion", "Greedy Heuristic"};
            String[] heuristicsNames = {"Nearest Neighbour Heuristic", "Nearest Insertion", "Cheapest Insertion", "Farthest Insertion"};
            //String[] optimizationMethods = {"2-opt", "2.5-opt", "Node Shift", "Node Swap", "3-opt", "Or-opt"};
            String[] optimizationMethods = {"2-opt", "2.5-opt", "Node Shift", "Node Swap"};


            // Process each heuristic and semi-greedy degree sequentially
            for (int heuristicIndex = 0; heuristicIndex < heuristicsNames.length; heuristicIndex++) {
                for (int semiGreedyDegree : new int[]{1, 3, 5}) {
                    StringBuilder localResult = new StringBuilder();
                    List<Integer> tour;

                    switch (heuristicIndex) {
                        case 0:
                            tour = heuristics.nearestNeighbourTour(semiGreedyDegree);
                            break;
                        case 1:
                            tour = heuristics.nearestInsertionTour(semiGreedyDegree);
                            break;
                        case 2:
                            tour = heuristics.cheapestInsertionTour(semiGreedyDegree);
                            break;
                        case 3:
                            tour = heuristics.farthestInsertionTour(semiGreedyDegree);
                            break;
//                        case 4:
//                            tour = heuristics.randomInsertionTour();
//                            break;
//                        case 5:
//                            tour = heuristics.greedyHeuristic();
//                            break;
                        default:
                            throw new IllegalStateException("Unexpected heuristic index: " + heuristicIndex);
                    }

                    double initialDistance = heuristics.calculateTourDistance(tour);
                    localResult.append("\n===========================\n");
                    localResult.append(String.format("Heuristic: %s (Semi-Greedy Degree: %d)\n", heuristicsNames[heuristicIndex], semiGreedyDegree));
                    localResult.append("===========================\n");
                    localResult.append(String.format("Initial Tour: %s\n", tour));
                    localResult.append(String.format("Initial Distance: %.2f\n\n", initialDistance));

                    // Optimize the tour using all optimization methods
                    for (int optimizationIndex = 0; optimizationIndex < optimizationMethods.length; optimizationIndex++) {
                        List<Integer> optimizedTour = new ArrayList<>(tour);

                        switch (optimizationIndex) {
                            case 0:
                                optimizedTour = heuristics.optimizeTourWithTwoOpt(optimizedTour,distanceMatrix);
                                break;
                            case 1:
                                optimizedTour = heuristics.optimizeTourWithTwoPointFiveOpt(optimizedTour,distanceMatrix);
                                break;
                            case 2:
                                optimizedTour = heuristics.optimizeTourWithNodeShift(optimizedTour);
                                break;
                            case 3:
                                optimizedTour = heuristics.optimizeTourWithNodeSwap(optimizedTour);
                                break;
//                            case 4:
//                                optimizedTour = heuristics.optimizeTourWithThreeOpt(optimizedTour);
//                                break;
//                            case 5:
//                                optimizedTour = heuristics.optimizeTourWithOrOpt(optimizedTour);
//                                break;
                            default:
                                throw new IllegalStateException("Unexpected optimization index: " + optimizationIndex);
                        }

                        double optimizedDistance = heuristics.calculateTourDistance(optimizedTour);
                        localResult.append(String.format("Optimized with %s:\n", optimizationMethods[optimizationIndex]));
                        localResult.append(String.format("Tour: %s\n", optimizedTour));
                        localResult.append(String.format("Distance: %.2f\n\n", optimizedDistance));

                        // Append results to the shared CSV writer
                        csvWriter.append(String.format("%s,%d,%s,%s,%d,%.2f,%.2f\n",
                                name, dimension, heuristicsNames[heuristicIndex], optimizationMethods[optimizationIndex],
                                semiGreedyDegree, initialDistance, optimizedDistance));
                    }
                    // Append local results to the output file
                    writer.write(localResult.toString());
                }
            }
        }
    }

    // Calculates a distance matrix for given coordinates, storing distances between each pair of cities
    private static double[][] calculateDistanceMatrix(List<double[]> coordinates) {
        int dimension = coordinates.size();
        double[][] distanceMatrix = new double[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                if (i == j) {
                    distanceMatrix[i][j] = 0; // Distance from a city to itself is 0
                } else {
                    double dx = coordinates.get(i)[0] - coordinates.get(j)[0];
                    double dy = coordinates.get(i)[1] - coordinates.get(j)[1];
                    // Calculate Euclidean distance
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    distanceMatrix[i][j] = distance;
                    distanceMatrix[j][i] = distance; // Symmetric value
                }
            }
        }
        return distanceMatrix;
    }
}
