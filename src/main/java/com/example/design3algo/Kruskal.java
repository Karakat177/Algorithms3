package com.example.design3algo;

import java.util.*;

public class Kruskal {
    public static class Result {
        public List<Edge> mst = new ArrayList<>();
        public int totalCost = 0;
        public int operations = 0;
        public long timeMs = 0;
    }

    public static Result compute(Graph g) {
        long start = System.currentTimeMillis();
        Result res = new Result();

        UnionFind uf = new UnionFind();
        uf.makeSet(g.nodes);

        List<Edge> sorted = new ArrayList<>(g.edges);
        sorted.sort(Comparator.comparingInt(e -> e.weight));

        for (Edge e : sorted) {
            res.operations++;
            if (!uf.find(e.from).equals(uf.find(e.to))) {
                uf.union(e.from, e.to);
                res.mst.add(e);
                res.totalCost += e.weight;
            }
        }

        res.timeMs = System.currentTimeMillis() - start;
        return res;
    }
}
