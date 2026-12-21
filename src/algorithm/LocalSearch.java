package algorithm;

import java.util.List;

import evaluation.GraphEvaluator;
import model.Edge;
import model.Graph;

public class LocalSearch {

    private final GraphEvaluator evaluator;

    public LocalSearch(GraphEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    public void improve(Graph graph, List<Edge> selectedConnections, List<Edge> remainingCandidates) {
        double currentCost = evaluator.calculateCost(graph);

        System.out.println("\nLOCAL SEARCH");
        System.out.println("Starting cost: " + currentCost);

        boolean improved = true;

        while (improved) {
            improved = false;

            double bestCost = currentCost;
            Edge bestOldEdge = null; //
            Edge bestNewEdge = null; //
            int bestIndex = -1;

            // replace selected connection
            for (int i = 0; i < selectedConnections.size(); i++) {
                Edge olEdge = selectedConnections.get(i);

                for (Edge candidate : remainingCandidates) {
                    Graph temporaryGraph = graph.copy();

                    temporaryGraph.removeConnection(olEdge.getFrom(), olEdge.getTo());

                    if (temporaryGraph.hasConnection(candidate.getFrom(), candidate.getTo())) {
                        continue;
                    }

                    // new connection
                    temporaryGraph.addConnection(candidate.getFrom(), candidate.getTo(), candidate.getWeight());

                    // new cost
                    double newCost = evaluator.calculateCost(temporaryGraph);

                    // System.out.println("Replace " + olEdge + " with " + candidate + " -> cost: "
                    // + (Math.round(newCost * 100.0) / 100.0));

                    // best connection
                    if (newCost < bestCost) {
                        bestCost = newCost;
                        bestOldEdge = olEdge;
                        bestNewEdge = candidate;
                        bestIndex = i;
                    }
                }
            }

            if (bestNewEdge != null) {
                graph.removeConnection(bestOldEdge.getFrom(), bestOldEdge.getTo());

                graph.addConnection(bestNewEdge.getFrom(), bestNewEdge.getTo(), bestNewEdge.getWeight());

                selectedConnections.set(bestIndex, bestNewEdge);

                remainingCandidates.remove(bestNewEdge);
                remainingCandidates.add(bestOldEdge);

                currentCost = bestCost;
                improved = true;

                System.out.println("\nReplacement accepted: ");
                System.out.println("Removed: " + bestOldEdge);
                System.out.println("Added: " + bestNewEdge);
                System.out.println("New cost: " + currentCost);
            }
        }

        System.out.println("\nNo further improvement found.");
        System.out.println("\nFinal local cost: " + currentCost);
    }
}
