package com.horstmann.adventofcode;

import java.util.Arrays;

public class GaussianElimination {
	public double determinant = 1;
	public int rank;
	public double[][] coefficients;
	private int[] pivots;
	
	public GaussianElimination(double[][] m) { // TODO
		int rows = m.length;
		int cols = m[0].length;
		coefficients = new double[m.length][];
		for (int i = 0; i < rows; i++) {
			coefficients[i] = new double[cols];
			for (int j = 0; j < cols; j++)
				coefficients[i][j] = m[i][j];
		}
	    double tol = toleranceFor(coefficients);
	    int r = 0;
	    pivots = new int[rows];
	    for (int c = 0; c < cols - 1 && r < rows; c++) {

	        // Find largest abs entry in column c among rows >= r
	        int best = r;
	        for (int i = r + 1; i < rows; i++) {
	            if (Math.abs(coefficients[i][c]) > Math.abs(coefficients[best][c])) best = i;
	        }
	        if (Math.abs(coefficients[best][c]) < tol) continue;   // numerically zero column

	        if (best > r) {
		        double[] tmp = coefficients[r]; 
		        coefficients[r] = coefficients[best]; 
		        coefficients[best] = tmp;
		        determinant *= -1;
	        }
	        
	        double pivot = coefficients[r][c];
	        pivots[r] = c;
	        determinant *= pivot;

	        for (int i = r + 1; i < rows; i++) {
	            double factor = coefficients[i][c] / pivot;
	            if (factor != 0.0) {
	                for (int j = c; j < cols; j++) { // note: from c, kills the column too
	                	coefficients[i][j] -= factor * coefficients[r][j];
	                }
	            }
	            coefficients[i][c] = 0.0; // exact zero, avoid roundoff residue
	        }
	        r++;
	    }
	    rank = r;
	    if (rows != cols - 1) determinant = Double.NaN;
	}

	public double[] solve() {
		int cols = coefficients[0].length;
		double[] xs = new double[cols - 1];
		for (int r = rank - 1; r >= 0; r--) {
			int p = pivots[r];
			double x = coefficients[r][cols - 1];
			for (int k = p + 1; k < cols - 1; k++)
				x = x - coefficients[r][k] * xs[k];
			xs[p] = x / coefficients[r][p];			
		}

		return xs;
	}

	static double toleranceFor(double[][] m) {
	    double max = 0;
	    for (double[] row : m)
	        for (double v : row)
	            max = Math.max(max, Math.abs(v));
	    return max * m[0].length * Math.ulp(1.0);  // 2.220446049250313e-16; 
	}
	
	static void main() {
		double[][] m = { // https://en.wikipedia.org/wiki/Gaussian_elimination
				{ 2, 1, -1, 8 }, { -3, -1, 2, -11 }, { -2, 1, 2, -3 } };
		var lle = new GaussianElimination(m);
		IO.println(Arrays.deepToString(lle.coefficients));
		IO.println(Arrays.toString(lle.solve()));
	}
}
