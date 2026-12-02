import static com.horstmann.adventofcode.Util.*;

import static java.util.stream.Collectors.*; 

SequencedSet<Map.Entry<Integer, Long>> entries;	// (id, count) sorted by count

// TODO It's wasteful to sort. Just put in two queues

void parse(Path path) throws IOException {
	var ids = parseIntegers(Files.readString(path));
	entries = new TreeSet<>(
			Comparator.comparing(Map.Entry<Integer, Long>::getValue) // TODO: Why types needed?
			.thenComparing(Map.Entry::getKey));	
	Map<Integer, Long> counts = ids.stream()
			.collect(groupingBy(Function.identity(), counting()));	
	entries.addAll(counts.entrySet());
}

long productOfFirstKeys(SequencedCollection<Map.Entry<Integer, Long>> es, int n) {
	return es.stream().limit(n).reduce(1L, (p, e) -> p * e.getKey(), (x, y) -> x * y);
}

long part1() {
    return productOfFirstKeys(entries.reversed(), 3);
}

long part2() {
    return productOfFirstKeys(entries, 3);
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    time(this::part2);
    parse(inputPath("z"));
    time(this::part1);
    time(this::part2);
}
