# City Tour Planner — Dynamic Programming

A Java graph optimization project developed for CME2204, Dokuz Eylül University,
May 2024. It plans a personalized round trip that starts and ends at a hotel,
maximizing total landmark attractiveness without revisiting any other landmark.

## Problem

The city is a directed, weighted graph. Each street has a travel time and a
base attractiveness score. Each landmark has a visitor load and a personal
interest rating between zero and one.

For an edge arriving at landmark v in t minutes, the implemented score is:

```text
adjusted_score = base_score × interest[v] × max(1 - load[v] × 0.03 × t, 0.1)
```

The code interprets time-to-landmark as the travel time of the incoming edge,
not cumulative arrival time; under that assumption, scores are additive.
The tour must return to Hotel and visit each other landmark at most once.
A tour can visit a subset of the landmarks. It must visit at least one other
landmark.

## Approach

The algorithm uses top-down dynamic programming with memoization and a bitmask
representing visited landmarks.

- **State:** current landmark and visited-landmark bitmask.
- **Transition:** consider streets to unvisited landmarks and add their adjusted
  reward to the best feasible remaining tour.
- **Return:** an edge back to Hotel is an eligible terminal transition after
  leaving Hotel.
- **Memoization:** cache the best score, total travel time and remaining route
  for each state.
- **Output:** ordered round trip, maximum score, total travel time and runtime.

There are at most O(n × 2^n) states and O(n² × 2^n) edge transitions for a
dense simple graph. Since this version copies and stores route lists, its
worst-case time and memory can reach O(n³ × 2^n) and O(n² × 2^n), respectively.
The exact method is intended for small graphs, not city-scale routing.
The implementation rejects more than 30 landmarks to avoid integer bitmask
overflow; practical limits are considerably lower.

## Example

The included fictional input contains four landmarks.

```mermaid
flowchart LR
    H[Hotel] -->|5 min| P[Park]
    P -->|5 min| M[Museum]
    M -->|10 min| T[Tower]
    T -->|5 min| H
```

Optimal route found on the example (other available streets are not shown):

```text
Hotel → Park → Museum → Tower → Hotel
Best score: 20.14
Total time: 25.00 min
```

## Getting Started

Requires a JDK (Java 11 or later) and no third-party Java dependencies.

From the repository root:

```bash
javac -encoding UTF-8 -d out src/HW2/*.java
java -cp out HW2.Main
```

To use another input directory:

```bash
java -cp out HW2.Main path/to/inputs
```

The directory must contain the following whitespace-delimited text files
with one header row each. Landmark names must be single tokens.

| File | Columns |
| --- | --- |
| visitor_load.txt | Landmark, VisitorLoad |
| personal_interest.txt | Landmark, PersonalInterest |
| landmark_map_data.txt | From, To, BaseScore, TravelTime |

Street direction matters; add an explicit reverse row if the street is
bidirectional. Interest and visitor load are matched by landmark name.

## Verification

The Java source was compiled and tested with Java 21. A small Python
verification script independently enumerates simple tours and compares the
reported score, path and time with the exact optimum, including scenarios
where a subset is preferable, a landmark is disconnected, or no tour exists.

After compiling, run:

```bash
python tests/check_tours.py
```

All four included small-graph checks passed. The original assignment input
files were not present in the archive; the examples are newly created and
do not reproduce the original course test cases.

## Project Structure

```text
city-tour-dp/
├── src/HW2/
│   ├── Landmark.java
│   ├── Main.java
│   ├── Reader.java
│   ├── TourPlanner.java
│   └── WayInfos.java
├── data/
│   ├── landmark_map_data.txt
│   ├── personal_interest.txt
│   └── visitor_load.txt
├── tests/check_tours.py
├── .gitignore
└── README.md
```

## Academic Context

Individual university assignment by **Taha Buğra Küçükenez**.

The original memoized bitmask design and attractiveness formula were retained.
For this portfolio version, input loading was made portable, preferences are
matched by landmark name, duplicate Hotel output and runtime units were fixed,
and the recurrence now permits returning to Hotel after a feasible subset
rather than forcing every landmark to be visited. No-tour handling, a bitmask
size guard, fictional input files and independent small-graph tests were added.
Original course handouts and IDE screenshots were excluded.
