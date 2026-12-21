package algorithm;

import java.util.ArrayList;
import java.util.List;

import model.Edge;
import model.Graph;
import model.Station;

public class CandidateGenerator {
    public List<Edge> generate(Graph graph) {
        List<Edge> candidates = new ArrayList<>();

        List<String> stations = new ArrayList<>(graph.getStations());

        for (int i = 0; i < stations.size(); i++) {
            for (int j = i + 1; j < stations.size(); j++) {
                String from = stations.get(i);
                String to = stations.get(j);

                if (graph.hasConnection(from, to)) {
                    continue;
                }

                Station station1 = graph.getStation(from);
                Station station2 = graph.getStation(to);

                double distance = calculateDistance(station1, station2);

                candidates.add(new Edge(from, to, distance));
            }
        }

        return candidates;
    }

    public double calculateDistance(Station a, Station b) {
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();

        return Math.round(Math.sqrt(dx * dx + dy * dy) * 100.0) / 100.0;
    }
}
