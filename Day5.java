import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

import static java.util.stream.Collectors.*;

List<String> buttons;

void parse(Path path) throws IOException {
	buttons = new ArrayList<>(List.of(Files.readString(path).split("[\\]\\[ ]+")));
	buttons.remove(0);
	log(buttons);
}

int act(int display, String button) {
	if (button.matches("[0-9]")) {
		int value = button.charAt(0) - '0';
		if (display == 0) return value; else return 10 * display + value;
	} else if (button.matches("\\*[0-9]")) {
		int value = button.charAt(1) - '0';
		return display * value;
	} else if (button.matches("/[0-9]")) {
		int value = button.charAt(1) - '0';
		return display / value;
	} else if (button.matches("[0-9]->[0-9]")) {
		return Integer.parseInt(("" + display).replaceAll("" + button.charAt(0), "" + button.charAt(3)));
	} else if (button.equals("oct")) {
		return Integer.parseInt(Integer.toOctalString(display));
	} else if (button.equals("bksp")) {
		return display / 10;		
	} else {
		throw new IllegalArgumentException();
	}
}

int act2(int display, String button) {
	int result = act(display, button);
	return result <= 9999 ? result : display;
}

long part1() {
	long sum = 0;
	var values = new HashSet<Integer>();
	for (String b1 : buttons)
		for (String b2 : buttons)
			for (String b3 : buttons)
				values.add(act(act(act(0, b1), b2), b3));
	for (int i : values) sum += i;
	return sum;
}

long part2() {
	var neighbors = new HashMap<Integer, Set<Integer>>();
	for (int i = 0; i <= 9999; i++) {
		var display = i;
		neighbors.put(i, buttons.stream().map(b -> act2(display, b)).collect(toSet()));
	}
	
	return Graphs.bfs(0, neighbors::get).keySet().stream().mapToInt(i -> i).sum();
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    Util.logging = false;
    time(this::part2);
    parse(inputPath("z"));
    time(this::part1);
    time(this::part2);
}
