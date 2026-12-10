import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

enum Connector {
	NS('|', Set.of(Direction.N, Direction.S), 2),
	EW('-', Set.of(Direction.E, Direction.W), 3),
	SE('F', Set.of(Direction.S, Direction.E), 5),
	SW('7', Set.of(Direction.S, Direction.W), 7),
	NE('L', Set.of(Direction.N, Direction.E), 11),
	NW('J', Set.of(Direction.N, Direction.W), 13),
	DAMAGED('.', Set.of(Direction.N, Direction.S, Direction.E, Direction.W), 0),
	OBSTRUCTION('#', Set.of(), 0);
	
	char symbol;
	Set<Direction> directions;
	int cost;
	
	Connector(char symbol, Set<Direction> directions, int cost) {
		this.symbol = symbol;
		this.directions = directions;
		this.cost = cost;
	}
}

CharGrid grid;
Map<Character, Connector> connectors = new HashMap<>();;

void parse(Path path) throws IOException {
	grid = CharGrid.parse(path);
}

boolean isCompatible(CharGrid g, Location l, Connector c) {
	if (c.cost == 0) return false;
	for (var d : Direction.MAIN_DIRECTIONS) { 
		Character n = g.get(l.moved(d));
		if (c.directions.contains(d)) {
			if (n == null) return false;
			Connector neighbor = connectors.get(n);
			if (!neighbor.directions.contains(d.opposite())) return false;		
		} else if (n != null) {
			Connector neighbor = connectors.get(n);
			if (neighbor.directions.contains(d.opposite()) && neighbor.cost > 0) return false;					
		}
	}
	return true;
}

boolean deduceConnectors(CharGrid g) {
	boolean progress = false;
	for (Location l : g.findAll('.').toList()) {
		int compatibles = 0;
		Connector compatible = null;
		for (Connector c : Connector.values()) {
			if (isCompatible(g, l, c)) {
				compatible = c;
				compatibles++;
			}
		}
		if (compatibles == 1) {
			g.put(l, compatible.symbol);
			progress = true;
		}
	}
	return progress;
}

int cost(Location l) {
	return 1 + l.row() + 1000 * l.col();
}

long cost() {
	long sum = 0;
	for (Location l : grid.locations().toList()) {
		sum += cost(l) * connectors.get(grid.get(l)).cost;
	}
	return sum;
	
}

long part1() {
	while (deduceConnectors(grid)) ;
	return cost();
}

/**
 * @return the length of the loop passing through l, or 0 if none
 */
int loop(CharGrid g, Location l) {
	int count = 0;
	Location n = l;
	Direction incoming = null;
	do {
		Connector c = connectors.get(g.get(n));
		if (c.cost == 0) return 0; 
		count++;
		if (incoming == null) {
			incoming = c.directions.iterator().next();
		} else {
			incoming = Sets.difference(c.directions, Set.of(incoming.opposite())).iterator().next();
		}
		n = n.moved(incoming);		
	} while (!n.equals(l));
	return count;
}

boolean complete(CharGrid g) {
	var l = g.findFirst('.');  
	if (l == null) return false;
	for (Connector c : Connector.values()) {
		if (isCompatible(g, l, c)) {
			g.put(l, c.symbol);
			var length = loop(g, l);
			if (length == g.rows() * g.cols() - g.findAll('#').count()) return true;
			if (length == 0) {
				if (complete(g)) return true;
			}
			g.put(l, '.');
		}
	}
	return false;
}

long part2() {
	complete(grid);
	return cost();
}

void main() throws Exception {
	for (Connector c : Connector.values()) connectors.put(c.symbol, c);

    parse(inputPath("a"));
    time(this::part1);
    time(this::part2);
    log(grid);
    parse(inputPath("z"));
    time(this::part1);
    time(this::part2);
}