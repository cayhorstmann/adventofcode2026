import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

import static java.util.stream.Collectors.*;

import java.io.IOException;
import java.util.function.ToLongBiFunction;

/*

Each room has four entrances and up to six paths between them--see enum below  
 
         N
       ╱ │ ╲
     W─── ───E
       ╲ │ ╱  
         S
 */

interface Room {
	enum Path { NS, EW, NW, NE, SW, SE; }

	Location west();
	Location north();
	Location east();
	Location south();
	Function<Location, Set<Location>> neighbors();
	ToLongBiFunction<Location, Location> neighborDistances();
	default EnumMap<Path, Long> bestPaths() {
		EnumMap<Path, Long> roomPaths = new EnumMap<Path, Long>(Path.class);
		
		Map<Location, Long> westDistances = Graphs.longDijkstraCosts(west(), neighbors(), neighborDistances());
		
		if (westDistances.containsKey(north()))
			roomPaths.put(Path.NW, westDistances.get(north()));
		if (westDistances.containsKey(east()))
			roomPaths.put(Path.EW, westDistances.get(east()));
		if (westDistances.containsKey(south()))		
			roomPaths.put(Path.SW, westDistances.get(south()));

		Map<Location, Long> northDistances = Graphs.longDijkstraCosts(north(), neighbors(), neighborDistances());
		
		if (northDistances.containsKey(south()))
			roomPaths.put(Path.NS, northDistances.get(south()));
		if (northDistances.containsKey(east()))
			roomPaths.put(Path.NE, northDistances.get(east()));
		
		Map<Location, Long> southDistances = Graphs.longDijkstraCosts(south(), neighbors(), neighborDistances()); 

		if (southDistances.containsKey(east()))
			roomPaths.put(Path.SE, southDistances.get(east()));
		return roomPaths;
	}
}

record RecursiveRoom(CharGrid recursive, CharGrid mundane) implements Room {
	public Location west() { return new Location(mundane.rows() / 2, 0); }
	public Location east() { return new Location(mundane.rows() / 2, mundane.cols() - 1); }
	public Location north() { return new Location(0, mundane.cols() / 2); }
	public Location south() { return new Location(mundane.rows() - 1, mundane.cols() / 2); }
	public Function<Location, Set<Location>> neighbors() {	
		return loc -> mundane.mainNeighbors(loc).stream().filter(l -> mundane.get(l) == '.').collect(toSet());
	}
	public ToLongBiFunction<Location, Location> neighborDistances() { return (_, _) -> 1; }
	
	EnumMap<Path, Long> expand(Map<Character, EnumMap<Path, Long>> roomPaths) {
/*
 
Build a graph whose vertices are the entries/exits of the recursive rooms. Then find the shortest paths
from the middles of the sides.

  o    o  *   o   o 
 ╱│╲ ╱│╲ ╱│╲ ╱│╲ ╱│╲ 
o- -o- -o- -o- -o- -o
 ╲│╱ ╲│╱ ╲│╱ ╲│╱ ╲│╱   		
  o   o   o   o   o  
 ╱│╲ ╱│╲ ╱│╲ ╱│╲ ╱│╲ 
o- -o- -o- -o- -o- -o
 ╲│╱ ╲│╱ ╲│╱ ╲│╱ ╲│╱   		
  o   o   o   o   o  
 ╱│╲ ╱│╲ ╱│╲ ╱│╲ ╱│╲ 
*- -o- -o- -o- -o- -*
 ╲│╱ ╲│╱ ╲│╱ ╲│╱ ╲│╱   		
  o   o   o   o   o  
 ╱│╲ ╱│╲ ╱│╲ ╱│╲ ╱│╲ 
o- -o- -o- -o- -o- -o
 ╲│╱ ╲│╱ ╲│╱ ╲│╱ ╲│╱   		
  o   o   o   o   o  
 ╱│╲ ╱│╲ ╱│╲ ╱│╲ ╱│╲ 
o- -o- -o- -o- -o- -o
 ╲│╱ ╲│╱ ╲│╱ ╲│╱ ╲│╱   		
  o   o   *   o   o  
  			   			
This graph has locations (r, c), 0 ≤ r, c, ≤ 2s, where either r is odd and c is even 
or r is even and c is odd. (s = side length of the room.)

Each (r, c) has ≤ 6 neighbors:
    (r, c ± 2) and (r ± 1, c ± 1) when c is even, 
    (r ± 2, c) and (r ± 1, c ± 1) when c is odd. 
   			
   			
   			
 */

		Room expandedRoom = new Room() {
			public Location west() { return new Location(mundane.rows(), 0); }
			public Location east() { return new Location(mundane.rows(), 2 * mundane.cols()); }
			public Location north() { return new Location(0, mundane.cols()); }
			public Location south() { return new Location(2 * mundane.rows(), mundane.cols()); }
			public Function<Location, Set<Location>> neighbors() {
				return l -> expandedNeighbors(l, roomPaths);
			}
			public ToLongBiFunction<Location, Location> neighborDistances() { 
				return (a, b) -> expandedDistance(a, b, roomPaths);
			}
		};
		
		var result = expandedRoom.bestPaths();
		return result;
	}
	
