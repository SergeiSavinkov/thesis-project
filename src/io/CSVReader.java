package io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import model.Graph;
import model.Station;

public class CSVReader {

    public Graph loadGraph(String nodesFile, String linksFile) throws IOException {
        Graph graph = new Graph();

        loadNodes(graph, nodesFile);

        loadLinks(graph, linksFile);

        return graph;

    }

    private void loadNodes(Graph graph, String filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (lineNumber == 1 || line.isBlank()) {
                    continue;
                }

                String[] values = line.split(",");

                if (values.length != 4) {
                    throw new IOException(" " + lineNumber);
                }

                String id = values[0].trim();

                double x;
                double y;

                try {
                    x = Double.parseDouble(values[1].trim());
                    y = Double.parseDouble(values[2].trim());
                } catch (NumberFormatException e) {
                    throw new IOException(" " + lineNumber, e);
                }

                Station station = new Station(id, x, y);
                graph.addStation(station);
            }
        }
    }

    private void loadLinks(Graph graph, String filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (lineNumber == 1 || line.isBlank()) {
                    continue;
                }

                String[] values = line.split(",");

                if (values.length != 3) {
                    throw new IOException(" " + lineNumber);
                }

                String from = values[0].trim();
                String to = values[1].trim();

                double weight;

                try {
                    weight = Double.parseDouble(values[2].trim());
                } catch (NumberFormatException e) {
                    throw new IOException(" " + lineNumber, e);
                }

                if (!graph.getStations().contains(from) || !graph.getStations().contains(to)) {
                    throw new IOException(" " + lineNumber);
                }

                if (!graph.hasConnection(from, to)) {
                    graph.addConnection(from, to, weight);
                }
            }
        }
    }
}
