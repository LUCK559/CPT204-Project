import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Task B: build full graph from paths.csv; use Task A ranking to obtain Top-10 per dataset;
 * run four shortest-path cases using Dijkstra (non-negative weights).
 */
public class TaskBApp {

    public static void main(String[] args) throws IOException {
        Path datasetDir = Paths.get("Group Project Datasets");
        if (args.length >= 1) {
            datasetDir = Paths.get(args[0]);
        }

        List<Candidate> rawA = loadCandidates(datasetDir.resolve("candidates_A.csv"));
        List<Candidate> rawB = loadCandidates(datasetDir.resolve("candidates_B.csv"));
        List<Candidate> rawC = loadCandidates(datasetDir.resolve("candidates_C.csv"));

        List<String> topA = top10LocationIds(rawA);
        List<String> topB = top10LocationIds(rawB);
        List<String> topC = top10LocationIds(rawC);

        WeightedGraph graph = WeightedGraph.loadFromCsv(datasetDir.resolve("paths.csv"));

        String a1 = topA.get(0);
        String a10 = topA.get(9);
        String b1 = topB.get(0);
        String b5 = topB.get(4);
        String c1 = topC.get(0);
        String c5 = topC.get(4);

        System.out.println("=== Task B: Shortest paths on weighted graph ===");
        System.out.println("Graph nodes: " + graph.nodeCount());
        System.out.println("Top-10 (1-based index used in case descriptions):");
        printTop("Dataset A", topA);
        printTop("Dataset B", topB);
        printTop("Dataset C", topC);
        System.out.println();

        runCase(graph, "Case 1",
                "From 1st selected in Dataset A to itself",
                a1, a1);

        runCase(graph, "Case 2",
                "From 1st selected in A to 10th selected in A",
                a1, a10);

        runCaseVia(graph, "Case 3",
                "From 1st selected in A to 1st selected in B, via 5th selected in B",
                a1, b1, List.of(b5));

        runCaseVia(graph, "Case 4",
                "From 1st selected in A to 1st selected in C, via B5 then C5 (in order)",
                a1, c1, List.of(b5, c5));
    }

    private static void printTop(String label, List<String> ids) {
        System.out.println(label + ": " + String.join(", ", ids));
    }

    private static List<String> top10LocationIds(List<Candidate> raw) {
        List<Candidate> sorted = new ArrayList<>(raw);
        SortAlgorithms.mergeSort(sorted);
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            ids.add(sorted.get(i).getLocationId());
        }
        return ids;
    }

    private static List<Candidate> loadCandidates(Path csvPath) throws IOException {
        List<Candidate> data = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line = br.readLine();
            if (line == null) {
                return data;
            }
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 2) {
                    continue;
                }
                String locationId = parts[0].trim();
                int score = Integer.parseInt(parts[1].trim());
                data.add(new Candidate(locationId, score));
            }
        }
        return data;
    }

    private static void runCase(WeightedGraph graph, String title, String description,
                                String start, String end) {
        ShortestPathResult r = Dijkstra.shortestPath(graph, start, end);
        printCase(title, description, start, end, null, r);
    }

    private static void runCaseVia(WeightedGraph graph, String title, String description,
                                   String start, String end, List<String> waypointsInOrder) {
        if (waypointsInOrder.size() == 1) {
            String w = waypointsInOrder.get(0);
            ShortestPathResult s1 = Dijkstra.shortestPath(graph, start, w);
            ShortestPathResult s2 = Dijkstra.shortestPath(graph, w, end);
            if (s1.getTotalWeight() < 0 || s2.getTotalWeight() < 0) {
                printCase(title, description, start, end, waypointsInOrder,
                        new ShortestPathResult(List.of(), -1));
                return;
            }
            List<String> full = PathComposer.join(s1.getPath(), s2.getPath());
            long cost = s1.getTotalWeight() + s2.getTotalWeight();
            printCase(title, description, start, end, waypointsInOrder,
                    new ShortestPathResult(full, cost));
            return;
        }
        if (waypointsInOrder.size() == 2) {
            String w1 = waypointsInOrder.get(0);
            String w2 = waypointsInOrder.get(1);
            ShortestPathResult s1 = Dijkstra.shortestPath(graph, start, w1);
            ShortestPathResult s2 = Dijkstra.shortestPath(graph, w1, w2);
            ShortestPathResult s3 = Dijkstra.shortestPath(graph, w2, end);
            if (s1.getTotalWeight() < 0 || s2.getTotalWeight() < 0 || s3.getTotalWeight() < 0) {
                printCase(title, description, start, end, waypointsInOrder,
                        new ShortestPathResult(List.of(), -1));
                return;
            }
            List<String> full = PathComposer.join(PathComposer.join(s1.getPath(), s2.getPath()), s3.getPath());
            long cost = s1.getTotalWeight() + s2.getTotalWeight() + s3.getTotalWeight();
            printCase(title, description, start, end, waypointsInOrder,
                    new ShortestPathResult(full, cost));
            return;
        }
        throw new IllegalArgumentException("Unsupported waypoint count");
    }

    private static void printCase(String title, String description,
                                  String start, String end, List<String> waypoints,
                                  ShortestPathResult r) {
        System.out.println("--- " + title + " ---");
        System.out.println(description);
        System.out.println("Start: " + start);
        System.out.println("Destination: " + end);
        if (waypoints != null && !waypoints.isEmpty()) {
            System.out.println("Waypoints (in order): " + String.join(" -> ", waypoints));
        }
        if (r.getTotalWeight() < 0) {
            System.out.println("Shortest path: (unreachable or missing node in graph)");
            System.out.println("Total path cost: N/A");
        } else {
            System.out.println("Shortest path: " + PathComposer.formatPathArrow(r.getPath()));
            System.out.println("Total path cost (distance): " + r.getTotalWeight());
        }
        System.out.println();
    }
}
