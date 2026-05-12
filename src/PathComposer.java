import java.util.ArrayList;
import java.util.List;

/** Concatenate shortest-path segments at shared endpoints (waypoints). */
public final class PathComposer {
    private PathComposer() {
    }

    /**
     * Appends {@code second} after {@code first}; if {@code second} starts with the same node as
     * {@code first} ends, the duplicate start node of {@code second} is skipped once.
     */
    public static List<String> join(List<String> first, List<String> second) {
        if (first.isEmpty()) {
            return new ArrayList<>(second);
        }
        if (second.isEmpty()) {
            return new ArrayList<>(first);
        }
        List<String> out = new ArrayList<>(first);
        String joinNode = first.get(first.size() - 1);
        if (second.get(0).equals(joinNode)) {
            for (int i = 1; i < second.size(); i++) {
                out.add(second.get(i));
            }
        } else {
            out.addAll(second);
        }
        return out;
    }

    public static String formatPathArrow(List<String> nodes) {
        if (nodes.isEmpty()) {
            return "(no path)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nodes.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(nodes.get(i));
        }
        return sb.toString();
    }
}
