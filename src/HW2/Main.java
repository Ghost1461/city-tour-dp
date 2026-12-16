package HW2;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.ROOT);
        Path inputDir = Path.of(args.length > 0 ? args[0] : "data");
        Reader rd = new Reader(inputDir);
        Map<String, Landmark> lmMap = rd.Landmark_Reader();
        Map<Landmark, List<WayInfos>> graph = rd.MapData_Reader();
        System.out.println("Three input files are read.");
        System.out.println("The tour planning is now processing...");
        long start = System.nanoTime();
        TourPlanner tp = new TourPlanner(lmMap, graph);
        tp.solve();
        long elapsed = System.nanoTime() - start;
        System.out.printf("Program took %.3f ms to solve and print the tour.%n", elapsed / 1_000_000.0);
    }
}
