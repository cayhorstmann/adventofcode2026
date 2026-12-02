import static com.horstmann.adventofcode.Util.*;

import static java.util.stream.Collectors.*;

import java.util.Map;
import java.util.function.Function; 

int position;
List<Integer> program;

void parse(Path path) throws IOException {
	program = Files.readString(path).chars().map("roygbv"::indexOf).boxed().toList();
}

void next(int c) {
	int m = position % 6;
	int r = position / 6;
	position = 6 * (m < c ? r : r + 1) + c; 
}

long part1() {
	position = 0;
	program.stream().forEach(this::next);
    return position;
}

long part2() {
	position = 0;
	Map<Integer, Long> counts = program.stream()
			 .collect(groupingBy(Function.identity(), counting()));
	for (int i = 6; i >= 1; i--) {
		long count = counts.getOrDefault(i % 6, 0L);
		if (count > 0) {
			next(i % 6);
			position += (count - 1) * 6;
		}
	}
	return position;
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
