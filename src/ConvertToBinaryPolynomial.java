import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConvertToBinaryPolynomial {

    public static void convertToBinaryPolynomial(int degree) {
        // Load the Alpha Map
        Map<Integer, Byte> alphaMap = AlphaMapUtil.createAlphaMap();

        // Create a list to store results
        List<String> results = new ArrayList<>();

        for (int i = degree; i >= 0; i--) {
            if (i == degree) {
                // The coefficient of the highest degree term is always 1
                results.add("x^" + i + "の係数：00000001");
            } else if (i == 0) {
                // The coefficient of x^0 is the sum of all numbers from 0 to degree-1
                int sum = (degree - 1) * degree / 2;
                sum %= 255; // Apply mod 255
                byte binary = alphaMap.get(sum);
                results.add("x^" + i + "の係数：" + String.format("%08d", Integer.parseInt(Integer.toBinaryString(binary & 0xFF))) + "");
            } else {
                // Calculate the coefficients for other terms
                List<Integer> coefficients = generateCombinations(degree, i);
                StringBuilder sb = new StringBuilder();
                sb.append("x^" + (degree-i) + "の係数：");
                for (int j = 0; j < coefficients.size(); j++) {
                    if (j > 0) {
                        sb.append(" xor ");
                    }
                    int value = coefficients.get(j) % 255;
                    byte binary = alphaMap.get(value);
                    sb.append("" + String.format("%08d", Integer.parseInt(Integer.toBinaryString(binary & 0xFF))) + "");
                }
                results.add(sb.toString());
            }
        }

        // Adjust order of results for coefficients from x^(degree-1) to x^1
        List<String> reorderedResults = new ArrayList<>();
        reorderedResults.add(results.get(0)); // x^degree remains the same
        for (int i = results.size() - 2; i >= 1; i--) {
            reorderedResults.add(results.get(i));
        }
        reorderedResults.add(results.get(results.size() - 1)); // x^0 remains the same

        // Print reordered results
        for (String result : reorderedResults) {
            System.out.println(result);
        }
    }

    private static List<Integer> generateCombinations(int n, int k) {
        List<Integer> result = new ArrayList<>();
        generateCombinationsHelper(n, k, 0, 0, result);
        return result;
    }

    private static void generateCombinationsHelper(int n, int k, int start, int currentSum, List<Integer> result) {
        if (k == 0) {
            result.add(currentSum);
            return;
        }

        for (int i = start; i < n; i++) {
            generateCombinationsHelper(n, k - 1, i + 1, currentSum + i, result);
        }
    }
}
