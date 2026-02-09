import java.util.*;

public class TSPHeuristics {
    private final Graph graph;

    public TSPHeuristics(Graph graph) {
        this.graph = graph;
    }

    //------------ Helper Methods ------------//

    /**
     * Calculate the total distance of a tour.
     * Handles circular tours by considering the connection from the last city back to the first.
     * @param tour Tour represented as a list of city indices.
     * @return Total distance of the tour.
     */
    public double calculateTourDistance(List<Integer> tour) {
        double distance = 0;
        for (int i = 0; i < tour.size() - 1; i++) {
            distance += graph.getDistance(tour.get(i), tour.get(i + 1));
        }
        // Add distance from the last city back to the first city
        distance += graph.getDistance(tour.get(tour.size() - 1), tour.get(0));
        return distance;
    }

    /**
     * Perform a 2-opt swap by reversing the segment between indices i and j.
     * @param tour Tour represented as a list of city indices.
     * @param i Start index of the segment to reverse.
     * @param j End index of the segment to reverse.
     * @return New tour after applying the 2-opt swap.
     */
    public static List<Integer> twoOptSwap(List<Integer> tour, int i, int j) {
        List<Integer> newTour = new ArrayList<>(tour.subList(0, i));
        List<Integer> reversed = new ArrayList<>(tour.subList(i, j + 1));
        Collections.reverse(reversed);
        newTour.addAll(reversed);
        newTour.addAll(tour.subList(j + 1, tour.size()));
        return newTour;
    }

    /**
     * Find the best insertion position for a city to minimize the tour length.
     * @param tour Current tour.
     * @param newCity City to be inserted.
     * @return Best insertion position for the city.
     */
    private int findBestInsertionPosition(List<Integer> tour, int newCity) {
        int bestPosition = 0;
        double minIncrease = Double.MAX_VALUE;

        for (int i = 0; i < tour.size(); i++) {
            int cityA = tour.get(i);
            int cityB = tour.get((i + 1) % tour.size());
            double increase = graph.getDistance(cityA, newCity) +
                    graph.getDistance(newCity, cityB) - graph.getDistance(cityA, cityB);

            if (increase < minIncrease) {
                minIncrease = increase;
                bestPosition = i + 1;
            }
        }
        return bestPosition;
    }

    //------------ Heuristics ------------//
    /**
     * Nearest Neighbour Heuristic
     * Workflow:
     * 1. Start with city 0.
     * 2. At each step, visit the nearest unvisited city.
     * 3. Repeat until all cities are visited, then return to the starting city.
     * @return Constructed tour as a list of city indices.
     */
    public List<Integer> nearestNeighbourTour(int semiGreedyDegree) {
        int numCities = graph.getNumCities();
        boolean[] visited = new boolean[numCities];
        List<Integer> tour = new ArrayList<>();
        Random random = new Random();

        // Start from city 0
        int currentCity = 0;
        tour.add(currentCity);
        visited[currentCity] = true;

        while (tour.size() < numCities) {
            List<int[]> nearestCities = new ArrayList<>();

            // Find the nearest unvisited city
            for (int i = 0; i < numCities; i++) {
                if (!visited[i]) {
                    nearestCities.add(new int[]{i, (int) graph.getDistance(currentCity, i)});
                }
            }
            // Sort the cities by distance (ascending order)
            nearestCities.sort(Comparator.comparingInt(o -> o[1]));

            // Select a random city from the top `semiGreedyDegree` nearest cities
            int candidateLimit = Math.min(semiGreedyDegree, nearestCities.size());
            // Pick a random city from the top available candidates
            int randomIndex = random.nextInt(candidateLimit);
            int chosenCity = nearestCities.get(randomIndex)[0];


            // Add the chosen city to the tour
            tour.add(chosenCity);
            visited[chosenCity] = true;
            currentCity = chosenCity;
        }

        tour.add(tour.get(0)); // Close the tour by returning to the starting city
        return tour;
    }

