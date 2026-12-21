package evaluation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import model.Edge;
import model.Graph;

public class GraphEvaluator {
    public double dijkstra(Graph graph, String start, String end) {

        // save shortest path to all stations
        Map<String, Double> dist = new HashMap<>();

        for (String station : graph.getStations()) {
            dist.put(station, Double.POSITIVE_INFINITY);
        }

        dist.put(start, 0.0);

        PriorityQueue<StationDistance> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a.distance));

        pq.offer(new StationDistance(0, start));

        while (!pq.isEmpty()) {
            StationDistance current = pq.poll();

            double currentDist = current.distance;
            String station = current.station;

            if (currentDist > dist.get(station)) {
                continue;
            }

            if (station.equals(end)) {
                return currentDist;
            }

            for (Edge edge : graph.getConnectionsFrom(station)) {
                String neighbor = edge.getTo();
                double weight = edge.getWeight();

                double newDist = currentDist + weight;

                if (newDist < dist.get(neighbor)) {
                    dist.put((neighbor), newDist);

                    pq.offer(new StationDistance(newDist, neighbor));
                }
            }
        }
        return dist.getOrDefault(end, Double.POSITIVE_INFINITY);
    }

    private static class StationDistance {
        String station;
        double distance;

        StationDistance(double distance, String station) {
            this.station = station;
            this.distance = distance;
        }
    }

    public double calculateCost(Graph graph) {
        List<String> stations = new ArrayList<>(graph.getStations());

        double totalCost = 0;

        // check unique for each pair
        for (int i = 0; i < stations.size(); i++) {
            for (int j = i + 1; j < stations.size(); j++) {

                String from = stations.get(i);
                String to = stations.get(j);

                // Shortest path between stations
                double distance = dijkstra(graph, from, to);

                if (Double.isInfinite(distance)) {
                    throw new IllegalStateException("No path between " + from + " and " + to);
                }

                totalCost += distance;
            }
        }

        return Math.round(totalCost * 100.0) / 100.0;
    }
}
