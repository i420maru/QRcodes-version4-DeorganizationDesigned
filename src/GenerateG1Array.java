import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GenerateG1Array {

    // この関数はmain関数内から直接呼び出されない
    public static List<Integer> convertToAlphaPowerPolynomial(int degree) {
        // Load the Alpha Map
        Map<Integer, Byte> alphaMap = AlphaMapUtil.createAlphaMap();
        Map<Byte, Integer> reverseAlphaMap = createReverseAlphaMap(alphaMap);

        // Create a list to store results
        List<Integer> results = new ArrayList<>();

        for (int i = 0; i <= degree; i++) {
            if (i == 0) { // x^degreeの係数の指数
                // The coefficient of the highest degree term is always 0 (binary: 00000001)
                results.add(0);
            } else if (i == degree) { // x^0の係数の指数
                // The coefficient of x^0 is the sum of all numbers from 0 to degree-1
                int sum = (degree - 1) * degree / 2;
                sum %= 255; // Apply mod 255
                byte binary = alphaMap.get(sum);
                int power = reverseAlphaMap.get(binary);
                results.add(power);
            } else { // x^1 ~ x^degree-1 の係数の指数
                // Calculate the XOR result for other terms
                List<Integer> coefficients = generateCombinations(degree, i);
                byte xorResult = 0;
                for (int value : coefficients) {
                    value %= 255; // Apply mod 255
                    xorResult ^= alphaMap.get(value); // Perform XOR operation
                }
                int power = reverseAlphaMap.get(xorResult);
                results.add(power);
            }
        }

        // Keep the order as x^degree to x^0
        return results;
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

    // main関数内からここに呼び出される
    public static Integer[] generateG1Array(int n, int k) {
        int degree = n - k;
        List<Integer> coefficients = convertToAlphaPowerPolynomial(degree);

        // Create array of size n
        Integer[] g1 = new Integer[n];

        // Fill g1 with coefficients and null values in the correct order
        for (int i = 0; i < n; i++) {
            if (i < coefficients.size()) {
                g1[i] = coefficients.get(i);
            } else {
                g1[i] = null;
            }
        }
        return g1;
    }
}
