package algorithm;

import java.util.ArrayList;
import java.util.List;

import evaluation.GraphEvaluator;
import model.Edge;
import model.Graph;

public class GreedyAlgorithm {
    private final GraphEvaluator evaluator;

    public GreedyAlgorithm(GraphEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    public List<Edge> run(Graph graph, List<Edge> potentialConnections, int maxConnections) {
        List<Edge> selectedConnections = new ArrayList<>();

        double currentCost = evaluator.calculateCost(graph);

        System.out.println("\nGREEDY ALGORITHM");
        System.out.println("Initial cost: " + currentCost);

        for (int iteration = 0; iteration < maxConnections; iteration++) {

            Edge bestEdge = null;
            double bestCost = currentCost;

            // check every potential connection
            for (Edge candidate : potentialConnections) {

                if (graph.hasConnection(candidate.getFrom(), candidate.getTo())) {
                    continue;
                }

                // temporary graph
                Graph temporaryGraph = graph.copy();

                // candidate connection
                temporaryGraph.addConnection(candidate.getFrom(), candidate.getTo(), candidate.getWeight());

                double newCost = evaluator.calculateCost(temporaryGraph);
                // System.out.println("Testing " + candidate + " -> Cost: " + newCost);

                if (newCost < bestCost) {
                    bestCost = newCost;
                    bestEdge = candidate;
                }
            }

            if (bestEdge == null) {
                System.out.println("No further improvement found.");
                break;
            }

            // adding permanent connection to the graph copy
            graph.addConnection(bestEdge.getFrom(), bestEdge.getTo(), bestEdge.getWeight());

            selectedConnections.add(bestEdge);

            // remove selected candidate
            potentialConnections.remove(bestEdge);
            currentCost = bestCost;

            System.out.println("\nIteration " + (iteration + 1));
            System.out.println("Selected: " + bestEdge);
            System.out.println("New cost " + currentCost);

        }

        return selectedConnections;
    }
}