	String svg(Map<Character, EnumMap<Path, Long>> roomPaths) {
		return toSvg(mundane.rows(), 
				(a, b) -> expandedNeighbors(a, roomPaths).contains(b) 
				&& expandedDistance(a, b, roomPaths) != null); 
	}
	
	/*
	   If a, b are distinct expanded neighbors, corresponding to exits of the 
	   maze at row (mr, mc), then a.row() + da = b.row() + db = 2⋅mr + 1 with -1 ≤ da, db ≤ 1
	   (da = ± 1 for top or bottom, 0 for left or right exit)
	   So a.row() + b.row() = 4⋅mr + 2 - (da + db)
	   But you can't have da + db = ±2, because then you'd have the top
	   or bottom exit twice. Hence mr = (a.row() + b.row()) / 4     
	*/ 
	static Location base(Location a, Location b) {
		return new Location((a.row() + b.row()) / 4, (a.col() + b.col()) / 4);
	}

	static Path path(Location a, Location b) {
		if (a.row() == b.row()) return Path.EW;
		if (a.col() == b.col()) return Path.NS;
		int rmax = Math.max(a.row(), b.row()); // even for S, odd for N
		int cmax = Math.max(a.col(), b.col()); // even for E, odd for W
		if (rmax % 2 == 0) return cmax % 2 == 0 ? Path.SE : Path.SW;
		else return cmax % 2 == 0 ? Path.NE : Path.NW;
	}
	
	boolean isValidExpanded(Location a) {
		int s = recursive.rows();
		return a.row() >= 0 && a.row() <= 2 * s 
				&& a.col() >= 0 && a.col() <= 2 * s;
	}
	
	Set<Location> expandedNeighbors(Location l, Map<Character, EnumMap<Path, Long>> roomPaths) {
		int r = l.row(), c = l.col();
		var ns = c % 2 == 0 ? Stream.of(new Location(r, c + 2), new Location(r, c - 2),
					new Location(r + 1, c + 1), new Location(r + 1, c - 1), 
					new Location(r - 1, c + 1), new Location(r - 1, c - 1))
				: Stream.of(new Location(r + 2, c), new Location(r - 2, c),
					new Location(r + 1, c + 1), new Location(r + 1, c - 1), 
					new Location(r - 1, c + 1), new Location(r - 1, c - 1));
		return ns.filter(n -> expandedDistance(l, n, roomPaths) != null).collect(toSet());
	}
	
	Long expandedDistance(Location a, Location b, Map<Character, EnumMap<Path, Long>> roomPaths) {
		if (!(isValidExpanded(a) && isValidExpanded(b))) return null;
		return roomPaths.get(recursive.get(base(a, b))).get(path(a, b));
	}
};

Map<Character, RecursiveRoom> rooms;

