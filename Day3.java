import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

CharGrid forest;

void parse(Path path) throws IOException {
	forest = CharGrid.parse(path);
}

long part1() {
	long squares = 0;
	for (int r1 = 0; r1 < forest.rows(); r1++)
		for (int c1 = 0; c1 < forest.cols(); c1++) {
			if (forest.get(r1, c1) == '#') {
				for (int s = 1; r1 + s < forest.rows() && c1 + s < forest.cols(); s++) {
					if (forest.get(r1, c1 + s) == '#' && forest.get(r1 + s, c1) == '#' && forest.get(r1 + s, c1 + s) == '#')
						squares++;
				}
			}
		}
    return squares;
}

final Character TREE = Character.valueOf('#'); 

boolean isSquare(Location a, Location b) {
	if (a.equals(b)) return false;
	var ax = a.col();
	var ay = a.row();
	var bx = b.col();
	var by = b.row();
	return (ax + bx + by - ay) % 2 == 0 && 
		TREE.equals(forest.get((ay + by + ax - bx) / 2, (ax + bx + by - ay) / 2)) &&
		(ay + by + ax - bx) % 2 == 0 &&
		TREE.equals(forest.get((ay + by - ax + bx) / 2, (ax + bx - by + ay) / 2));
}

long part2() {
	long squares = 0;
	var trees = forest.findAll('#').toList();
	for (var a : trees) 
		for (var b : trees) {
			if (isSquare(a, b))
				squares++;
		}
    return squares / 4; // TODO: Actually could just look at the diagonal that goes down and right
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    parse(inputPath("b"));
    time(this::part2);
    parse(inputPath("z"));
    time(this::part1);
    time(this::part2);
}
