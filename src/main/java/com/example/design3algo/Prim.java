package com.example.design3algo;

import java.util.*;

public class Prim {
    public static class Result {
        public List<Edge> mst = new ArrayList<>();
        public int totalCost = 0;
        public int operations = 0;
        public long timeMs = 0;
    }

    public static Result compute(Graph g) {
        long start = System.currentTimeMillis();
        Result res = new Result();

        if (g.nodes.isEmpty()) return res;

        Set<String> visited = new HashSet<>();
        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.weight));

        String startNode = g.nodes.iterator().next();
        visited.add(startNode);

        for (Edge e : g.edges) if (e.from.equals(startNode) || e.to.equals(startNode)) pq.add(e);

        while (visited.size() < g.nodes.size() && !pq.isEmpty()) {
            Edge e = pq.poll();
            res.operations++;
            String next = null;
            if (visited.contains(e.from) && !visited.contains(e.to)) next = e.to;
            else if (visited.contains(e.to) && !visited.contains(e.from)) next = e.from;
            else continue;

            visited.add(next);
            res.mst.add(e);
            res.totalCost += e.weight;

            for (Edge edge : g.edges) {
                if ((visited.contains(edge.from) && !visited.contains(edge.to)) ||
                        (visited.contains(edge.to) && !visited.contains(edge.from))) {
                    pq.add(edge);
                }
            }
        }

        res.timeMs = System.currentTimeMillis() - start;
        return res;
    }
}
