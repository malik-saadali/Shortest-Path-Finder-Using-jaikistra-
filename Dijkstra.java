import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.PriorityQueue;
import java.util.Comparator;

public class Dijkstra {
    public static List<City> computePath(List<City> cities, List<Edge> edges, City source, City dest) {
        Map<City, Integer> dist = new HashMap<>();
        Map<City, City> prev = new HashMap<>();
        PriorityQueue<City> pq = new PriorityQueue<>(Comparator.comparingInt(dist::get));

        for (City c : cities) dist.put(c, Integer.MAX_VALUE);
        dist.put(source, 0);
        pq.add(source);

        while (!pq.isEmpty()) {
            City curr = pq.poll();
            for (Edge e : edges) {
                if (e.from.equals(curr)) {
                    int newDist = dist.get(curr) + e.distance;
                    if (newDist < dist.get(e.to)) {
                        dist.put(e.to, newDist);
                        prev.put(e.to, curr);
                        pq.add(e.to);
                    }
                }
            }
        }

        if (dist.get(dest) == Integer.MAX_VALUE) return null;

        List<City> path = new ArrayList<>();
        for (City at = dest; at != null; at = prev.get(at)) path.add(at);
        Collections.reverse(path);
        return path;
    }
}
