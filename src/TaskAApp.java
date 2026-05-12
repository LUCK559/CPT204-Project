import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TaskAApp {
    private static final int TOP_K = 10;
    private static final int DEFAULT_RUNS = 3;

    public static void main(String[] args) {
        Path datasetDir = Paths.get("Group Project Datasets");
        int runs = DEFAULT_RUNS;
        if (args.length >= 1) {
            datasetDir = Paths.get(args[0]);
        }
        if (args.length >= 2) {
            runs = Integer.parseInt(args[1]);
        }

        String[] fileNames = {"candidates_A.csv", "candidates_B.csv", "candidates_C.csv"};
        List<TaskAResult> allResults = new ArrayList<>();

        for (String fileName : fileNames) {
            Path filePath = datasetDir.resolve(fileName);
            try {
                List<Candidate> raw = loadCandidates(filePath);
                TaskAResult result = evaluateOneDataset(fileName, raw, runs);
                allResults.add(result);
            } catch (IOException e) {
                System.err.println("Failed to process file: " + filePath);
                e.printStackTrace();
                return;
            }
        }

        printSummary(allResults, runs);
    }

    private static List<Candidate> loadCandidates(Path csvPath) throws IOException {
        List<Candidate> data = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line = br.readLine(); // skip header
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

    private static TaskAResult evaluateOneDataset(String datasetName, List<Candidate> original, int runs) {
        long bubbleAvg = averageRuntimeNanos(original, runs, SortAlgorithms::bubbleSort);
        long quickAvg = averageRuntimeNanos(original, runs, SortAlgorithms::quickSort);
        long mergeAvg = averageRuntimeNanos(original, runs, SortAlgorithms::mergeSort);

        // Use a deterministic sorted list for top-10 output
        List<Candidate> sorted = copyOf(original);
        SortAlgorithms.mergeSort(sorted);
        List<Candidate> top10 = sorted.subList(0, Math.min(TOP_K, sorted.size()));

        return new TaskAResult(datasetName, bubbleAvg, quickAvg, mergeAvg, new ArrayList<>(top10));
    }

    private static long averageRuntimeNanos(List<Candidate> input, int runs, Consumer<List<Candidate>> sorter) {
        long total = 0L;
        for (int i = 0; i < runs; i++) {
            List<Candidate> copy = copyOf(input);
            long start = System.nanoTime();
            sorter.accept(copy);
            long end = System.nanoTime();
            total += (end - start);
        }
        return total / runs;
    }

    private static List<Candidate> copyOf(List<Candidate> data) {
        return new ArrayList<>(data);
    }

    private static void printSummary(List<TaskAResult> results, int runs) {
        System.out.println("=== Task A Sorting Evaluation Summary ===");
        System.out.println("Ranking rule: priority_score DESC, location_id ASC");
        System.out.println("Average over runs: " + runs);
        System.out.println();

        System.out.printf("%-20s %-15s %-15s %-15s%n", "Dataset", "Bubble(ns)", "Quick(ns)", "Merge(ns)");
        for (TaskAResult r : results) {
            System.out.printf(
                    "%-20s %-15d %-15d %-15d%n",
                    r.getDatasetName(),
                    r.getBubbleAvgNs(),
                    r.getQuickAvgNs(),
                    r.getMergeAvgNs()
            );
        }

        System.out.println();
        System.out.println("=== Top 10 Selected Locations (per dataset) ===");
        for (TaskAResult r : results) {
            System.out.println("[" + r.getDatasetName() + "]");
            for (int i = 0; i < r.getTop10().size(); i++) {
                Candidate c = r.getTop10().get(i);
                System.out.printf("%2d. %s, %d%n", i + 1, c.getLocationId(), c.getPriorityScore());
            }
            System.out.println();
        }
    }
}
