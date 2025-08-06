// このMatrixConverterクラスはalphaMapが関わる処理を行っている。

import java.util.Map;

public class MatrixConverter {
    // バイナリ行列u_blocked をべき表現に変換する（行列u_blocked -> U）(Byte型からInteger型へ変換する)メソッド
    public static Integer[][] convertToAlphaExponent(Byte[][] u_blocked, Map<Integer, Byte> alphaMap, int block, int k) {
        Integer[][] U = new Integer[block][k];
        for (int b = 0; b < block; b++) {
            for (int j = 0; j < k; j++) {
                Integer keyForU = null;
                for (Map.Entry<Integer, Byte> entry : alphaMap.entrySet()) {
                    if (entry.getValue().equals(u_blocked[b][j])) {
                        keyForU = entry.getKey();
                        break;
                    }
                }
                U[b][j] = keyForU;
                System.out.println("U[" + b + "][" + j + "] = " + U[b][j]);
            }
        }
        return U;
    }

    // Vaを8ビットのバイナリデータで表すメソッド
    public static Byte[][][] convertToBinaryData(Integer[][][] Va, Map<Integer, Byte> alphaMap, int block, int n, int k) {
        Byte[][][] Vb = new Byte[block][n][k];
        for (int b = 0; b < block; b++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < k; j++) {
                    Integer value = Va[b][i][j];
                    Vb[b][i][j] = alphaMap.get(value);
                }
            }
        }
        return Vb;
    }
}
