package io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import model.Edge;

public class GraphExporter {
    public void exportChanges(List<Edge> greedyConnections, List<Edge> finalConnections, String outputFile)
            throws IOException {
        Path path = Path.of(outputFile);

        Files.createDirectories(path.getParent());

        Set<String> finalPairs = new HashSet<>();

        for (Edge edge : finalConnections) {
            finalPairs.add(getConnectionKey(edge));
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("from,to,action,weight");
            writer.newLine();

            for (Edge edge : finalConnections) {
                writer.write(edge.getFrom() + "," + edge.getTo() + "," + "ADDED," + edge.getWeight());
                writer.newLine();
            }

            for (Edge edge : greedyConnections) {
                if (!finalPairs.contains(getConnectionKey(edge))) {
                    writer.write(edge.getFrom() + "," + edge.getTo() + "," + "REMOVED," + edge.getWeight());
                    writer.newLine();
                }
            }
        }
    }

    private String getConnectionKey(Edge edge) {
        String from = edge.getFrom();
        String to = edge.getTo();

        return from.compareTo(to) < 0 ? from + "-" + to : to + "-" + from;
    }
}
