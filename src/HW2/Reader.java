package HW2;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Reader {
    private final Path inputDir;
    private HashMap<String, Landmark> temp_landmarks;

    public Reader() {
        this(Path.of("data"));
    }

    public Reader(Path inputDir) {
        this.inputDir = inputDir;
    }

    private Map<String, Double> readScores(String filename) throws IOException {
        Map<String, Double> scores = new LinkedHashMap<>();
        try (BufferedReader br = Files.newBufferedReader(inputDir.resolve(filename))) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] fields = line.trim().split("\\s+");
                if (fields.length != 2) throw new IOException("Invalid row in " + filename + ": " + line);
                double score = Double.parseDouble(fields[1]);
                if (!Double.isFinite(score) || score < 0 || scores.putIfAbsent(fields[0], score) != null) {
                    throw new IOException("Invalid or duplicate landmark in " + filename + ": " + line);
                }
            }
        }
        return scores;
    }

    public HashMap<String, Landmark> Landmark_Reader() throws IOException {
        Map<String, Double> visitor = readScores("visitor_load.txt");
        Map<String, Double> interest = readScores("personal_interest.txt");
        if (!visitor.keySet().equals(interest.keySet())) {
            throw new IOException("Visitor load and interest files must contain the same landmarks.");
        }
        temp_landmarks = new HashMap<>();
        for (String name : visitor.keySet()) {
            if (interest.get(name) > 1) throw new IOException("Personal interest must be in [0, 1].");
            Landmark lm = new Landmark(name);
            lm.setPersonalInterest(interest.get(name));
            lm.setVisitorLoad(visitor.get(name));
            temp_landmarks.put(name, lm);
        }
        return temp_landmarks;
    }

    public Map<Landmark, List<WayInfos>> MapData_Reader() throws IOException {
        Map<Landmark, List<WayInfos>> graph = new HashMap<>();
        for (Landmark lm : temp_landmarks.values()) graph.put(lm, new ArrayList<>());
        try (BufferedReader br = Files.newBufferedReader(inputDir.resolve("landmark_map_data.txt"))) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 4) throw new IOException("Invalid map row: " + line);
                Landmark from = temp_landmarks.get(parts[0]);
                Landmark to = temp_landmarks.get(parts[1]);
                double base = Double.parseDouble(parts[2]);
                double time = Double.parseDouble(parts[3]);
                if (from == null || to == null || !Double.isFinite(base) || !Double.isFinite(time)
                        || base < 0 || time < 0) throw new IOException("Invalid map row: " + line);
                graph.get(from).add(new WayInfos(to, base, time));
            }
        }
        return graph;
    }
}
