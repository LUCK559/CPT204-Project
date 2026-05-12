import java.util.List;

/** Result of a single-source shortest path query to one destination. */
public final class ShortestPathResult {
    private final List<String> path;
    private final long totalWeight;

    public ShortestPathResult(List<String> path, long totalWeight) {
        this.path = path;
        this.totalWeight = totalWeight;
    }

    public List<String> getPath() {
        return path;
    }

    public long getTotalWeight() {
        return totalWeight;
    }
}
