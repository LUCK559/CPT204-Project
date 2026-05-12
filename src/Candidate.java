public class Candidate {
    private final String locationId;
    private final int priorityScore;

    public Candidate(String locationId, int priorityScore) {
        this.locationId = locationId;
        this.priorityScore = priorityScore;
    }

    public String getLocationId() {
        return locationId;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    @Override
    public String toString() {
        return locationId + "(" + priorityScore + ")";
    }
}
