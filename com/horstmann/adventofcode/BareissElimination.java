package com.horstmann.adventofcode;

import module java.base;

/*

This is a modification of Gaussian elimination in which the triangular matrix has only integer elements.
The downside: those integers grow quickly, so the computation requires BigInteger and is  s l o w.

https://en.wikipedia.org/wiki/Bareiss_algorithm
https://erickmrlsn-ui.github.io/Bareiss-Montante-s-calculator/theory.html 

*/

public class BareissElimination {
	public BigInteger determinant;
	public int rank;
	public BigInteger[][] coefficients;
	private int[] pivots;

	public BareissElimination(long[][] m) {
		int rows = m.length;
		int cols = m[0].length;
		coefficients = new BigInteger[m.length][];
		for (int i = 0; i < rows; i++) {
			coefficients[i] = new BigInteger[cols];
			for (int j = 0; j < cols; j++)
				coefficients[i][j] = BigInteger.valueOf(m[i][j]);
		}
	    pivots = new int[rows];
		BigInteger prev = BigInteger.ONE;
		int sign = 1;
		int r = 0;
		for (int c = 0; c < cols - 1 && r < rows; c++) {
			if (coefficients[r][c].equals(BigInteger.ZERO)) {
				int swap = -1;
				// TODO Here one could pick the smallest column value as a better pivot
				for (int i = r + 1; i < rows && swap < 0; i++) { 
					if (!coefficients[i][c].equals(BigInteger.ZERO)) swap = i;
				}
				if (swap < 0) {
					sign = 0;
					continue;
				} // whole column is zero: singular
				BigInteger[] tmp = coefficients[r];
				coefficients[r] = coefficients[swap];
				coefficients[swap] = tmp;
				sign = -sign;
			}
			BigInteger pivot = coefficients[r][c];
	        pivots[r] = c;
			for (int i = r + 1; i < rows; i++) {
				for (int j = c + 1; j < cols; j++) {
					coefficients[i][j] = (coefficients[i][j].multiply(pivot).
							subtract(coefficients[i][c].multiply(coefficients[r][j]))).divide(prev);
				}
				coefficients[i][c] = BigInteger.ZERO;
			}
			prev = pivot;
			r++;
		}
		rank = r;
		if (rows == cols - 1 && rank == rows)
			determinant = sign > 0 ? prev : prev.negate();
	}

	public double[] solve() {
		int cols = coefficients[0].length;
		double[] xs = new double[cols - 1];
		for (int r = rank - 1; r >= 0; r--) {
			int p = pivots[r];
			double x = coefficients[r][cols - 1].doubleValue();
			
			for (int k = p + 1; k < cols - 1; k++)
				x = x - coefficients[r][k].doubleValue() * xs[k];
			xs[p] = x / coefficients[r][p].doubleValue();			
		}

		return xs;
	}

	static void main() {
		long[][] m = { // https://en.wikipedia.org/wiki/Gaussian_elimination
				{ 2, 1, -1, 8 }, { -3, -1, 2, -11 }, { -2, 1, 2, -3 } };
		var lle = new BareissElimination(m);
		IO.println(Arrays.deepToString(lle.coefficients));
		IO.println(Arrays.toString(lle.solve()));
	}
}