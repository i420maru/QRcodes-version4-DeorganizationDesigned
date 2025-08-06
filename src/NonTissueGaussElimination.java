import java.util.Map;

public class NonTissueGaussElimination {

    private static Map<Integer, Byte> alphaMap = AlphaMapUtil.createAlphaMap();
    private static Map<Byte, Integer> inverseAlphaMap = createInverseAlphaMap(alphaMap);

    /**
     * colsで指定した列についてガウス消去を行い、対角化を狙う。
     * 
     * @param g2   k×n行列
     * @param k    行数
     * @param n    列数
     * @param cols 対角化したい列インデックス配列
     * @return 対角化後の行列
     */
    public static Integer[][] nonTissueGaussElimination(Integer[][] g2, int k, int n, int[] cols) {
        // 行列のコピーを作業用に作ってもよい
        Integer[][] matrix = new Integer[k][n];
        for (int i = 0; i < k; i++) {
            System.arraycopy(g2[i], 0, matrix[i], 0, n);
        }

        int pivotRow = 0;
        for (int col : cols) {
            // pivot探し
            int pivotIndex = findPivot(matrix, pivotRow, col, k);
            if (pivotIndex == -1) {
                // ピボット無しならこの列はスキップ
                continue;
            }

            // pivot行と現在のpivotRowを入れ替え（必要なら）
            if (pivotIndex != pivotRow) {
                swapRows(matrix, pivotRow, pivotIndex);
            }

            // pivotはmatrix[pivotRow][col]
            Integer pivotVal = matrix[pivotRow][col];

            // pivotを0（α^0=1に対応する指数0ではなく、"null"でなく"0"にしたい）
            // ここで"0"は指数0(α^0=1)を意味するが問題文によると0はすでに「α^0」を表す整数。
            // 例からすると、pivotを必ず0(整数0)にする手順が描かれている。
            // pivotValが0でなければ、行全体からpivotValを引いてpivot位置を0化する。
            // (pivotValはnullではないと想定、nullならそもそもピボットになれない)
            if (pivotVal != null && pivotVal != 0) {
                rowSubConstant(matrix[pivotRow], pivotVal);
            }

            // pivot行のpivot列は確実に0になっているはず
            // 他の行でpivot列を消す
            for (int r = 0; r < k; r++) {
                if (r == pivotRow) continue;
                Integer val = matrix[r][col];
                if (val != null) {
                    // 対象行 = 対象行 XOR {(pivot行 + val) mod255}
                    Integer[] offsetRow = addConstantToRow(matrix[pivotRow], val); 
                    matrix[r] = xorRows(matrix[r], offsetRow);
                }
            }

            pivotRow++;
            if (pivotRow == k) {
                break; // 行数分ピボットを立てたら終了
            }
        }

        return matrix;
    }

    // pivot探し：pivotRow以降でcol列にnull以外がある行を探す
    private static int findPivot(Integer[][] matrix, int startRow, int col, int k) {
        for (int i = startRow; i < k; i++) {
            if (matrix[i][col] != null) {
                return i;
            }
        }
        return -1;
    }

    // 行入れ替え
    private static void swapRows(Integer[][] matrix, int r1, int r2) {
        Integer[] temp = matrix[r1];
        matrix[r1] = matrix[r2];
        matrix[r2] = temp;
    }

    // 行に定数cを加算(mod255)、nullはそのままnull
    private static void rowAddConstant(Integer[] row, int c) {
        for (int i = 0; i < row.length; i++) {
            row[i] = addMod255(row[i], c);
        }
    }

    // 行に定数cを減算(mod255)
    private static void rowSubConstant(Integer[] row, int c) {
        for (int i = 0; i < row.length; i++) {
            row[i] = subMod255(row[i], c);
        }
    }

    // 行のコピーに定数cを加算した新たな配列を返す
    private static Integer[] addConstantToRow(Integer[] row, int c) {
        Integer[] newRow = new Integer[row.length];
        for (int i = 0; i < row.length; i++) {
            newRow[i] = addMod255(row[i], c);
        }
        return newRow;
    }

    // XOR演算：rowA = rowA XOR rowB(両方バイナリにしてxor後、整数に戻す)
    // 長さは同じ前提
    private static Integer[] xorRows(Integer[] rowA, Integer[] rowB) {
        Integer[] result = new Integer[rowA.length];
        for (int i = 0; i < rowA.length; i++) {
            result[i] = xorElements(rowA[i], rowB[i]);
        }
        return result;
    }

    // 要素同士のXOR
    // nullは0b00000000として扱う
    private static Integer xorElements(Integer a, Integer b) {
        byte ba = intToAlphaByte(a);
        byte bb = intToAlphaByte(b);
        byte bxor = (byte) (ba ^ bb);
        return alphaByteToInt(bxor);
    }

    // 加算(mod255)、nullが混じればnull
    private static Integer addMod255(Integer a, Integer b) {
        if (a == null || b == null) return null;
        int sum = (a + b) % 255;
        return sum;
    }

    // 減算(mod255)、nullが混じればnull
    private static Integer subMod255(Integer a, Integer b) {
        if (a == null || b == null) return null;
        int diff = (a - b) % 255;
        if (diff < 0) diff += 255;
        return diff;
    }

    // 整数(exponent)をバイナリ(byte)に変換
    // nullは0b00000000
    private static byte intToAlphaByte(Integer val) {
        if (val == null) {
            return 0b00000000;
        }
        Byte b = alphaMap.get(val);
        if (b == null) {
            // 万が一マップに無い場合の処理。問題文から全範囲定義と仮定しているが保険で(念のため)
            return 0b00000000;
        }
        return b;
    }

    // バイナリ(byte)を整数(exponent)に変換
    // 0b00000000はnull
    private static Integer alphaByteToInt(byte b) {
        if (b == 0b00000000) {
            return null;
        }
        // inverseAlphaMapから取得
        Integer val = inverseAlphaMap.get(b);
        return val;
    }

    // alphaMapを逆引きするマップを作る
    private static Map<Byte, Integer> createInverseAlphaMap(Map<Integer, Byte> alphaMap) {
        Map<Byte, Integer> inverseMap = new java.util.HashMap<>();
        for (Map.Entry<Integer, Byte> e : alphaMap.entrySet()) {
            inverseMap.put(e.getValue(), e.getKey());
        }
        return inverseMap;
    }
}
