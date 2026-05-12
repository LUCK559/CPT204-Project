import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Undirected weighted graph built from paths.csv (from_location, to_location, weight).
 */
public final class WeightedGraph {
    private final Map<String, List<Edge>> adj = new HashMap<>();

    public void addUndirectedEdge(String from, String to, int weight) {
        adj.computeIfAbsent(from, k -> new ArrayList<>()).add(new Edge(to, weight));
        adj.computeIfAbsent(to, k -> new ArrayList<>()).add(new Edge(from, weight));
    }

    public static WeightedGraph loadFromCsv(Path csvPath) throws IOException {
        WeightedGraph g = new WeightedGraph();
        try (BufferedReader br = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line = br.readLine();
            if (line == null) {
                return g;
            }
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    continue;
                }
                String u = parts[0].trim();
                String v = parts[1].trim();
                int w = Integer.parseInt(parts[2].trim());
                g.addUndirectedEdge(u, v, w);
            }
        }
        return g;
    }

    public Set<String> nodes() {
        return Collections.unmodifiableSet(new HashSet<>(adj.keySet()));
    }

    public boolean hasNode(String id) {
        return adj.containsKey(id);
    }

    public List<Edge> neighbors(String u) {
        List<Edge> list = adj.get(u);
        return list == null ? Collections.emptyList() : list;
    }

    public int nodeCount() {
        return adj.size();
    }
}
