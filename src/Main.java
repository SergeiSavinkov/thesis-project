import java.util.ArrayList;
import java.util.List;

import algorithm.CandidateGenerator;
import algorithm.GreedyAlgorithm;
import algorithm.LocalSearch;
import evaluation.GraphEvaluator;
import io.CSVReader;
import io.GraphExporter;
import model.Edge;
import model.Graph;

public class Main {
    public static void main(String[] args) {
        try {
            CSVReader reader = new CSVReader();

            Graph graph = reader.loadGraph("data/mumford_0/nodes.csv", "data/mumford_0/links.csv");

            System.out.println("mumford_0");
            System.out.println("Number of stations: " + graph.getStations().size());
            int connectionCount = 0;

            for (String station : graph.getStations()) {
                connectionCount += graph.getConnectionsFrom(station).size();
            }

            connectionCount /= 2;

            System.out.println("Number of connections " + connectionCount);

            System.out.println("\nGraph structure:");
            graph.printGraph();

            GraphEvaluator evaluator = new GraphEvaluator();
            double initialCost = evaluator.calculateCost(graph);

            System.out.println("\nInitial cost: " + initialCost);

            CandidateGenerator generator = new CandidateGenerator();
            List<Edge> candidates = generator.generate(graph);

            System.out.println("Potential connections: " + candidates.size());

            for (Edge edge : candidates) {
                System.out.println(edge);
            }

            GreedyAlgorithm greedy = new GreedyAlgorithm(evaluator);
            int maxConnections = 5;

            List<Edge> selected = greedy.run(graph, candidates, maxConnections);
            List<Edge> greedySelected = new ArrayList<>(selected);

            System.out.println("\nGreedy results");
            System.out.println("Selected connections: " + selected.size());
            System.out.println("Final cost: " + evaluator.calculateCost(graph));

            LocalSearch localSearch = new LocalSearch(evaluator);
            localSearch.improve(graph, selected, candidates);

            GraphExporter exporter = new GraphExporter();

            exporter.exportChanges(greedySelected, selected, "results/graph_changes.csv");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
