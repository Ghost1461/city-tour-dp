package HW2;

import java.util.*;


public class TourPlanner {
    // Map of landmark names to Landmark objects
    private final Map<String, Landmark> lmMap;
    // Adjacency list: from each Landmark to list of WayInfos (edges)
    private final Map<Landmark, List<WayInfos>> graph;
    // Starting and ending landmark (the Hotel)
    private final Landmark start;

    // Ordered list of all landmarks for indexing in DP
    private final List<Landmark> nodes;
    // Maps each Landmark to its index in 'nodes'
    private final Map<Landmark, Integer> idxMap;
    // Index of the start landmark in 'nodes'
    private final int startIdx;

    private final Map<String, Result> memo = new HashMap<>();


    public TourPlanner(Map<String, Landmark> lmMap,
                       Map<Landmark, List<WayInfos>> graph) {
        this.lmMap = lmMap;
        this.graph = graph;
        this.start = lmMap.get("Hotel");

        // Create sorted list of landmarks for consistent indexing
        this.nodes = new ArrayList<>(graph.keySet());
        Collections.sort(nodes, Comparator.comparing(Landmark::getName));
        this.idxMap = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) {
            idxMap.put(nodes.get(i), i);
        }

        if (start == null || !idxMap.containsKey(start)) {
            throw new IllegalArgumentException("Input must contain Hotel.");
        }
        if (nodes.size() > 30) {
            throw new IllegalArgumentException("This int-bitmask implementation supports at most 30 landmarks; use small graphs.");
        }
        // Find the index of the Hotel in the nodes list
        this.startIdx = idxMap.get(start);
    }


    public void solve() {
        // Run DP starting from 'startIdx' with only that bit set
        Result r = dp(startIdx, 1 << startIdx);
        if (!Double.isFinite(r.score)) {
            System.out.println("No feasible tour returning to Hotel.");
            return;
        }
        List<Landmark> bestTour = new ArrayList<>();
        bestTour.add(start);
        bestTour.addAll(r.path);

        // Print each visited landmark on its own line
        System.out.println("Visited landmarks:");
        for (Landmark lm : bestTour) {
            System.out.println(lm.getName());
        }
        System.out.println();

        // Print best score and total time
        System.out.printf("Best score: %.2f\n", r.score);
        System.out.printf("Total time: %.2f min%n", r.time);
    }


    private Result dp(int curIdx, int visitedMask) {
        String key = curIdx + "|" + visitedMask;
        // Return cached result if available
        if (memo.containsKey(key)) {
            return memo.get(key);
        }

        Landmark cur = nodes.get(curIdx);
        double bestScore = Double.NEGATIVE_INFINITY;
        double bestTime = 0;
        List<Landmark> bestSuffix = Collections.emptyList();

        // A tour may return to Hotel after visiting any non-empty subset.
        // The Hotel is already marked visited, so it cannot appear mid-tour.
        for (WayInfos wi : graph.get(cur)) {
            Landmark next = wi.getTo();
            if (next.equals(start)) {
                if (curIdx != startIdx && wi.computeAdjustedScore() > bestScore) {
                    bestScore = wi.computeAdjustedScore();
                    bestTime = wi.getTravelTime();
                    bestSuffix = Collections.singletonList(start);
                }
                continue;
            }
            int ni = idxMap.get(next);
            int bit = 1 << ni;
            if ((visitedMask & bit) != 0) continue;
            Result sub = dp(ni, visitedMask | bit);
            if (!Double.isFinite(sub.score)) continue;
            double sc = wi.computeAdjustedScore() + sub.score;
            if (sc > bestScore) {
                bestScore = sc;
                bestTime = wi.getTravelTime() + sub.time;
                List<Landmark> suffix = new ArrayList<>();
                suffix.add(next);
                suffix.addAll(sub.path);
                bestSuffix = suffix;
            }
        }

        // Cache and return the computed result
        Result res = new Result(bestScore, bestTime, bestSuffix);
        memo.put(key, res);
        return res;
    }


    private static class Result {
        final double score;       // Total adjusted score from this state
        final double time;        // Total travel time from this state
        final List<Landmark> path; // Landmarks to visit after current

        Result(double score, double time, List<Landmark> path) {
            this.score = score;
            this.time = time;
            this.path = new ArrayList<>(path);
        }
    }
}
