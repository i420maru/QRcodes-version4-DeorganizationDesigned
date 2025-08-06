import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConvertToAlphaPowerPolynomial {

    public static void convertToAlphaPowerPolynomial(int degree) {
        // Load the Alpha Map
        Map<Integer, Byte> alphaMap = AlphaMapUtil.createAlphaMap();
        Map<Byte, Integer> reverseAlphaMap = createReverseAlphaMap(alphaMap);

        // Create a list to store results
        List<String> results = new ArrayList<>();

        for (int i = degree; i >= 0; i--) {
            if (i == degree) {
                // The coefficient of the highest degree term is always 0 (binary: 00000000)
                results.add("x^" + i + "の係数：0");
            } else if (i == 0) {
                // The coefficient of x^0 is the sum of all numbers from 0 to degree-1
                int sum = (degree - 1) * degree / 2;
                sum %= 255; // Apply mod 255
                byte binary = alphaMap.get(sum);
                int power = reverseAlphaMap.get(binary);
                results.add("x^" + i + "の係数：" + power);
            } else {
                // Calculate the XOR result for other terms
                List<Integer> coefficients = generateCombinations(degree, i);
                byte xorResult = 0;
                for (int value : coefficients) {
                    value %= 255; // Apply mod 255
                    xorResult ^= alphaMap.get(value); // Perform XOR operation
                }
                int power = reverseAlphaMap.get(xorResult);
                results.add("x^" + (degree-i) + "の係数：" + power);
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

    private static Map<Byte, Integer> createReverseAlphaMap(Map<Integer, Byte> alphaMap) {
        Map<Byte, Integer> reverseAlphaMap = new java.util.HashMap<>();
        for (Map.Entry<Integer, Byte> entry : alphaMap.entrySet()) {
            reverseAlphaMap.put(entry.getValue(), entry.getKey());
        }
        return reverseAlphaMap;
    }
}
