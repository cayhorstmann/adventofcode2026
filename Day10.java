import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

import static java.util.stream.Collectors.*;

List<CharGrid> grids;
Map<CharGrid, Map<Location, Location>> shelters;

void parse(Path path) throws IOException {
	shelters =  new HashMap<>(); 
	grids = Stream.of(Files.readString(path).split("\n\n")).map(CharGrid::parse).toList();
}

Set<Location> moves(CharGrid g, Location loc) {
	return g.mainNeighbors(loc).stream().filter(l -> g.get(l) != '#').collect(toSet()); 
}

int shelterRobots(CharGrid g) {
	var robots = g.findAll('@').toList();
	shelters.put(g, new HashMap<>());
	int moves = 0; 
	for (var r : robots) {
		var result = Graphs.dijkstraCosts(r, l -> moves(g, l), (_, _) -> 1);
	    for (var e : result.entrySet()) {
	    	if (g.get(e.getKey()) == 'S') {
	    		moves += e.getValue();
	    		shelters.get(g).put(r, e.getKey());
	    	}
	    }
	}
	return moves;
}

Set<List<Location>> moves2(CharGrid g, List<Location> locs) {
	var result = new HashSet<List<Location>>();
	if (locs.stream().allMatch(l -> g.get(l) == 'S')) return result;
	for (Direction d : Direction.MAIN_DIRECTIONS) {
		var newLocs = new ArrayList<Location>(locs);
		for (int i = 0; i < locs.size(); i++) {
			var loc = locs.get(i).moved(d);
			if (g.isValid(loc) && g.get(loc) != '#')
				newLocs.set(i, loc);
		}
		if (!newLocs.equals(locs))
			result.add(newLocs);		
	}
	return result;
}

int shelterRobots2(CharGrid grid) {
	var robots = grid.findAll('@').toList();
	var goal = robots.stream().map(r -> shelters.get(grid).get(r)).toList();
	var shortestPathsToShelter = new HashMap<Location, Map<Location, Integer>>();
	for (var s : goal) 
		shortestPathsToShelter.put(s, 
				Graphs.dijkstraCosts(s, l -> moves(grid, l), (_, _) -> 1));
	
	var result = Graphs.astar(robots, goal, l -> moves2(grid, l), (_, _) -> 1, (cs, gs) -> {
		int max = 0;
		
		for (int i = 0; i < cs.size(); i++) {
			var c = cs.get(i);
			var g = gs.get(i);
			max = Math.max(max, shortestPathsToShelter.get(g).get(c));		
		}
		return max;		
	});
	return result.size() - 1;
}


long part1() {
	long product = 1;
	for (CharGrid g : grids) {
		var min = shelterRobots(g);
		product *= min;
	}
	return product;
}

long part2() {
	long product = 1;
	for (CharGrid g : grids) {
		var min = shelterRobots2(g);
		log(min);
		product *= min;
	}
	return product;
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    time(this::part2);
    parse(inputPath("z"));
    time(this::part1);
    time(this::part2);
}