static String toSvg(int n, BiPredicate<Location, Location> connected) {
    int scale = 40;
    int margin = 20;
    int radius = 3;

    int extent = 2 * n;
    int size = 2 * margin + extent * scale;

    List<Location> nodes = new ArrayList<>();
    for (int r = 0; r <= extent; r++) {
        for (int c = 0; c <= extent; c++) {
            if (r % 2 != 0 && c % 2 == 0 || c % 2 != 0 && r % 2 == 0) {
                nodes.add(new Location(r, c));
            }
        }
    }

    StringBuilder svg = new StringBuilder();
    svg.append("""
        <svg xmlns="http://www.w3.org/2000/svg"
             width="%d" height="%d"
             viewBox="0 0 %d %d">
        """.formatted(size, size, size, size));

	svg.append("""
  			<g stroke="gray" stroke-width="0.5">
			""");
    for (int i = 0; i <= extent; i+=2) {
    	svg.append("""
    			<line x1="%d" y1="%d" x2="%d" y2="%d"/>
			""".formatted(margin, margin + i * scale, margin + extent * scale, margin + i * scale));
    	svg.append("""
    			<line x1="%d" y1="%d" x2="%d" y2="%d"/>
			""".formatted(margin + i * scale, margin, margin + i * scale, margin + extent * scale));
    }
	svg.append("</g>");
	svg.append("""
			      <g stroke="black" stroke-width="2.5">
			""");
    for (int i = 0; i < nodes.size(); i++) {
        Location a = nodes.get(i);
        for (int j = i + 1; j < nodes.size(); j++) {
            Location b = nodes.get(j);
            if (connected.test(a, b)) {
                svg.append("""
                    <line x1="%d" y1="%d"
                          x2="%d" y2="%d"/>
                    """.formatted(
                        margin + a.col() * scale,
                        margin + a.row() * scale,
                        margin + b.col() * scale,
                        margin + b.row() * scale));
            }
        }
    }

    svg.append("</g>\n");
    svg.append("<g fill=\"blue\">\n");
    for (Location p : nodes) {
        svg.append("""
            <circle cx="%d" cy="%d" r="%d"/>
            """.formatted(
                margin + p.col() * scale,
                margin + p.row() * scale,
                radius));
    }
    svg.append("</g>\n</svg>\n");

    return svg.toString();
}

void parse(Path path) throws IOException {
	rooms = new HashMap<>();
	String input = Files.readString(path);
	int i = 0;
	while (true) {
		i = input.indexOf("Room", i);
		if (i == -1) return;
		char name = input.charAt(i + 6);
		i = input.indexOf("\n\n", i);
		int j = input.indexOf("\n\n", i + 2);
		CharGrid recursive = CharGrid.parse(input.substring(i + 2, j));
		i = input.indexOf("\n\n", j + 2);
		if (i == -1) i = input.length();
		CharGrid mundane = CharGrid.parse(input.substring(j + 2, i));
		rooms.put(name, new RecursiveRoom(recursive, mundane));
	}
}

Map<Character, EnumMap<Room.Path, Long>> expand(Map<Character, EnumMap<Room.Path, Long>> roomPaths) {
	Map<Character, EnumMap<Room.Path, Long>> result = new HashMap<>();
	for (var entry : rooms.entrySet()) {
		result.put(entry.getKey(), entry.getValue().expand(roomPaths));
	}	
	return result;
}

long part1(int expansions) {
	Map<Character, EnumMap<Room.Path, Long>> roomPaths = new HashMap<>();
	for (var entry : rooms.entrySet()) {
		var paths = entry.getValue().bestPaths();
		paths.replaceAll((_, v) -> v + 1);
		roomPaths.put(entry.getKey(), paths);
	}
	for (int i = 0; i < expansions; i++) {
		roomPaths = expand(roomPaths);
	}
	
	return roomPaths.get('T').get(Room.Path.EW);
}

void main() throws Exception {
    parse(inputPath("a"));
    time(() -> part1(1) - 1);
    time(() -> part1(9) - 1);
    parse(inputPath("z"));
    time(() -> part1(9) - 1);
}