    /**
     * Nearest Insertion Heuristic
     * Workflow:
     * 1. Start with city 0 as the initial tour.
     * 2. For each iteration, find the unvisited city closest to any city in the current tour.
     * 3. Sort unvisited cities by minimum distance (ascending).
     * 4. Select a random city from the top `semiGreedyDegree` candidates.
     * 5. Insert the chosen city into the position that minimizes the increase in tour length.
     * 6. Repeat until all cities are visited, then close the tour.
     */
    public List<Integer> nearestInsertionTour(int semiGreedyDegree) {
        List<Integer> tour = new ArrayList<>();
        tour.add(0); // Start with city 0
        boolean[] visited = new boolean[graph.getNumCities()];
        visited[0] = true;

        Random random = new Random();

        while (tour.size() < graph.getNumCities()) {
            List<int[]> nearestCities = new ArrayList<>();

            // Find the nearest unvisited cities to the current tour
            for (int i = 0; i < graph.getNumCities(); i++) {
                if (!visited[i]) {
                    double minDistance = Double.MAX_VALUE;
                    for (int city : tour) {
                        minDistance = Math.min(minDistance, graph.getDistance(city, i));
                    }
                    nearestCities.add(new int[]{i, (int) minDistance});
                }
            }

            // Sort cities by minimum distance (ascending)
            nearestCities.sort(Comparator.comparingInt(o -> o[1]));

            // Select a random city from the top `semiGreedyDegree` nearest cities
            int candidateLimit = Math.min(semiGreedyDegree, nearestCities.size());
            // Pick a random city from the top available candidates
            int randomIndex = random.nextInt(candidateLimit);
            int chosenCity = nearestCities.get(randomIndex)[0];

            // Insert the chosen city into the best position
            int bestPosition = findBestInsertionPosition(tour, chosenCity);
            tour.add(bestPosition, chosenCity);
            visited[chosenCity] = true;
        }

        tour.add(tour.get(0)); // Close the tour
        return tour;
    }

    /**
     * Cheapest Insertion Heuristic
     * Workflow:
     * 1. Start with city 0 as the initial tour.
     * 2. For each unvisited city, calculate the smallest increase in tour length if it were inserted.
     * 3. Sort unvisited cities by the smallest increase (ascending).
     * 4. Select a random city from the top `semiGreedyDegree` candidates.
     * 5. Insert the chosen city into the best position.
     * 6. Repeat until all cities are visited, then close the tour.
     */
    public List<Integer> cheapestInsertionTour(int semiGreedyDegree) {
        List<Integer> tour = new ArrayList<>();
        tour.add(0); // Start with city 0
        boolean[] visited = new boolean[graph.getNumCities()];
        visited[0] = true;

        Random random = new Random();

        while (tour.size() < graph.getNumCities()) {
            List<int[]> cheapestCities = new ArrayList<>();

            // Calculate the smallest increase in tour length for each unvisited city
            for (int i = 0; i < graph.getNumCities(); i++) {
                if (!visited[i]) {
                    double minIncrease = Double.MAX_VALUE;

                    for (int j = 0; j < tour.size(); j++) {
                        int cityA = tour.get(j);
                        int cityB = tour.get((j + 1) % tour.size());
                        double increase = graph.getDistance(cityA, i) +
                                graph.getDistance(i, cityB) - graph.getDistance(cityA, cityB);

                        minIncrease = Math.min(minIncrease, increase);
                    }
                    cheapestCities.add(new int[]{i, (int) minIncrease});
                }
            }

            // Sort cities by minimum increase (ascending)
            cheapestCities.sort(Comparator.comparingInt(o -> o[1]));

            // Select a random city from the top `semiGreedyDegree` nearest cities
            int candidateLimit = Math.min(semiGreedyDegree, cheapestCities.size());
            // Pick a random city from the top available candidates
            int randomIndex = random.nextInt(candidateLimit);
            int chosenCity = cheapestCities.get(randomIndex)[0];

            // Insert the chosen city into the best position
            int bestPosition = findBestInsertionPosition(tour, chosenCity);
            tour.add(bestPosition, chosenCity);
            visited[chosenCity] = true;
        }

        tour.add(tour.get(0)); // Close the tour
        return tour;
    }

    /**
     * Farthest Insertion Heuristic
     * Workflow:
     * 1. Start with city 0 as the initial tour.
     * 2. For each iteration, find the unvisited city farthest from any city in the current tour.
     * 3. Sort unvisited cities by maximum distance (descending).
     * 4. Select a random city from the top `semiGreedyDegree` candidates.
     * 5. Insert the chosen city into the position that minimizes the increase in tour length.
     * 6. Repeat until all cities are visited, then close the tour.
     */
    public List<Integer> farthestInsertionTour(int semiGreedyDegree) {
        List<Integer> tour = new ArrayList<>();
        tour.add(0); // Start with city 0
        boolean[] visited = new boolean[graph.getNumCities()];
        visited[0] = true;

        Random random = new Random();

        while (tour.size() < graph.getNumCities()) {
            List<int[]> farthestCities = new ArrayList<>();

            // Find the farthest unvisited cities to the current tour
            for (int i = 0; i < graph.getNumCities(); i++) {
                if (!visited[i]) {
                    double maxDistance = -1;
                    for (int city : tour) {
                        maxDistance = Math.max(maxDistance, graph.getDistance(city, i));
                    }
                    farthestCities.add(new int[]{i, (int) maxDistance});
                }
            }

            // Sort cities by maximum distance (descending)
            farthestCities.sort((o1, o2) -> Integer.compare(o2[1], o1[1]));

            // Select a random city from the top `semiGreedyDegree` nearest cities
            int candidateLimit = Math.min(semiGreedyDegree, farthestCities.size());
            // Pick a random city from the top available candidates
            int randomIndex = random.nextInt(candidateLimit);
            int chosenCity = farthestCities.get(randomIndex)[0];

            // Insert the chosen city into the best position
            int bestPosition = findBestInsertionPosition(tour, chosenCity);
            tour.add(bestPosition, chosenCity);
            visited[chosenCity] = true;
        }

        tour.add(tour.get(0)); // Close the tour
        return tour;
    }

