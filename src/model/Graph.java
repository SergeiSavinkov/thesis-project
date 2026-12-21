package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Graph {
    private final Map<String, List<Edge>> adjacencyList = new HashMap<>();
    private final Map<String, Station> stations = new HashMap<>(); // stations information and coordinates

    public void addStation(String station) {
        if (!adjacencyList.containsKey(station)) {
            adjacencyList.put(station, new ArrayList<>());
        }
    }

    public void addStation(Station station) {
        stations.put(station.getId(), station);

        adjacencyList.putIfAbsent(station.getId(), new ArrayList<>());
    }

    public void addConnection(String from, String to, double weight) {
        addStation(from);
        addStation(to);

        Edge edge1 = new Edge(from, to, weight);
        Edge edge2 = new Edge(to, from, weight);

        adjacencyList.get(from).add(edge1);
        adjacencyList.get(to).add(edge2);
    }

    // delete connection for local search
    public void removeConnection(String from, String to) {
        adjacencyList.get(from).removeIf(
                edge -> edge.getTo().equals(to));

        adjacencyList.get(to).removeIf(
                edge -> edge.getTo().equals(from));
    }

    // check connection
    public boolean hasConnection(String from, String to) {
        return adjacencyList.getOrDefault(from, Collections.emptyList())
                .stream()
                .anyMatch(edge -> edge.getTo().equals(to));
    }

    // return all stations
    public Set<String> getStations() {
        return adjacencyList.keySet();
    }

    // list of connctions from all stations
    public List<Edge> getConnectionsFrom(String station) {
        return adjacencyList.getOrDefault(station, Collections.emptyList());
    }

    // creating graph copy for changing something
    public Graph copy() {
        Graph newGraph = new Graph();

        for (String station : adjacencyList.keySet()) {
            newGraph.addStation(station);
        }

        for (String station : adjacencyList.keySet()) {
            for (Edge edge : adjacencyList.get(station)) {
                if (station.compareTo(edge.getTo()) < 0) {
                    newGraph.addConnection(edge.getFrom(), edge.getTo(), edge.getWeight());
                }
            }
        }
        return newGraph;
    }

    public void printGraph() {
        for (String station : adjacencyList.keySet()) {
            System.out.println(station + " -> " + adjacencyList.get(station));
        }
    }

    public Station getStation(String id) {
        return stations.get(id);
    }

    public Map<String, Station> getStationData() {
        return Collections.unmodifiableMap(stations);
    }
}
