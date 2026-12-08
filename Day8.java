import static com.horstmann.adventofcode.Util.*;

String seed;
int start;
int length;

void parse(Path path) throws IOException {
	String[] tokens = Files.readString(path).split("\\s+");
	seed = tokens[1];
	start = Integer.parseInt(tokens[4]);
	length = Integer.parseInt(tokens[7]);
}


String part1() {
	StringBuilder pass = new StringBuilder(seed);
	int n = 1;
	do {
		var s = new StringBuilder(pass.substring(n - 1, 2 * n - 1));
		s.reverse();
		pass.append(s);
		n++;
	}
	while (pass.length() < start - 1 + length);
	return pass.substring(start - 1, start - 1 + length);
}

/*

l = length of password

          j             n
0 1 2 3 4|0|2 1|4 3 2|2 0 4 3|
                        i
                                                
The kth subsequence has length k and starts at s_k = l + 1 + ... + (k - 1)
(exception: the 0th subsequence has length l and starts at 0) 

Write n = s_k + i, 0 ≤ i < k

The k^{th} subsequence comes from reversing the sequence with length k 
starting at k - 1, so the reverse is at j = 2k - 2 - i 

In the example above, n = 12, k = 4, s_4 = 11, i = 1, j = 5

Then compute recursively (or with a loop) until j < n. Since j < 2k <= √n, 
we go from n = 10^14 to 10^7 etc., taking just a few iterations.    

*/

long index(long n, int l) {
	if (n < l) return n;
	// find k so that n is in the kth subsequence
	long k = 1;
	long s = 0;
	while (s + k <= n - l) { s += k; k++; }	
	long i = n - l - s;
	return index(2 * k - 2 - i, l);
}

String part2() {
	long n = 100000000000000L + start;
	var pass = new StringBuilder();
	for (int i = 0; i < length; i++) {
		long j =  index(n + i - 1, seed.length());
		pass.append(seed.charAt((int)j));
	}
	return pass.toString();
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    time(this::part2);
    parse(inputPath("z"));
    time(this::part1);
    time(this::part2);
}