    //------------ Optimization Algorithms ------------//

    /**
     * 2-opt Optimization
     * Improves the tour by iteratively applying 2-opt swaps to reduce tour length.
     * @param tour Initial tour.
     * @return Optimized tour.
     */
    public List<Integer> optimizeTourWithTwoOpt(List<Integer> tour, double[][] graph) {
        List<Integer> best = new ArrayList<>(tour);
        boolean improved = true;

        while (improved) {
            improved = false;

            // Iterate over all pairs of indices to find the best 2-opt swap
            for (int i = 1; i < best.size() - 2; i++) {
                for (int j = i + 1; j < best.size() - 1; j++) {
                    // Generate a new tour with the 2-opt swap
                    List<Integer> newTour = twoOptSwap(best, i, j);

                    // Check if the new tour is better
                    if (calculateTourDistance(newTour) < calculateTourDistance(best)) {
                        best = newTour; // Update the best tour
                        improved = true; // Mark that an improvement was made
                    }
                }
            }
        }

        return best; // Return the optimized tour
    }


    /**
     * 2.5-opt Optimization
     * Combines a 2-opt move with a Node Shift move for additional improvement.
     * @param tour Initial tour to be improved.
     * @return Improved tour.
     */
    public List<Integer> optimizeTourWithTwoPointFiveOpt(List<Integer> tour,double[][] distanceMatrix) {
        boolean improvement = true;

        while (improvement) {
            improvement = false;

            // Apply 2-opt optimization
            tour = optimizeTourWithTwoOpt(tour,distanceMatrix);

            // Apply Node Shift for further improvement
            tour = optimizeTourWithNodeShift(tour);

            double currentDistance = calculateTourDistance(tour);
            if (calculateTourDistance(tour) < currentDistance) {
                improvement = true;
            }
        }

        return tour;
    }


    /**
     * Node Shift Optimization
     * Moves a city to a new position in the tour to reduce tour length.
     * @param tour Initial tour to be improved.
     * @return Improved tour.
     */
    public List<Integer> optimizeTourWithNodeShift(List<Integer> tour) {
        boolean improvement = true;

        while (improvement) {
            improvement = false;
            double currentDistance = calculateTourDistance(tour);

            for (int i = 1; i < tour.size() - 1; i++) {
                int city = tour.remove(i); // Temporarily remove the city

                int bestPosition = -1; // Track the best position for this city
                double bestDistance = currentDistance;

                for (int j = 1; j < tour.size(); j++) { // Try all other positions
                    tour.add(j, city); // Insert the city at a new position
                    double newDistance = calculateTourDistance(tour);

                    if (newDistance < bestDistance) {
                        bestDistance = newDistance; // Track the best distance
                        bestPosition = j; // Track the best position
                    }

                    tour.remove(j); // Undo the change to try the next position
                }

                // Place the city at the best position if an improvement is found
                if (bestPosition != -1) {
                    tour.add(bestPosition, city);
                    currentDistance = bestDistance; // Update the current distance
                    improvement = true;
                } else {
                    tour.add(i, city); // Restore the city to its original position
                }
            }
        }

        return tour;
    }

    /**
     * Node Swap Optimization
     * Swaps two cities in the tour to reduce tour length.
     * @param tour Initial tour to be improved.
     * @return Improved tour.
     */
    public List<Integer> optimizeTourWithNodeSwap(List<Integer> tour) {
        boolean improvement = true;

        while (improvement) {
            improvement = false;
            double currentDistance = calculateTourDistance(tour);

            for (int i = 1; i < tour.size() - 2; i++) {
                for (int j = i + 1; j < tour.size() - 1; j++) {
                    // Swap two cities
                    Collections.swap(tour, i, j);
                    double newDistance = calculateTourDistance(tour);

                    if (newDistance < currentDistance) {
                        currentDistance = newDistance; // Update the current distance
                        improvement = true;
                    } else {
                        // Undo the swap if no improvement
                        // Undo the swap if no improvement
                        Collections.swap(tour, i, j);
                    }
                }
            }
        }
        return tour;
    }
}