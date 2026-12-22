import static com.horstmann.adventofcode.Util.*;
import com.horstmann.adventofcode.*;

static Map<String, Located> locateds;
static Map<String, Location> locations;
static Map<String, Integer> indexes;
static BareissElimination equations;
static double[] solution;
static List<String> lines;

static Location lookup(String a) {
	if (!locations.containsKey(a)) {
		var l = locateds.get(a);
		locations.put(a, l == null ? null : l.location());
	}
	return locations.get(a);
}

sealed interface Located {
	Location location();
}

record At(Location location) implements Located {}

record From(int r, int c, String a) implements Located {
	public Location location() {
		var l = lookup(a); 
		return l == null ? null : l.movedBy(r,  c);
	}
}

record Between(String a, String b) implements Located {
	public Location location() {
		var la = lookup(a);
		var lb = lookup(b);
		return la == null || lb == null ? null : new Location((la.row() + lb.row()) / 2, (la.col() + lb.col()) / 2);
	}
}

int index(String s) {
	if (!indexes.containsKey(s)) { 
		indexes.put(s, indexes.size());
	}
	return indexes.get(s);
}

void parse(Path path) throws IOException {
	locateds = new HashMap<>();
	locations = new HashMap<>();
	indexes = new HashMap<>();
	lines = Files.readAllLines(path);
	for (int i = 0; i < lines.size(); i++) {
		var line = lines.get(i);
		String[] parts = line.split("[ ,]");
		Located located = null;
		index(parts[0]);			
		if (parts[2].equals("at")) {
			located = new At(new Location(Integer.parseInt(parts[3]), Integer.parseInt(parts[4])));
		}
		else if (parts[2].equals("between")) {
			located = new Between(parts[3], parts[5]);
			index(parts[3]);
			index(parts[5]);			
		}
		else  {
			located = new From(Integer.parseInt(parts[2]), Integer.parseInt(parts[3]), parts[5]);
			index(parts[5]);			
		}
		locateds.put(parts[0], located);
	}
}

Location part1() {
	return lookup("SHOVEL");
}

Location location(String name) {
	int s = index(name);
    return new Location((int) solution[2 * s], (int) solution[2 * s + 1]);
}

Location part2(String symbol) {
	int n = 2 * indexes.size();
	long[][] coeff = new long[2 * lines.size()][n + 1];
	for (int i = 0; i < lines.size(); i++) {
		var line = lines.get(i);
		String[] parts = line.split("[ ,]");
		if (parts[2].equals("at")) {
			int ar = Integer.parseInt(parts[3]);
			int ac = Integer.parseInt(parts[4]); 
			int i0 = index(parts[0]);
			coeff[2 * i][2 * i0] = 1;
			coeff[2 * i][n] = ar;
			coeff[2 * i + 1][2 * i0 + 1] = 1;
			coeff[2 * i + 1][n] = ac;
		}
		else if (parts[2].equals("between")) {
			int i0 = index(parts[0]);
			int i3 = index(parts[3]);
			int i5 = index(parts[5]);
			coeff[2 * i][2 * i0] = 2;
			coeff[2 * i][2 * i3] = -1;
			coeff[2 * i][2 * i5] = -1;
			coeff[2 * i + 1][2 * i0 + 1] = 2;
			coeff[2 * i + 1][2 * i3 + 1] = -1;
			coeff[2 * i + 1][2 * i5 + 1] = -1;
		}
		else  {
			int dr = Integer.parseInt(parts[2]);
			int dc = Integer.parseInt(parts[3]); 
			int i0 = index(parts[0]);
			int i5 = index(parts[5]);
			coeff[2 * i][2 * i0] = 1;
			coeff[2 * i][2 * i5] = -1;
			coeff[2 * i][n] = dr;
			coeff[2 * i + 1][2 * i0 + 1] = 1;
			coeff[2 * i + 1][2 * i5 + 1] = -1;
			coeff[2 * i + 1][n] = dc;
		}
	}
	equations = new BareissElimination(coeff); // GaussianElimination(coeff);
	solution = equations.solve();
	
	return location(symbol);
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    time(() -> part2("SHOVEL"));
    parse(inputPath("z"));
    time(this::part1);
    time(() -> part2("X"));
}