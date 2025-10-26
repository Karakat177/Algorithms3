package com.example.design3algo;

import java.util.*;

public class UnionFind {
    private Map<String, String> parent = new HashMap<>();

    public void makeSet(Collection<String> nodes) {
        for (String n : nodes) parent.put(n, n);
    }

    public String find(String x) {
        if (!parent.get(x).equals(x)) {
            parent.put(x, find(parent.get(x)));
        }
        return parent.get(x);
    }

    public void union(String x, String y) {
        parent.put(find(x), find(y));
    }
}
