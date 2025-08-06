import java.util.Arrays;

public class GenerateG2Array {

    public static Integer[][] generateG2Array(Integer[] g1, int k, int n) {
        
        // Create a 2D array for g2 with k rows and n columns
        Integer[][] g2 = new Integer[k][n];

        // Copy g1 into the first row of g2
        System.arraycopy(g1, 0, g2[0], 0, n);

        // Fill the rest of g2 by cyclically shifting rows to the right
        for (int i = 1; i < k; i++) {
            for (int j = 0; j < n; j++) {
                g2[i][j] = g2[i - 1][(j - 1 + n) % n]; // Shift each element to the right
            }
        }

        return g2;
    }
}
