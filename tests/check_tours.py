"""Check the Java solver against exhaustive simple tours on small graphs."""
from pathlib import Path
import re
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]


def run_case(loads, interests, edges):
    def search(cur, visited, score, time):
        for source, dest, base, minutes in edges:
            if source != cur:
                continue
            gain = base * interests[dest] * max(1 - loads[dest] * .03 * minutes, .1)
            if dest == "Hotel" and cur != "Hotel":
                yield score + gain, time + minutes, visited + [dest]
            elif dest not in visited:
                yield from search(dest, visited + [dest], score + gain, time + minutes)

    candidates = list(search("Hotel", ["Hotel"], 0, 0))
    with tempfile.TemporaryDirectory() as d:
        p = Path(d)
        (p / "visitor_load.txt").write_text("Landmark VisitorLoad\n" + "".join(f"{k} {v}\n" for k, v in loads.items()))
        (p / "personal_interest.txt").write_text("Landmark PersonalInterest\n" + "".join(f"{k} {v}\n" for k, v in reversed(list(interests.items()))))
        (p / "landmark_map_data.txt").write_text("From To BaseScore TravelTime\n" + "".join(" ".join(map(str, e)) + "\n" for e in edges))
        output = subprocess.check_output(["java", "-cp", str(ROOT / "out"), "HW2.Main", d], text=True)
    if not candidates:
        assert "No feasible tour" in output, output
        return
    optimum = max(s for s, _, _ in candidates)
    score = float(re.search(r"Best score: ([\d.]+)", output)[1])
    time = float(re.search(r"Total time: ([\d.]+)", output)[1])
    route = output.split("Visited landmarks:\n")[1].split("\n\n")[0].splitlines()
    assert abs(score - optimum) <= .0051, output
    assert any(route == path and abs(minutes - time) <= .0051 and abs(s - optimum) < 1e-9
               for s, minutes, path in candidates), output


loads = {"Hotel": 0, "Park": 1, "Museum": .5, "Tower": 2}
interests = {"Hotel": 0, "Park": .8, "Museum": 1, "Tower": .7}
run_case(loads, interests, [
    ("Hotel", "Park", 10, 5), ("Hotel", "Museum", 12, 10),
    ("Park", "Museum", 12, 5), ("Park", "Hotel", 0, 5),
    ("Museum", "Tower", 8, 10), ("Museum", "Hotel", 0, 10),
    ("Tower", "Hotel", 0, 5), ("Tower", "Park", 10, 5),
    ("Park", "Tower", 8, 10),
])
# Best feasible tour deliberately skips an unreachable landmark.
run_case(loads, interests, [("Hotel", "Park", 10, 5), ("Park", "Hotel", 0, 5)])
# No closing edge.
run_case(loads, interests, [("Hotel", "Park", 10, 5)])
# A full route exists, but a shorter subset has a greater reward.
run_case(loads, interests, [
    ("Hotel", "Park", 10, 5), ("Park", "Hotel", 100, 1),
    ("Park", "Museum", 1, 100), ("Museum", "Tower", 1, 100),
    ("Tower", "Hotel", 0, 5),
    ("Hotel", "Museum", 99, 1), ("Museum", "Hotel", 0, 1),
])
print("All 4 small-graph checks passed.")
