import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Graph graph = new Graph();

        graph.addConnection("A", "B", 5);
        graph.addConnection("A", "C", 8);
        graph.addConnection("B", "D", 4);
        graph.addConnection("C", "D", 3);
        graph.addConnection("D", "E", 6);
        graph.addConnection("B", "E", 10);

        List<Edge> potentialConnections = new ArrayList<>();

        potentialConnections.add(new Edge("A", "D", 6));
        potentialConnections.add(new Edge("A", "E", 9));
        potentialConnections.add(new Edge("B", "C", 4));
        potentialConnections.add(new Edge("C", "E", 5));

        GraphEvaluator evaluator = new GraphEvaluator();
        long initialCost = evaluator.calculateCost(graph);

        GreedyAlgorithm greedy = new GreedyAlgorithm(evaluator);

        List<Edge> selected = greedy.run(graph, potentialConnections, 2);

        LocalSearch localSearch = new LocalSearch(evaluator);

        localSearch.improve(graph, selected, potentialConnections);

        long finalCost = evaluator.calculateCost(graph);

        System.out.println("FINAL RESULT");
        System.out.println("Inital cost: " + initialCost);
        System.out.println("Final cost: "  + finalCost);
        System.out.println("Selected connections: ");

        for (Edge edge : selected) {
            System.out.println(edge);
        }
    }
}