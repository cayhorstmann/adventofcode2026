import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

import static java.util.stream.Collectors.*;

Map<String, HashSet<String>> graph;
String start;
String adjacent1;
String adjacent2;
String opposite;
int sideLength;
Map<String, Map<String, Integer>> distancesFromCorners;

void parse(Path path) throws IOException {
	graph = new TreeMap<String, HashSet<String>>();
	for (String line : Files.readAllLines(path)) {
		String[] parts = line.split("-");
		String[] vs = parts[1].split(",");
		for (String v : vs) {
			graph.computeIfAbsent(parts[0], _ -> new HashSet<>()).add(v);
			graph.computeIfAbsent(v, _ -> new HashSet<>()).add(parts[0]);
		}
	}
}

String part1() {
	// corners have degree 2
	List<String> corners = graph.keySet().stream().filter(v -> graph.get(v).size() == 2).collect(toCollection(ArrayList::new));
	// For each corner, compute distances of all vertices
	distancesFromCorners = corners.stream()
			.collect(toMap(
					Function.identity(), 
					c -> Graphs.dijkstraCosts(c, graph::get,  (_, _) -> 1)));
	start = corners.get(0);
	// sort corners by distances from start so it contains start, adjacent1, adjacent2, opposite
	corners.sort(Comparator.comparing(distancesFromCorners.get(start)::get));
	adjacent1 = corners.get(1);
	adjacent2 = corners.get(2);
	opposite = corners.get(3);
	sideLength = distancesFromCorners.get(start).get(adjacent1);
	Set<String> points = distancesFromCorners.get(start).keySet();
	
	var halfwayFromStart = points.stream().filter(v -> distancesFromCorners.get(start).get(v) == sideLength).collect(toSet());
	var halfwayFromAdjacent1 = points.stream().filter(v -> distancesFromCorners.get(adjacent1).get(v) == sideLength).collect(toSet());
	var halfwayFromBoth = Sets.intersection(halfwayFromStart, halfwayFromAdjacent1);	
	return halfwayFromBoth.iterator().next();
}

/*
  Given an edge of the square with corners c1 and c2, and a point p inside the square,
  we want d = the distance from the edge to p

  Because we know the network is a rectangular grid, the minimum distance between 
  two points is the taxicab distance.    

  We have d(c1, p) = d1 + d, d(c2, p) = d2 + d, d1 + d2 = sideLength
  Therefore d = (d(c1, p) + d(c2, p) - sideLength) / 2.
 
             d1    d2 
        c1-------------c2
                |
                | d
                |
                p
                
   It doesn't matter whether the edge is horizontal or vertical.
*/
int distanceFromEdge(String p, String c1, String c2) {
	return (distancesFromCorners.get(c1).get(p) + distancesFromCorners.get(c2).get(p) - sideLength) / 2; 	
}

/*
  If we know the top and left edges of the grid and the coordinates (rk,ck) of a point k within the grid, then we can compute 
  the coordinates (rp, cp) of any other point p in the grid.
  
        c1-------------c2
         |
         |-----k
         |
         |---------p
         |
        c3
   
   cp = distanceFromEdge(p, c1, c3) - distanceFromEdge(k, c1, c3) + ck 
   
   and analogous for the row index.
*/

Location locate(String k, String p, Location lp, String c1, String c2, String c3) {
	return new Location(distanceFromEdge(p, c1, c2) - distanceFromEdge(k, c1, c2) + lp.row(),
			distanceFromEdge(p, c1, c3) - distanceFromEdge(k, c1, c3) + lp.col());
}

Location part2(List<Location> knownLocations, String target) {
	
	/*
	    We know the corners of the grid: s = start, a1 = adjacent1, a2 = adjacent2, o = opposite. But we don't know how 
	    they are oriented. There are eight possible ways for the top and left corners:
	 	
	 	s---a1 a1---o  o---a2   a2---s
	 	|      |       |        |
	 	a2     s       a1       o
	 	
        and the 45 degree flips	 	
	 	
	 	s---a2 a1---s  o---a1   a2---o
	 	|      |       |        |
	 	a1     o       a2       s	

    
        We will run through them all and see which of them yield the correct coordinates for the second 
        and third known location, given the first known location. 
        
        When they match, we know which are the top left edges, and we compute the location of the target.
	 */
	
	List<String> corners = List.of(start, adjacent1, opposite, adjacent2);
	for (int i = 0; i < 4; i++) {
		for (int j = -1; j <= 1; j+=2) {
			String topLeft = corners.get(i);
			String topRight = corners.get(Math.floorMod(i + j, 4));
			String bottomLeft = corners.get(Math.floorMod(i - j, 4));
			Location l1 = locate("2", "1", knownLocations.get(0), topLeft, topRight, bottomLeft);
			Location l2 = locate("3", "1", knownLocations.get(0), topLeft, topRight, bottomLeft);
			if (l1.equals(knownLocations.get(1)) && l2.equals(knownLocations.get(2))) {
				return locate(target, "1", knownLocations.get(0), topLeft, topRight, bottomLeft);
			}
		}
	}
	
	return null;
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    time(() -> part2(List.of(new Location(11, 20), new Location(10, 22), new Location(12, 20)), "7"));
    parse(inputPath("z"));
    time(this::part1);
    time(() -> part2(List.of(new Location(47, 30), new Location(29, 59), new Location(56, 35)), "2026"));
}
