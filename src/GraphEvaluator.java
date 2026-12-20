import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class GraphEvaluator {
    public long dijkstra(Graph graph, String start, String end) {
        
        // save shortest path to all stations
        Map<String, Long> dist = new HashMap<>();
        
        for (String station : graph.getStations()) {
            dist.put(station, Long.MAX_VALUE);
        }

        dist.put(start, 0L);

        PriorityQueue<StationDistance> pq = new PriorityQueue<>(Comparator.comparingLong(a -> a.distance));

        pq.offer(new StationDistance(0, start));

        while (!pq.isEmpty()) {
            StationDistance current = pq.poll();

            long currentDist = current.distance;
            String station = current.station; 

            if (currentDist > dist.get(station)) {
                continue;
            }

            if (station.equals(end)) {
                return currentDist;
            }

            for (Edge edge : graph.getConnectionsFrom(station)) {
                String neighbor = edge.getTo();
                int weight = edge.getTravelTime();

                long newDist = currentDist + weight;

                if (newDist < dist.get(neighbor)) {
                    dist.put((neighbor), newDist);

                    pq.offer(new StationDistance(newDist, neighbor));
                }
            }
        }
        return dist.getOrDefault(end, Long.MAX_VALUE);
    }


    private static class StationDistance {
        String station;
        long distance;

        StationDistance(long distance, String station) {
            this.station = station;
            this.distance = distance;
        }
    }

    public long calculateCost(Graph graph) {
        List<String> stations = new ArrayList<>(graph.getStations());

        long totalCost = 0;

        // check unique for each pair 
        for (int i = 0; i < stations.size(); i++) {
            for (int j = i + 1; j < stations.size(); j++) {

                String from = stations.get(i);
                String to = stations.get(j);

                // Shortest path between stations
                long distance = dijkstra(graph, from, to);

                if (distance == Long.MAX_VALUE) {
                    throw new IllegalStateException("No path between " + from + " and " + to);
                }

                totalCost += distance;
            }
        }

        return totalCost;
    }
}
