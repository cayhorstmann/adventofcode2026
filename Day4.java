import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

import static java.util.stream.Collectors.*;

List<String> barcodes;

void parse(Path path) throws IOException {
	barcodes = Files.readAllLines(path);
}

boolean differentColor(char a, char b) {
	return a != '?' && b != '?' && a != b;
}

boolean canColorWith(String barcode, int n) {
	for (int k = 0; k < n; k++) {
		char color = '?';
		for (int i = k; i < barcode.length(); i += n) {
			char currentColor = barcode.charAt(i);			
			if (differentColor(color, currentColor)) return false;
			if (currentColor != '?') color = currentColor;
		}
	}
	return true;
}

int colorsNeeded(String barcode) {
	for (int n = 1; ; n++) {
		if (canColorWith(barcode, n)) {
			return n;
		}
	}
}


long part1() {
	long sum = 0;
	for (String barcode : barcodes) {
		int n = colorsNeeded(barcode);
		log(barcode, n);
		sum += n;
	}
	return sum;
}

long part2() {
	String barcode = barcodes.stream().collect(joining());
	return colorsNeeded(barcode);
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    Util.logging = false;
    parse(inputPath("b"));
    time(this::part2);
    parse(inputPath("z"));
    time(this::part1);
    time(this::part2);
}
