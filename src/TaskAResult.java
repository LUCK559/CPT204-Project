import java.util.List;

public class TaskAResult {
    private final String datasetName;
    private final long bubbleAvgNs;
    private final long quickAvgNs;
    private final long mergeAvgNs;
    private final List<Candidate> top10;

    public TaskAResult(String datasetName, long bubbleAvgNs, long quickAvgNs, long mergeAvgNs, List<Candidate> top10) {
        this.datasetName = datasetName;
        this.bubbleAvgNs = bubbleAvgNs;
        this.quickAvgNs = quickAvgNs;
        this.mergeAvgNs = mergeAvgNs;
        this.top10 = top10;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public long getBubbleAvgNs() {
        return bubbleAvgNs;
    }

    public long getQuickAvgNs() {
        return quickAvgNs;
    }

    public long getMergeAvgNs() {
        return mergeAvgNs;
    }

    public List<Candidate> getTop10() {
        return top10;
    }
}
