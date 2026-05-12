import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Dijkstra's algorithm for non-negative edge weights (suitable for paths.csv).
 */
public final class Dijkstra {
    private Dijkstra() {
    }

    private static final class State implements Comparable<State> {
        final String node;
        final long dist;

        State(String node, long dist) {
            this.node = node;
            this.dist = dist;
        }

        @Override
        public int compareTo(State o) {
            return Long.compare(this.dist, o.dist);
        }
    }

    /**
     * @return empty if start or end missing, or unreachable
     */
    public static ShortestPathResult shortestPath(WeightedGraph graph, String start, String end) {
        if (!graph.hasNode(start) || !graph.hasNode(end)) {
            return new ShortestPathResult(Collections.emptyList(), -1);
        }
        if (start.equals(end)) {
            List<String> p = new ArrayList<>();
            p.add(start);
            return new ShortestPathResult(p, 0L);
        }

        Map<String, Long> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<State> pq = new PriorityQueue<>();

        dist.put(start, 0L);
        pq.add(new State(start, 0L));

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            String u = cur.node;
            long du = cur.dist;
            Long known = dist.get(u);
            if (known == null || du > known) {
                continue;
            }
            if (u.equals(end)) {
                break;
            }
            for (Edge e : graph.neighbors(u)) {
                String v = e.getTo();
                long nd = du + e.getWeight();
                Long dv = dist.get(v);
                if (dv == null || nd < dv) {
                    dist.put(v, nd);
                    prev.put(v, u);
                    pq.add(new State(v, nd));
                }
            }
        }

        Long dEnd = dist.get(end);
        if (dEnd == null) {
            return new ShortestPathResult(Collections.emptyList(), -1);
        }

        List<String> path = new ArrayList<>();
        String at = end;
        while (at != null) {
            path.add(at);
            if (at.equals(start)) {
                break;
            }
            at = prev.get(at);
        }
        if (path.isEmpty() || !path.get(path.size() - 1).equals(start)) {
            return new ShortestPathResult(Collections.emptyList(), -1);
        }
        Collections.reverse(path);
        return new ShortestPathResult(path, dEnd);
    }
}
