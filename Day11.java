import com.horstmann.adventofcode.*;
import static com.horstmann.adventofcode.Util.*;

interface Instruction {
	long exec(long acc);
	long[] inverse(long[] intervals);
}

record Add(long arg) implements Instruction {
	public long exec(long acc) { return acc + arg; }
	public long[] inverse(long[] intervals) {
		long[] intervalInverses = new long[intervals.length];
		for (int i = 0; i < intervals.length; i++) {
			intervalInverses[i] = intervals[i] - arg;
		}
		return intervalInverses;
	}
}

record Sub(long arg) implements Instruction {
	public long exec(long acc) { return arg - acc; }
	public long[] inverse(long[] intervals) {
		long[] intervalInverses = new long[intervals.length];
		for (int i = 0; i < intervals.length; i++) {
			intervalInverses[i] = arg - intervals[intervals.length - 1 - i];
		}
		return intervalInverses;
	}
}

record AddIfGreater(long arg, long arg2) implements Instruction {
	public long exec(long acc) { return acc > arg2 ? acc + arg : acc; }
	public long[] inverse(long[] intervals) {
		long[] domain = new long[] { arg2 + 1, Long.MAX_VALUE };
		long[] domainComplement = new long[] { Long.MIN_VALUE, arg2 };
		long[] intervalInverses = new long[intervals.length];
		for (int i = 0; i < intervals.length; i++) {
			intervalInverses[i] = intervals[i] - arg;
		}
		return Intervals.union(Intervals.intersection(domainComplement, intervals, true), 
				Intervals.intersection(domain, intervalInverses, true), true);
	}
}

record AddIfLess(long arg, long arg2) implements Instruction {
	public long exec(long acc) { return acc < arg2 ? acc + arg : acc; }
	public long[] inverse(long[] intervals) {
		long[] domain = new long[] { Long.MIN_VALUE, arg2 - 1 };
		long[] domainComplement = new long[] { arg2, Long.MAX_VALUE };
		long[] intervalInverses = new long[intervals.length];
		for (int i = 0; i < intervals.length; i++) {
			intervalInverses[i] = intervals[i] - arg;
		}
		return Intervals.union(Intervals.intersection(domainComplement, intervals, true), 
				Intervals.intersection(domain, intervalInverses, true), true);
	}
}

record SubIfGreater(long arg, long arg2) implements Instruction {
	public long exec(long acc) { return acc > arg2 ? arg - acc : acc; }
	public long[] inverse(long[] intervals) {
		long[] domain = new long[] { arg2 + 1, Long.MAX_VALUE };
		long[] domainComplement = new long[] { Long.MIN_VALUE, arg2 };
		long[] intervalInverses = new long[intervals.length];
		for (int i = 0; i < intervals.length; i++) {
			intervalInverses[i] = arg - intervals[intervals.length - 1 - i];
		}
		return Intervals.union(Intervals.intersection(domainComplement, intervals, true), 
				Intervals.intersection(domain, intervalInverses, true), true);
	}
}

record SubIfLess(long arg, long arg2) implements Instruction {
	public long exec(long acc) { return acc < arg2 ? arg - acc : acc; }
	public long[] inverse(long[] intervals) {
		long[] domain = new long[] { Long.MIN_VALUE, arg2 - 1 };
		long[] domainComplement = new long[] { arg2, Long.MAX_VALUE };
		long[] intervalInverses = new long[intervals.length];
		for (int i = intervals.length - 1; i >= 0; i--) {
			intervalInverses[i] = arg - intervals[intervals.length - 1 - i];
		}
		return Intervals.union(Intervals.intersection(domainComplement, intervals, true), 
				Intervals.intersection(domain, intervalInverses, true), true);
	}
}

List<Instruction> instructions;
void parse(Path path) throws IOException {
	instructions = new ArrayList<>();
	
	for (String line : Files.readAllLines(path)) {
		String[] parts = line.split(" ");
		boolean subtract = parts[3].equals("-");
		long arg1 = Long.parseLong(parts[subtract ? 2 : 4]);
		if (parts.length > 5) {
			long arg2 = Long.parseLong(parts[8]);
			if (parts[7].equals(">")) {
				instructions.add(subtract ? new SubIfGreater(arg1, arg2) : new AddIfGreater(arg1, arg2));
			} else {
				instructions.add(subtract ? new SubIfLess(arg1, arg2) : new AddIfLess(arg1, arg2));
			}
			
		} else {
			instructions.add(subtract ? new Sub(arg1) : new Add(arg1));
		}		
	}
}

long exec(List<Instruction> instructions, long acc) {
	for (Instruction instr : instructions) {
		acc = instr.exec(acc);
	}
	return acc;
}


long part1() {	
	return exec(instructions, 2026);
}

long part2() {
	long[] intervals = new long[] { 2026, 2026 };
	for (int i = instructions.size() - 1; i >= 0; i--) {
		intervals = instructions.get(i).inverse(intervals);
		log(intervals);
	}
	long size = 0;
	for (int i = 0; i < intervals.length; i += 2)
		size += intervals[i + 1] - intervals[i] + 1;
	return size;
}

void main() throws Exception {
    parse(inputPath("a"));
    time(this::part1);
    time(this::part2);
    parse(inputPath("z"));
    time(this::part1);
    Util.logging = false;
    time(this::part2);
}
