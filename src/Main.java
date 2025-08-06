import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

//Mainクラス
public class Main {

        // mainメソッド
        public static void main(String[] args) {

                // αのべき表現とバイナリ表現の対応表を取得
                Map<Integer, Byte> alphaMap = AlphaMapUtil.createAlphaMap();
                Scanner scanner = new Scanner(System.in);

                // 変数の定義
                int n = 0, k = 0, t = 0, block = 0, degree = 0;
                Byte level;
                int modelNumber;
                String errorLevel;

                System.out.print("型番を入力してください:");
                modelNumber = scanner.nextInt();
                if (modelNumber != 4) {
                        System.exit(0);
                }

                System.out.print("誤り訂正レベルを入力してください（L, M, Q, H のどれかを入力）：");
                errorLevel = scanner.next();

                // 誤り訂正レベルの決定（ここではnやkなどの変数だけを決めておく）
                switch (errorLevel) {
                        case "L":
                                level = (byte) 0b01;
                                n = 100;
                                k = 80;
                                t = 10;
                                block = 1;
                                break;

                        case "M":
                                level = (byte) 0b00;
                                n = 50;
                                k = 32;
                                t = 9;
                                block = 2;
                                break;

                        case "Q":
                                level = (byte) 0b11;
                                n = 50;
                                k = 24;
                                t = 13;
                                block = 2;
                                break;

                        case "H":
                                level = (byte) 0b10;
                                n = 25;
                                k = 9;
                                t = 8;
                                block = 4;
                                break;

                        default:
                                System.out.println("無効な誤り訂正レベルが入力されました。");
                                return;
                }
                degree = n - k;

                // マスクの種類の要求
                Byte maskNumber;
                System.out.print("マスクの種類を入力してください：");
                maskNumber = Byte.parseByte(scanner.next());

                // データ部分・誤り訂正部分の算出
                // 英数字文字の入力
                System.out.print("英数字文字を入力してください：");
                String inputString = scanner.next(); // inputStringは変数名、next()は関数名
                System.out.println("入力された文字：" + inputString);

                // 先頭のモード指示子を0100とする
                byte val0 = 0b00000100;

                // 文字数指示子を追加
                int charCount = inputString.length();
                // ↑ 入力した文字列の長さを表す値を charCountに代入
                String charCountBinary = String.format("%8s", Integer.toBinaryString(charCount)).replace(' ',
                                '0');
                // ↑ charCountを8ビットの2進数に変換し、その値をcharCountBinaryに代入
                System.out.println("文字数を8ビットで表現: " + charCountBinary);

                // 行列uの生成
                Byte[] u = new Byte[k * block];
                // 1. u[0]の算出
                byte val1 = (byte) (val0 << 4); // 先頭指示子を４回左シフトした値をval1とする
                byte val2 = (byte) (charCount >> 4); // charCountBinaryを４回右シフトした値をval2とする
                u[0] = (byte) (val1 ^ val2);
                System.out.println("u[0] = " + String.format("%8s", Integer.toBinaryString(u[0] & 0xFF))
                                .replace(' ', '0'));

                // 2. u[1]の算出
                val1 = (byte) (charCount << 4); // charCountBinaryを４回左シフトした値をval1とする
                val2 = (byte) (inputString.charAt(0) >> 4); // 1文字目のバイナリデータを４回右シフトした値をval2とする
                u[1] = (byte) (val1 ^ val2);
                System.out.println("u[1] = " + String.format("%8s", Integer.toBinaryString(u[1] & 0xFF))
                                .replace(' ', '0'));

                // 3. u[2]の算出
                if (charCount > 1) {
                        // ↑ 文字列の長さが１より大きいかを確認している
                        val1 = (byte) (inputString.charAt(0) << 4);
                        val2 = (byte) (inputString.charAt(1) >> 4);
                        u[2] = (byte) (val1 ^ val2);
                        System.out.println("u[2] = "
                                        + String.format("%8s", Integer.toBinaryString(u[2] & 0xFF))
                                                        .replace(' ', '0'));
                }

                // 4. u[3] ~ u[charCount] の算出
                for (int i = 3; i <= charCount; i++) {
                        val1 = (byte) (inputString.charAt(i - 2) << 4); // (i-1)文字目を左に4ビットシフト
                        val2 = (byte) (inputString.charAt(i - 1) >> 4); // i文字目を右に4ビットシフト
                        u[i] = (byte) (val1 ^ val2);
                        System.out.println("u[" + i + "] = "
                                        + String.format("%8s", Integer.toBinaryString(u[i] & 0xFF))
                                                        .replace(' ', '0'));
                }

                // 5. u[charCount + 1] の算出
                val1 = (byte) (inputString.charAt(charCount - 1) << 4); // charCount文字目を左に4ビットシフト
                val2 = 0b00000000; // 終端パターン
                u[charCount + 1] = (byte) (val1 ^ val2);
                System.out.println("u[" + (charCount + 1) + "] = " + String
                                .format("%8s", Integer.toBinaryString(u[charCount + 1] & 0xFF))
                                .replace(' ', '0'));

                // 6. u[chatCount + 2] ~ u[k*block-1] の算出
                int filler = charCount + 2;
                while (true) {
                        if (filler < k * block) {
                                u[filler] = (byte) (0b10010101); // 埋め草コード語11101100
                                System.out.println("u[" + filler + "] = " + String
                                                .format("%8s", Integer.toBinaryString(u[filler] & 0xFF))
                                                .replace(' ', '0'));
                                filler++;
                        }
                        if (filler < k * block) {
                                u[filler] = (byte) (0b00111101); // 埋め草コード語00010001
                                System.out.println("u[" + filler + "] = " + String
                                                .format("%8s", Integer.toBinaryString(u[filler] & 0xFF))
                                                .replace(' ', '0'));
                                filler++;
                        } else {
                                break;
                        }
                }

                // uをu1, u2, ..., u_blockedに分割
                Byte[][] u_blocked = new Byte[block][k];
                for (int b = 0; b < block; b++) {
                        for (int j = 0; j < k; j++) {
                                u_blocked[b][j] = u[j + k * b];
                                System.out.println("u_blocked[" + b + "][" + j + "] = " + String
                                                .format("%8s", Integer.toBinaryString(u_blocked[b][j] & 0xFF))
                                                .replace(' ', '0'));
                        }
                }

                // バイナリ行列u_blocked をべき表現に変換（行列u_blocked -> U）(Byte型からInteger型へ変換)
                Integer[][] U = new Integer[block][k];
                System.out.println("αのべき表現");
                // Uに、MatrixConverterクラス内のconvertToAlphaExponentメソッドで処理した値を代入する。
                U = MatrixConverter.convertToAlphaExponent(u_blocked, alphaMap, block, k);
                System.out.println();

                // ★やはり、埋め草コード語の位置が決定して初めて非組織RS符号生成に取り掛かることができる。
                // 0, Gを定義
                Integer[][] G = new Integer[k][n];

                // テスト用
                // n = 5;
                // k = 3;
                // degree = n - k;

                // 1, g(x) = (x-1)*(x-α^1)*(x-α^2)*...*(x-α^degree)を表記
                StringBuilder polynomialG = new StringBuilder("g(x) = "); // StringBuilderクラス
                polynomialG.append("(x-1)"); // 最初の項 (x-1)
                IntStream.range(1, degree).forEach(i -> {
                        polynomialG.append(" * (x-α^").append(i).append(")");
                });
                System.out.println(polynomialG);

                // 因数分解された形のg(x)を展開。x^degree ~ x^0の係数を「α^〇」の〇だけで示す。
                // ExpandPolynomial.expandPolynomial(degree);

                // mod255を適用
                CoefficientPolynomialMod255.coefficientPolynomialMod255(degree);

                // ()の中身をバイナリ表現に変換
                // ConvertToBinaryPolynomial.convertToBinaryPolynomial(degree);

                // xor同士をxor演算
                XorOperationPolynomial.xorOperationPolynomial(degree);
                System.out.println();

                // xor演算結果を再びべき表現に直す。
                ConvertToAlphaPowerPolynomial.convertToAlphaPowerPolynomial(degree);
                System.out.println();

                // 結果を並べて１次元配列g1を作成(残りはnullで埋める)
                Integer[] g1 = GenerateG1Array.generateG1Array(n, k);
                // Integer[] g1 = new Integer[n]; がなぜいらないの？
                // ：GenerateG1ArrayクラスのgenerateG1Array関数内で定義しているから。
                System.out.print("g1 = {");
                for (int i = 0; i < g1.length; i++) {
                        if (i > 0) {
                                System.out.print(", ");
                        }
                        System.out.print(g1[i]);
                }
                System.out.println("}");

                // g1を巡回させて２次元配列を作り、それをg2とする
                Integer[][] g2 = GenerateG2Array.generateG2Array(g1, k, n);
                System.out.println("Transformed Matrix (g2):");
                printMatrix(g2);

                // 対角化する列を指定
                int[] cols = new int[k];
                // 0～charCount+1 をまず格納
                for (int i = 0; i <= charCount + 1; i++) {
                        cols[i] = i;
                }

                // 対角化する列を指定
                // ここでは格納する文字列を https://www.ehime-u.ac.jp/ としたと想定して、手動で列を指定している
                // 対角化する列の指定は文字列の長さによって自動で行うのが理想
                cols[28] = 30;
                cols[29] = 31;
                cols[30] = 32;
                cols[31] = 33;
                cols[32] = 34;
                cols[33] = 35;

                cols[34] = 38;
                cols[35] = 39;
                cols[36] = 40;
                cols[37] = 41;
                cols[38] = 42;
                cols[39] = 43;

                cols[40] = 46;
                cols[41] = 47;
                cols[42] = 48;
                cols[43] = 49;
                cols[44] = 50;
                cols[45] = 51;

                cols[46] = 54;
                cols[47] = 55;
                cols[48] = 56;
                cols[49] = 57;
                cols[50] = 58;
                cols[51] = 59;

                cols[52] = 62;
                cols[53] = 63;
                cols[54] = 64;
                cols[55] = 65;
                cols[56] = 66;
                cols[57] = 67;

                cols[58] = 69;
                cols[59] = 70;
                cols[60] = 71;
                cols[61] = 72;
                cols[62] = 73;
                cols[63] = 74;
                cols[64] = 75;

                cols[65] = 78;
                cols[66] = 79;
                cols[67] = 80;
                cols[68] = 81;
                cols[69] = 82;
                cols[70] = 83;
                cols[71] = 84;

                cols[72] = 85;
                cols[73] = 86;
                cols[74] = 87;
                cols[75] = 88;
                cols[76] = 89;
                cols[77] = 90;
                cols[78] = 91;
                cols[79] = 92;

                // g2に非組織用ガウス消去法を適用した２次元配列g3を作る。
                Integer[][] g3 = NonTissueGaussElimination.nonTissueGaussElimination(g2, k, n, cols);
                System.out.println("Transformed Matrix (g3):");
                printMatrix(g3);

                // Gに値を格納
                G = g3;

                // 行列U と 行列G の計算
                // １．乗数同士を加算した三次元配列Vの計算
                Integer[][][] V = new Integer[block][n][k];
                // 計算処理
                for (int b = 0; b < block; b++) {
                        for (int i = 0; i < n; i++) { // 列
                                for (int j = 0; j < k; j++) { // 行
                                        if (U[b][j] == null || G[j][i] == null) { // 1つでもnullがあれば...
                                                V[b][i][j] = null; // 結果はnull
                                        } else { // nullがなければ...
                                                V[b][i][j] = U[b][j] + G[j][i]; // 計算（加算）
                                        }
                                }
                        }
                }
                // Vの表示
                /*
                 * for (int b = 0; b < block; b++) {
                 * for (int i = 0; i < n; i++) {
                 * for (int j = 0; j < k; j++) {
                 * System.out.print("V[" + b + "][" + i + "][" + j + "] = " + V[b][i][j] + " ");
                 * System.out.println();
                 * }
                 * }
                 * System.out.println();
                 * }
                 */

                // ２．Vにmod255を適用したVaを生成
                Integer[][][] Va = new Integer[block][n][k];
                // Vaの計算処理 (mod 255)
                for (int b = 0; b < block; b++) {
                        for (int i = 0; i < n; i++) {
                                for (int j = 0; j < k; j++) {
                                        if (V[b][i][j] == null) { // Vがnullなら
                                                Va[b][i][j] = null; // Vaもnull
                                        } else { // Vが0~254なら
                                                Va[b][i][j] = V[b][i][j] % 255; // Vにmod 255を適用
                                        }
                                }
                        }
                }
                // Vaの表示
                /*
                 * for (int b = 0; b < block; b++) {
                 * for (int i = 0; i < n; i++) {
                 * for (int j = 0; j < k; j++) {
                 * System.out.print("Va[" + b + "][" + i + "][" + j + "] = " + Va[b][i][j] +
                 * " ");
                 * System.out.println();
                 * }
                 * System.out.println();
                 * }
                 * }
                 */

                // ３．Vaを８ビットのバイナリデータで表したVbを生成
                Byte[][][] Vb = new Byte[block][n][k];
                // Vaを8ビットバイナリデータに変換しその値をVbとする。
                Vb = MatrixConverter.convertToBinaryData(Va, alphaMap, block, n, k); // Vbに、MatrixConverterクラス内のconverterToBinaryDataメソッドで処理した値を代入する。
                // Vbの表示
                /*
                 * for (int b = 0; b < block; b++) {
                 * for (int i = 0; i < n; i++) {
                 * for (int j = 0; j < k; j++) {
                 * System.out.print("Vb[" + b + "][" + i + "][" + j + "] = "
                 * + String.format("%8s",
                 * Integer.toBinaryString(Vb[b][i][j] & 0xFF))
                 * .replace(' ', '0')
                 * + " ");
                 * System.out.println();
                 * }
                 * System.out.println();
                 * }
                 * }
                 */

                // ４．Vbを二次元配列vに変換
                Byte[][] v = new Byte[block][n];
                // XOR演算処理
                for (int b = 0; b < block; b++) {
                        for (int i = 0; i < n; i++) {
                                byte xorResult = 0; // XORの初期値
                                for (int j = 0; j < k; j++) {
                                        xorResult ^= Vb[b][i][j]; // Vbの2次元目が同じもの同士をXOR
                                }
                                v[b][i] = xorResult; // 計算結果をvに保存
                        }
                }
                // vの表示
                /*
                 * for (int b = 0; b < block; b++) {
                 * for (int i = 0; i < n; i++) {
                 * System.out.println("v[" + b + "][" + i + "] = "
                 * + String.format("%8s", Integer.toBinaryString(v[b][i] & 0xFF))
                 * .replace(' ', '0'));
                 * }
                 * }
                 */
                System.out.println();

                // 5. vをDとEに分ける
                Byte[][] D = new Byte[block][k];
                Byte[][] E = new Byte[block][n - k];
                for (int b = 0; b < block; b++) {
                        for (int i = 0; i < k; i++) {
                                D[b][i] = v[b][i];

                        }
                        for (int i = k; i < n; i++) {
                                E[b][i - k] = v[b][i];
                        }
                }
                // 適切な順番に並べて表示
                /*
                 * for (int i = 0; i < k; i++) {
                 * for (int b = 0; b < block; b++) {
                 * System.out.println("D[" + b + "][" + i + "] = "
                 * + String.format("%8s", Integer.toBinaryString(D[b][i] & 0xFF))
                 * .replace(' ', '0'));
                 * }
                 * }
                 * for (int i = 0; i < n - k; i++) {
                 * for (int b = 0; b < block; b++) {
                 * System.out.println("E[" + b + "][" + i + "] = "
                 * + String.format("%8s", Integer.toBinaryString(E[b][i] & 0xFF))
                 * .replace(' ', '0'));
                 * }
                 * }
                 */

                // ６. 最後の調整バイトを追加
                Byte[][] adjustment = new Byte[1][101 - n];
                adjustment[0][0] = (byte) 0b0000000;
                /*
                 * System.out.println("adjustment[0][" + 0 + "] = "
                 * + String.format("%7s", Integer.toBinaryString(adjustment[0][0] & 0x7F))
                 * .replace(' ', '0'));
                 */
                System.out.println();

                // 情報コード・誤り訂正コードの完成

                // 形式情報の作成
                // １．誤り訂正レベル指示子とマスクパターンをつなげる
                byte fiveBit = (byte) ((level << 3) | maskNumber);
                System.out.println(
                                String.format("%5s", Integer.toBinaryString(fiveBit & 0x1F)).replace(' ', '0'));

                // ２．多項式表現に変換（受信語多項式の生成）
                StringBuilder polynomial = new StringBuilder();
                // fiveBitを逆順に処理して多項式を作成
                for (int i = 0; i < 5; i++) {
                        // それぞれのビットが1であるか確認
                        if (((fiveBit >> (4 - i)) & 1) == 1) {
                                if (polynomial.length() > 0) {
                                        polynomial.append(" + ");
                                }
                                int exponent = 4 - i;
                                if (exponent == 0) {
                                        polynomial.append("1");
                                } else if (exponent == 1) {
                                        polynomial.append("x");
                                } else {
                                        polynomial.append("x^").append(exponent);
                                }
                        }
                }
                System.out.println("受信語多項式" + polynomial.toString());

                // ３．受信語多項式にx^10を掛けた結果の表示
                List<Integer> polynomialWithX10 = new ArrayList<>();
                for (int i = 0; i < 5; i++) {
                        if (((fiveBit >> (4 - i)) & 1) == 1) {
                                int exponent = (4 - i) + 10; // 10を追加して指数をシフト
                                polynomialWithX10.add(exponent);
                        }
                }
                System.out.println("x^10 を掛けた受信語多項式の指数: " + polynomialWithX10);

                // ４．求めた多項式を x^10 + x^8 + x^5 + x^4 + x^2 + x + 1 で割った余りの表示
                int[] divisor = { 10, 8, 5, 4, 2, 1, 0 }; // 割る多項式: x^10 + x^8 + x^5 + x^4 + x^2 + x + 1
                List<Integer> remainder = polynomialDivision(polynomialWithX10, divisor); // 多項式除算を行う
                System.out.println("G(x)で割った余りの指数: " + remainder);
                /* printPolynomial(remainder); // 多項式を表示 */

                // ５. polynomialWithX10 と remainder を連結させ送信語多項式を生成
                List<Integer> sententialPolynomial = new ArrayList<>(polynomialWithX10);
                sententialPolynomial.addAll(remainder); // remainder を追加
                System.out.println("送信語多項式の指数: " + sententialPolynomial);

                // ６.送信語多項式から15ビットの送信語ベクトルを作る
                String sententialVector = createBinaryData(sententialPolynomial, 15);
                System.out.println("送信語ベクトル" + sententialVector);

                // ７. 送信語ベクトルにマスク101010000010010を施し形式情報を作成する
                String xorTargetMask = "101010000010010";
                String formalInformation = xorBinaryStrings(sententialVector, xorTargetMask);
                System.out.println("形式情報:" + formalInformation);
                // 形式情報の完成

                // QRコード化
                // １. 情報コード＋誤り訂正コードの格納
                int size = 17 + 4 * modelNumber;
                int scale = 12; // 拡大スケール
                BufferedImage image = new BufferedImage(size * scale, size * scale, BufferedImage.TYPE_INT_RGB);

                // Graphics2Dオブジェクトを取得
                Graphics2D g2d = image.createGraphics();
                // 背景を白に塗りつぶす
                g2d.setColor(Color.WHITE);
                // リソースを解放
                g2d.dispose();

                // 各ビットの位置を定義（連続した配列）
                int[][] positions = {
                                // 1バイト目
                                { 32, 32 }, { 32, 31 }, { 31, 32 }, { 31, 31 }, { 30, 32 }, { 30, 31 }, { 29, 32 },
                                { 29, 31 },
                                // 2バイト目
                                { 28, 32 }, { 28, 31 }, { 27, 32 }, { 27, 31 }, { 26, 32 }, { 26, 31 }, { 25, 32 },
                                { 25, 31 },
                                // 3バイト目
                                { 24, 32 }, { 24, 31 }, { 23, 32 }, { 23, 31 }, { 22, 32 }, { 22, 31 }, { 21, 32 },
                                { 21, 31 },
                                // 4バイト目
                                { 20, 32 }, { 20, 31 }, { 19, 32 }, { 19, 31 }, { 18, 32 }, { 18, 31 }, { 17, 32 },
                                { 17, 31 },
                                // 5バイト目
                                { 16, 32 }, { 16, 31 }, { 15, 32 }, { 15, 31 }, { 14, 32 }, { 14, 31 }, { 13, 32 },
                                { 13, 31 },
                                // 6
                                { 12, 32 }, { 12, 31 }, { 11, 32 }, { 11, 31 }, { 10, 32 }, { 10, 31 }, { 9, 32 },
                                { 9, 31 },
                                // 7
                                { 9, 30 }, { 9, 29 }, { 10, 30 }, { 10, 29 }, { 11, 30 }, { 11, 29 }, { 12, 30 },
                                { 12, 29 },
                                // 8
                                { 13, 30 }, { 13, 29 }, { 14, 30 }, { 14, 29 }, { 15, 30 }, { 15, 29 }, { 16, 30 },
                                { 16, 29 },
                                // 9
                                { 17, 30 }, { 17, 29 }, { 18, 30 }, { 18, 29 }, { 19, 30 }, { 19, 29 }, { 20, 30 },
                                { 20, 29 },
                                // 10
                                { 21, 30 }, { 21, 29 }, { 22, 30 }, { 22, 29 }, { 23, 30 }, { 23, 29 }, { 24, 30 },
                                { 24, 29 },
                                // 11
                                { 25, 30 }, { 25, 29 }, { 26, 30 }, { 26, 29 }, { 27, 30 }, { 27, 29 }, { 28, 30 },
                                { 28, 29 },
                                // 12
                                { 29, 30 }, { 29, 29 }, { 30, 30 }, { 30, 29 }, { 31, 30 }, { 31, 29 }, { 32, 30 },
                                { 32, 29 },
                                // 13
                                { 32, 28 }, { 32, 27 }, { 31, 28 }, { 31, 27 }, { 30, 28 }, { 30, 27 }, { 29, 28 },
                                { 29, 27 },
                                // 14
                                { 23, 28 }, { 23, 27 }, { 22, 28 }, { 22, 27 }, { 21, 28 }, { 21, 27 }, { 20, 28 },
                                { 20, 27 },
                                // 15
                                { 19, 28 }, { 19, 27 }, { 18, 28 }, { 18, 27 }, { 17, 28 }, { 17, 27 }, { 16, 28 },
                                { 16, 27 },
                                // 16
                                { 15, 28 }, { 15, 27 }, { 14, 28 }, { 14, 27 }, { 13, 28 }, { 13, 27 }, { 12, 28 },
                                { 12, 27 },
                                // 17
                                { 11, 28 }, { 11, 27 }, { 10, 28 }, { 10, 27 }, { 9, 28 }, { 9, 27 }, { 9, 26 },
                                { 9, 25 },
                                // 18
                                { 10, 26 }, { 10, 25 }, { 11, 26 }, { 11, 25 }, { 12, 26 }, { 12, 25 }, { 13, 26 },
                                { 13, 25 },
                                // 19
                                { 14, 26 }, { 14, 25 }, { 15, 26 }, { 15, 25 }, { 16, 26 }, { 16, 25 }, { 17, 26 },
                                { 17, 25 },
                                // 20
                                { 18, 26 }, { 18, 25 }, { 19, 26 }, { 19, 25 }, { 20, 26 }, { 20, 25 }, { 21, 26 },
                                { 21, 25 },
                                // 21
                                { 22, 26 }, { 22, 25 }, { 23, 26 }, { 23, 25 }, { 29, 26 }, { 29, 25 }, { 30, 26 },
                                { 30, 25 },
                                // 22
                                { 31, 26 }, { 31, 25 }, { 32, 26 }, { 32, 25 }, { 32, 24 }, { 32, 23 }, { 31, 24 },
                                { 31, 23 },
                                // 23
                                { 30, 24 }, { 30, 23 }, { 29, 24 }, { 29, 23 }, { 28, 23 }, { 27, 23 }, { 26, 23 },
                                { 25, 23 },
                                // 24
                                { 24, 23 }, { 23, 24 }, { 23, 23 }, { 22, 24 }, { 22, 23 }, { 21, 24 }, { 21, 23 },
                                { 20, 24 },
                                // 25
                                { 20, 23 }, { 19, 24 }, { 19, 23 }, { 18, 24 }, { 18, 23 }, { 17, 24 }, { 17, 23 },
                                { 16, 24 },
                                // 26
                                { 16, 23 }, { 15, 24 }, { 15, 23 }, { 14, 24 }, { 14, 23 }, { 13, 24 }, { 13, 23 },
                                { 12, 24 },
                                // 27
                                { 12, 23 }, { 11, 24 }, { 11, 23 }, { 10, 24 }, { 10, 23 }, { 9, 24 }, { 9, 23 },
                                { 8, 24 },
                                // 28
                                { 8, 23 }, { 7, 24 }, { 7, 23 }, { 5, 24 }, { 5, 23 }, { 4, 24 }, { 4, 23 }, { 3, 24 },
                                // 29
                                { 3, 23 }, { 2, 24 }, { 2, 23 }, { 1, 24 }, { 1, 23 }, { 0, 24 }, { 0, 23 }, { 0, 22 },
                                // 30
                                { 0, 21 }, { 1, 22 }, { 1, 21 }, { 2, 22 }, { 2, 21 }, { 3, 22 }, { 3, 21 }, { 4, 22 },
                                // 31
                                { 4, 21 }, { 5, 22 }, { 5, 21 }, { 7, 22 }, { 7, 21 }, { 8, 22 }, { 8, 21 }, { 9, 22 },
                                // 32
                                { 9, 21 }, { 10, 22 }, { 10, 21 }, { 11, 22 }, { 11, 21 }, { 12, 22 }, { 12, 21 },
                                { 13, 22 },
                                // 33
                                { 13, 21 }, { 14, 22 }, { 14, 21 }, { 15, 22 }, { 15, 21 }, { 16, 22 }, { 16, 21 },
                                { 17, 22 },
                                // 34
                                { 17, 21 }, { 18, 22 }, { 18, 21 }, { 19, 22 }, { 19, 21 }, { 20, 22 }, { 20, 21 },
                                { 21, 22 },
                                // 35
                                { 21, 21 }, { 22, 22 }, { 22, 21 }, { 23, 22 }, { 23, 21 }, { 24, 22 }, { 24, 21 },
                                { 25, 22 },
                                // 36
                                { 25, 21 }, { 26, 22 }, { 26, 21 }, { 27, 22 }, { 27, 21 }, { 28, 22 }, { 28, 21 },
                                { 29, 22 },
                                // 37
                                { 29, 21 }, { 30, 22 }, { 30, 21 }, { 31, 22 }, { 31, 21 }, { 32, 22 }, { 32, 21 },
                                { 32, 20 },
                                // 38
                                { 32, 19 }, { 31, 20 }, { 31, 19 }, { 30, 20 }, { 30, 19 }, { 29, 20 }, { 29, 19 },
                                { 28, 20 },
                                // 39
                                { 28, 19 }, { 27, 20 }, { 27, 19 }, { 26, 20 }, { 26, 19 }, { 25, 20 }, { 25, 19 },
                                { 24, 20 },
                                // 40
                                { 24, 19 }, { 23, 20 }, { 23, 19 }, { 22, 20 }, { 22, 19 }, { 21, 20 }, { 21, 19 },
                                { 20, 20 },
                                // 41
                                { 20, 19 }, { 19, 20 }, { 19, 19 }, { 18, 20 }, { 18, 19 }, { 17, 20 }, { 17, 19 },
                                { 16, 20 },
                                // 42
                                { 16, 19 }, { 15, 20 }, { 15, 19 }, { 14, 20 }, { 14, 19 }, { 13, 20 }, { 13, 19 },
                                { 12, 20 },
                                // 43
                                { 12, 19 }, { 11, 20 }, { 11, 19 }, { 10, 20 }, { 10, 19 }, { 9, 20 }, { 9, 19 },
                                { 8, 20 },
                                // 44
                                { 8, 19 }, { 7, 20 }, { 7, 19 }, { 5, 20 }, { 5, 19 }, { 4, 20 }, { 4, 19 }, { 3, 20 },
                                // 45
                                { 3, 19 }, { 2, 20 }, { 2, 19 }, { 1, 20 }, { 1, 19 }, { 0, 20 }, { 0, 19 }, { 0, 18 },
                                // 46
                                { 0, 17 }, { 1, 18 }, { 1, 17 }, { 2, 18 }, { 2, 17 }, { 3, 18 }, { 3, 17 }, { 4, 18 },
                                // 47
                                { 4, 17 }, { 5, 18 }, { 5, 17 }, { 7, 18 }, { 7, 17 }, { 8, 18 }, { 8, 17 }, { 9, 18 },
                                // 48
                                { 9, 17 }, { 10, 18 }, { 10, 17 }, { 11, 18 }, { 11, 17 }, { 12, 18 }, { 12, 17 },
                                { 13, 18 },
                                // 49
                                { 13, 17 }, { 14, 18 }, { 14, 17 }, { 15, 18 }, { 15, 17 }, { 16, 18 }, { 16, 17 },
                                { 17, 18 },
                                // 50
                                { 17, 17 }, { 18, 18 }, { 18, 17 }, { 19, 18 }, { 19, 17 }, { 20, 18 }, { 20, 17 },
                                { 21, 18 },
                                // 51
                                { 21, 17 }, { 22, 18 }, { 22, 17 }, { 23, 18 }, { 23, 17 }, { 24, 18 }, { 24, 17 },
                                { 25, 18 },
                                // 52
                                { 25, 17 }, { 26, 18 }, { 26, 17 }, { 27, 18 }, { 27, 17 }, { 28, 18 }, { 28, 17 },
                                { 29, 18 },
                                // 53
                                { 29, 17 }, { 30, 18 }, { 30, 17 }, { 31, 18 }, { 31, 17 }, { 32, 18 }, { 32, 17 },
                                { 32, 16 },
                                // 54
                                { 32, 15 }, { 31, 16 }, { 31, 15 }, { 30, 16 }, { 30, 15 }, { 29, 16 }, { 29, 15 },
                                { 28, 16 },
                                // 55
                                { 28, 15 }, { 27, 16 }, { 27, 15 }, { 26, 16 }, { 26, 15 }, { 25, 16 }, { 25, 15 },
                                { 24, 16 },
                                // 56
                                { 24, 15 }, { 23, 16 }, { 23, 15 }, { 22, 16 }, { 22, 15 }, { 21, 16 }, { 21, 15 },
                                { 20, 16 },
                                // 57
                                { 20, 15 }, { 19, 16 }, { 19, 15 }, { 18, 16 }, { 18, 15 }, { 17, 16 }, { 17, 15 },
                                { 16, 16 },
                                // 58
                                { 16, 15 }, { 15, 16 }, { 15, 15 }, { 14, 16 }, { 14, 15 }, { 13, 16 }, { 13, 15 },
                                { 12, 16 },
                                // 59
                                { 12, 15 }, { 11, 16 }, { 11, 15 }, { 10, 16 }, { 10, 15 }, { 9, 16 }, { 9, 15 },
                                { 8, 16 },
                                // 60
                                { 8, 15 }, { 7, 16 }, { 7, 15 }, { 5, 16 }, { 5, 15 }, { 4, 16 }, { 4, 15 }, { 3, 16 },
                                // 61
                                { 3, 15 }, { 2, 16 }, { 2, 15 }, { 1, 16 }, { 1, 15 }, { 0, 16 }, { 0, 15 }, { 0, 14 },
                                // 62
                                { 0, 13 }, { 1, 14 }, { 1, 13 }, { 2, 14 }, { 2, 13 }, { 3, 14 }, { 3, 13 }, { 4, 14 },
                                // 63
                                { 4, 13 }, { 5, 14 }, { 5, 13 }, { 7, 14 }, { 7, 13 }, { 8, 14 }, { 8, 13 }, { 9, 14 },
                                // 64
                                { 9, 13 }, { 10, 14 }, { 10, 13 }, { 11, 14 }, { 11, 13 }, { 12, 14 }, { 12, 13 },
                                { 13, 14 },
                                // 65
                                { 13, 13 }, { 14, 14 }, { 14, 13 }, { 15, 14 }, { 15, 13 }, { 16, 14 }, { 16, 13 },
                                { 17, 14 },
                                // 66
                                { 17, 13 }, { 18, 14 }, { 18, 13 }, { 19, 14 }, { 19, 13 }, { 20, 14 }, { 20, 13 },
                                { 21, 14 },
                                // 67
                                { 21, 13 }, { 22, 14 }, { 22, 13 }, { 23, 14 }, { 23, 13 }, { 24, 14 }, { 24, 13 },
                                { 25, 14 },
                                // 68
                                { 25, 13 }, { 26, 14 }, { 26, 13 }, { 27, 14 }, { 27, 13 }, { 28, 14 }, { 28, 13 },
                                { 29, 14 },
                                // 69
                                { 29, 13 }, { 30, 14 }, { 30, 13 }, { 31, 14 }, { 31, 13 }, { 32, 14 }, { 32, 13 },
                                { 32, 12 },
                                // 70
                                { 32, 11 }, { 31, 12 }, { 31, 11 }, { 30, 12 }, { 30, 11 }, { 29, 12 }, { 29, 11 },
                                { 28, 12 },
                                // 71
                                { 28, 11 }, { 27, 12 }, { 27, 11 }, { 26, 12 }, { 26, 11 }, { 25, 12 }, { 25, 11 },
                                { 24, 12 },
                                // 72
                                { 24, 11 }, { 23, 12 }, { 23, 11 }, { 22, 12 }, { 22, 11 }, { 21, 12 }, { 21, 11 },
                                { 20, 12 },
                                // 73
                                { 20, 11 }, { 19, 12 }, { 19, 11 }, { 18, 12 }, { 18, 11 }, { 17, 12 }, { 17, 11 },
                                { 16, 12 },
                                // 74
                                { 16, 11 }, { 15, 12 }, { 15, 11 }, { 14, 12 }, { 14, 11 }, { 13, 12 }, { 13, 11 },
                                { 12, 12 },
                                // 75
                                { 12, 11 }, { 11, 12 }, { 11, 11 }, { 10, 12 }, { 10, 11 }, { 9, 12 }, { 9, 11 },
                                { 8, 12 },
                                // 76
                                { 8, 11 }, { 7, 12 }, { 7, 11 }, { 5, 12 }, { 5, 11 }, { 4, 12 }, { 4, 11 }, { 3, 12 },
                                // 77
                                { 3, 11 }, { 2, 12 }, { 2, 11 }, { 1, 12 }, { 1, 11 }, { 0, 12 }, { 0, 11 }, { 0, 10 },
                                // 78
                                { 0, 9 }, { 1, 10 }, { 1, 9 }, { 2, 10 }, { 2, 9 }, { 3, 10 }, { 3, 9 }, { 4, 10 },
                                // 79
                                { 4, 9 }, { 5, 10 }, { 5, 9 }, { 7, 10 }, { 7, 9 }, { 8, 10 }, { 8, 9 }, { 9, 10 },
                                // 80
                                { 9, 9 }, { 10, 10 }, { 10, 9 }, { 11, 10 }, { 11, 9 }, { 12, 10 }, { 12, 9 },
                                { 13, 10 },
                                // 81
                                { 13, 9 }, { 14, 10 }, { 14, 9 }, { 15, 10 }, { 15, 9 }, { 16, 10 }, { 16, 9 },
                                { 17, 10 },
                                // 82
                                { 17, 9 }, { 18, 10 }, { 18, 9 }, { 19, 10 }, { 19, 9 }, { 20, 10 }, { 20, 9 },
                                { 21, 10 },
                                // 83
                                { 21, 9 }, { 22, 10 }, { 22, 9 }, { 23, 10 }, { 23, 9 }, { 24, 10 }, { 24, 9 },
                                { 25, 10 },
                                // 84
                                { 25, 9 }, { 26, 10 }, { 26, 9 }, { 27, 10 }, { 27, 9 }, { 28, 10 }, { 28, 9 },
                                { 29, 10 },
                                // 85
                                { 29, 9 }, { 30, 10 }, { 30, 9 }, { 31, 10 }, { 31, 9 }, { 32, 10 }, { 32, 9 },
                                { 24, 8 },
                                // 86
                                { 24, 7 }, { 23, 8 }, { 23, 7 }, { 22, 8 }, { 22, 7 }, { 21, 8 }, { 21, 7 }, { 20, 8 },
                                // 87
                                { 20, 7 }, { 19, 8 }, { 19, 7 }, { 18, 8 }, { 18, 7 }, { 17, 8 }, { 17, 7 }, { 16, 8 },
                                // 88
                                { 16, 7 }, { 15, 8 }, { 15, 7 }, { 14, 8 }, { 14, 7 }, { 13, 8 }, { 13, 7 }, { 12, 8 },
                                // 89
                                { 12, 7 }, { 11, 8 }, { 11, 7 }, { 10, 8 }, { 10, 7 }, { 9, 8 }, { 9, 7 }, { 9, 5 },
                                // 90
                                { 9, 4 }, { 10, 5 }, { 10, 4 }, { 11, 5 }, { 11, 4 }, { 12, 5 }, { 12, 4 }, { 13, 5 },
                                // 91
                                { 13, 4 }, { 14, 5 }, { 14, 4 }, { 15, 5 }, { 15, 4 }, { 16, 5 }, { 16, 4 }, { 17, 5 },
                                // 92
                                { 17, 4 }, { 18, 5 }, { 18, 4 }, { 19, 5 }, { 19, 4 }, { 20, 5 }, { 20, 4 }, { 21, 5 },
                                // 93
                                { 21, 4 }, { 22, 5 }, { 22, 4 }, { 23, 5 }, { 23, 4 }, { 24, 5 }, { 24, 4 }, { 24, 3 },
                                // 94
                                { 24, 2 }, { 23, 3 }, { 23, 2 }, { 22, 3 }, { 22, 2 }, { 21, 3 }, { 21, 2 }, { 20, 3 },
                                // 95
                                { 20, 2 }, { 19, 3 }, { 19, 2 }, { 18, 3 }, { 18, 2 }, { 17, 3 }, { 17, 2 }, { 16, 3 },
                                // 96
                                { 16, 2 }, { 15, 3 }, { 15, 2 }, { 14, 3 }, { 14, 2 }, { 13, 3 }, { 13, 2 }, { 12, 3 },
                                // 97
                                { 12, 2 }, { 11, 3 }, { 11, 2 }, { 10, 3 }, { 10, 2 }, { 9, 3 }, { 9, 2 }, { 9, 1 },
                                // 98
                                { 9, 0 }, { 10, 1 }, { 10, 0 }, { 11, 1 }, { 11, 0 }, { 12, 1 }, { 12, 0 }, { 13, 1 },
                                // 99
                                { 13, 0 }, { 14, 1 }, { 14, 0 }, { 15, 1 }, { 15, 0 }, { 16, 1 }, { 16, 0 }, { 17, 1 },
                                // 100
                                { 17, 0 }, { 18, 1 }, { 18, 0 }, { 19, 1 }, { 19, 0 }, { 20, 1 }, { 20, 0 }, { 21, 1 },
                                // 101（最後の調節バイト）
                                { 21, 0 }, { 22, 1 }, { 22, 0 }, { 23, 1 }, { 23, 0 }, { 24, 1 }, { 24, 0 }
                };
                // グリッドの各ビットを画像に配置
                // データ部分
                for (int i = 0; i < k; i++) {
                        for (int b = 0; b < block; b++) {
                                for (int bit = 0; bit < 8; bit++) {
                                        int value = (D[b][i] >> (7 - bit)) & 1; // 各ビットの値を取得
                                        int posIndex = i * 8 + bit; // 現在のビットの位置インデックス
                                        int x = positions[posIndex][0] * scale; // 拡大されたx位置（行）
                                        int y = positions[posIndex][1] * scale; // 拡大されたy位置（列）
                                        // ビットの値に応じて色を設定
                                        Color color = (value == 1) ? Color.BLACK : Color.WHITE;
                                        // マスク処理
                                        color = mask(maskNumber, color, y, x, scale);
                                        // 拡大したピクセルを設定
                                        for (int p = 0; p < scale; p++) {
                                                for (int q = 0; q < scale; q++) {
                                                        image.setRGB(y + q, x + p, color.getRGB());
                                                }
                                        }
                                }
                        }
                }
                // 誤り訂正部分
                for (int i = 0; i < n - k; i++) {
                        for (int b = 0; b < block; b++) {
                                for (int bit = 0; bit < 8; bit++) {
                                        int value = (E[b][i] >> (7 - bit)) & 1; // 各ビットの値を取得
                                        int posIndex = (i + k) * 8 + bit; // 現在のビットの位置インデックス
                                        int x = positions[posIndex][0] * scale; // 拡大されたx位置（行）
                                        int y = positions[posIndex][1] * scale; // 拡大されたy位置（列）
                                        // ビットの値に応じて色を設定
                                        Color color = (value == 1) ? Color.BLACK : Color.WHITE;
                                        // マスク処理
                                        color = mask(maskNumber, color, y, x, scale);
                                        // 拡大したピクセルを設定
                                        for (int p = 0; p < scale; p++) {
                                                for (int q = 0; q < scale; q++) {
                                                        image.setRGB(y + q, x + p, color.getRGB());
                                                }
                                        }
                                }
                        }
                }
                // 最後の調整バイトの部分
                for (int i = 0; i < 45 - n; i++) {
                        for (int bit = 0; bit < 7; bit++) {
                                int value = (adjustment[0][i] >> (6 - bit)) & 1; // 各ビットの値を取得
                                int posIndex = (i + n) * 8 + bit; // 現在のビットの位置インデックス
                                int x = positions[posIndex][0] * scale; // 拡大されたx位置（行）
                                int y = positions[posIndex][1] * scale; // 拡大されたy位置（列）
                                // ビットの値に応じて色を設定
                                Color color = (value == 1) ? Color.BLACK : Color.WHITE;
                                // マスク処理
                                color = mask(maskNumber, color, y, x, scale);
                                // 拡大したピクセルを設定
                                for (int p = 0; p < scale; p++) {
                                        for (int q = 0; q < scale; q++) {
                                                image.setRGB(y + q, x + p, color.getRGB());
                                        }
                                }
                        }
                }

                // ２. 形式情報の格納
                // ビット位置と対応する座標を定義
                int[][] positions_formal_1 = {
                                { 8, 0 }, { 8, 1 }, { 8, 2 }, { 8, 3 }, { 8, 4 }, { 8, 5 }, { 8, 7 }, { 8, 8 },
                                { 7, 8 }, { 5, 8 }, { 4, 8 }, { 3, 8 }, { 2, 8 }, { 1, 8 }, { 0, 8 }
                };
                // グリッドの各ビットを画像に配置
                for (int bit = 0; bit < formalInformation.length(); bit++) {
                        char bitValue = formalInformation.charAt(bit); // 各ビットの値を取得
                        int y = positions_formal_1[bit][0]; // y座標（行）
                        int x = positions_formal_1[bit][1]; // x座標（列）

                        // ビットの値に応じて色を設定
                        Color color = (bitValue == '1') ? Color.BLACK : Color.WHITE;

                        // 拡大したピクセルを設定
                        for (int p = 0; p < scale; p++) {
                                for (int q = 0; q < scale; q++) {
                                        image.setRGB((x * scale) + q, (y * scale) + p, color.getRGB());
                                }
                        }
                }
                // もう一回（形式情報を格納する欄は２つあるから）
                // ビット位置と対応する座標を定義
                int[][] positions_formal_2 = {
                                { 32, 8 }, { 31, 8 }, { 30, 8 }, { 29, 8 }, { 28, 8 }, { 27, 8 }, { 26, 8 },
                                { 8, 25 }, { 8, 26 }, { 8, 27 }, { 8, 28 }, { 8, 29 }, { 8, 30 }, { 8, 31 }, { 8, 32 }
                };
                // グリッドの各ビットを画像に配置
                for (int bit = 0; bit < formalInformation.length(); bit++) {
                        char bitValue = formalInformation.charAt(bit); // 各ビットの値を取得
                        int y = positions_formal_2[bit][0]; // y座標（行）
                        int x = positions_formal_2[bit][1]; // x座標（列）

                        // ビットの値に応じて色を設定
                        Color color = (bitValue == '1') ? Color.BLACK : Color.WHITE;

                        // 拡大したピクセルを設定
                        for (int p = 0; p < scale; p++) {
                                for (int q = 0; q < scale; q++) {
                                        image.setRGB((x * scale) + q, (y * scale) + p, color.getRGB());
                                }
                        }
                }

                // ３. その他の情報の格納
                // 01のデータをString型で定義
                String locationDetectionPattern =
                                // 左上
                                "11111110" +
                                                "10000010" +
                                                "10111010" +
                                                "10111010" +
                                                "10111010" +
                                                "10000010" +
                                                "11111110" +
                                                "00000000" +
                                                // 右上
                                                "01111111" +
                                                "01000001" +
                                                "01011101" +
                                                "01011101" +
                                                "01011101" +
                                                "01000001" +
                                                "01111111" +
                                                "00000000" +
                                                // 左下
                                                "000000001" +
                                                "11111110" +
                                                "10000010" +
                                                "10111010" +
                                                "10111010" +
                                                "10111010" +
                                                "10000010" +
                                                "11111110" +
                                                // 右下
                                                "11111" +
                                                "10001" +
                                                "10101" +
                                                "10001" +
                                                "11111" +
                                                // 上と左の棒
                                                "10101010101010101" +
                                                "10101010101010101";
                // {y, x}座標の設定
                int[][] positions_locationDetection = {
                                // 左上
                                { 0, 0 }, { 0, 1 }, { 0, 2 }, { 0, 3 }, { 0, 4 }, { 0, 5 }, { 0, 6 }, { 0, 7 },
                                { 1, 0 }, { 1, 1 }, { 1, 2 }, { 1, 3 }, { 1, 4 }, { 1, 5 }, { 1, 6 }, { 1, 7 },
                                { 2, 0 }, { 2, 1 }, { 2, 2 }, { 2, 3 }, { 2, 4 }, { 2, 5 }, { 2, 6 }, { 2, 7 },
                                { 3, 0 }, { 3, 1 }, { 3, 2 }, { 3, 3 }, { 3, 4 }, { 3, 5 }, { 3, 6 }, { 3, 7 },
                                { 4, 0 }, { 4, 1 }, { 4, 2 }, { 4, 3 }, { 4, 4 }, { 4, 5 }, { 4, 6 }, { 4, 7 },
                                { 5, 0 }, { 5, 1 }, { 5, 2 }, { 5, 3 }, { 5, 4 }, { 5, 5 }, { 5, 6 }, { 5, 7 },
                                { 6, 0 }, { 6, 1 }, { 6, 2 }, { 6, 3 }, { 6, 4 }, { 6, 5 }, { 6, 6 }, { 6, 7 },
                                { 7, 0 }, { 7, 1 }, { 7, 2 }, { 7, 3 }, { 7, 4 }, { 7, 5 }, { 7, 6 }, { 7, 7 },
                                // 右上
                                { 0, 25 }, { 0, 26 }, { 0, 27 }, { 0, 28 }, { 0, 29 }, { 0, 30 }, { 0, 31 }, { 0, 32 },
                                { 1, 25 }, { 1, 26 }, { 1, 27 }, { 1, 28 }, { 1, 29 }, { 1, 30 }, { 1, 31 }, { 1, 32 },
                                { 2, 25 }, { 2, 26 }, { 2, 27 }, { 2, 28 }, { 2, 29 }, { 2, 30 }, { 2, 31 }, { 2, 32 },
                                { 3, 25 }, { 3, 26 }, { 3, 27 }, { 3, 28 }, { 3, 29 }, { 3, 30 }, { 3, 31 }, { 3, 32 },
                                { 4, 25 }, { 4, 26 }, { 4, 27 }, { 4, 28 }, { 4, 29 }, { 4, 30 }, { 4, 31 }, { 4, 32 },
                                { 5, 25 }, { 5, 26 }, { 5, 27 }, { 5, 28 }, { 5, 29 }, { 5, 30 }, { 5, 31 }, { 5, 32 },
                                { 6, 25 }, { 6, 26 }, { 6, 27 }, { 6, 28 }, { 6, 29 }, { 6, 30 }, { 6, 31 }, { 6, 32 },
                                { 7, 25 }, { 7, 26 }, { 7, 27 }, { 7, 28 }, { 7, 29 }, { 7, 30 }, { 7, 31 }, { 7, 32 },
                                // 左下
                                { 25, 0 }, { 25, 1 }, { 25, 2 }, { 25, 3 }, { 25, 4 }, { 25, 5 }, { 25, 6 }, { 25, 7 },
                                { 25, 8 },
                                { 26, 0 }, { 26, 1 }, { 26, 2 }, { 26, 3 }, { 26, 4 }, { 26, 5 }, { 26, 6 }, { 26, 7 },
                                { 27, 0 }, { 27, 1 }, { 27, 2 }, { 27, 3 }, { 27, 4 }, { 27, 5 }, { 27, 6 }, { 27, 7 },
                                { 28, 0 }, { 28, 1 }, { 28, 2 }, { 28, 3 }, { 28, 4 }, { 28, 5 }, { 28, 6 }, { 28, 7 },
                                { 29, 0 }, { 29, 1 }, { 29, 2 }, { 29, 3 }, { 29, 4 }, { 29, 5 }, { 29, 6 }, { 29, 7 },
                                { 30, 0 }, { 30, 1 }, { 30, 2 }, { 30, 3 }, { 30, 4 }, { 30, 5 }, { 30, 6 }, { 30, 7 },
                                { 31, 0 }, { 31, 1 }, { 31, 2 }, { 31, 3 }, { 31, 4 }, { 31, 5 }, { 31, 6 }, { 31, 7 },
                                { 32, 0 }, { 32, 1 }, { 32, 2 }, { 32, 3 }, { 32, 4 }, { 32, 5 }, { 32, 6 }, { 32, 7 },
                                // 右下
                                { 24, 24 }, { 24, 25 }, { 24, 26 }, { 24, 27 }, { 24, 28 },
                                { 25, 24 }, { 25, 25 }, { 25, 26 }, { 25, 27 }, { 25, 28 },
                                { 26, 24 }, { 26, 25 }, { 26, 26 }, { 26, 27 }, { 26, 28 },
                                { 27, 24 }, { 27, 25 }, { 27, 26 }, { 27, 27 }, { 27, 28 },
                                { 28, 24 }, { 28, 25 }, { 28, 26 }, { 28, 27 }, { 28, 28 },
                                // 上と左の棒
                                { 6, 8 }, { 6, 9 }, { 6, 10 }, { 6, 11 }, { 6, 12 }, { 6, 13 }, { 6, 14 }, { 6, 15 },
                                { 6, 16 }, { 6, 17 }, { 6, 18 }, { 6, 19 }, { 6, 20 }, { 6, 21 }, { 6, 22 }, { 6, 23 },
                                { 6, 24 },
                                { 8, 6 }, { 9, 6 }, { 10, 6 }, { 11, 6 }, { 12, 6 }, { 13, 6 }, { 14, 6 }, { 15, 6 },
                                { 16, 6 }, { 17, 6 }, { 18, 6 }, { 19, 6 }, { 20, 6 }, { 21, 6 }, { 22, 6 }, { 23, 6 },
                                { 24, 6 }

                };
                // グリッドの各ビットを画像に配置
                for (int bit = 0; bit < locationDetectionPattern.length(); bit++) {
                        char bitValue = locationDetectionPattern.charAt(bit); // 各ビットの値を取得
                        int y = positions_locationDetection[bit][0]; // y座標（行）
                        int x = positions_locationDetection[bit][1]; // x座標（列）
                        // ビットの値に応じて色を設定
                        Color color = (bitValue == '1') ? Color.BLACK : Color.WHITE;
                        // 拡大したピクセルを設定
                        for (int p = 0; p < scale; p++) {
                                for (int q = 0; q < scale; q++) {
                                        image.setRGB((x * scale) + q, (y * scale) + p, color.getRGB());
                                }
                        }
                }

                // ４. 画像を生成
                // 画像の保存
                try {
                        File outputfile = new File(
                                        ".\\bit_image.png");
                        ImageIO.write(image, "png", outputfile);
                        System.out.println("画像を保存しました: bit_image.png");
                } catch (IOException e) {
                        e.printStackTrace();
                }

                scanner.close();
        } // main関数の終了

        // 多項式除算を行う関数
        public static List<Integer> polynomialDivision(List<Integer> dividend, int[] divisor) {
                List<Integer> remainder = new ArrayList<>(dividend);
                Collections.sort(remainder, Collections.reverseOrder()); // 降順にソート

                while (!remainder.isEmpty() && remainder.get(0) >= divisor[0]) {
                        int degreeDiff = remainder.get(0) - divisor[0];

                        // 割られる多項式と割る多項式の対応する項をXORで消去
                        for (int i = 0; i < divisor.length; i++) {
                                int currentExponent = divisor[i] + degreeDiff;
                                if (remainder.contains(currentExponent)) {
                                        remainder.remove((Integer) currentExponent); // 項があれば削除
                                } else {
                                        remainder.add(currentExponent); // 項がなければ追加（XORの効果）
                                }
                        }

                        Collections.sort(remainder, Collections.reverseOrder()); // 再度ソート
                }
                return remainder;
        }

        // 送信語ベクトルを作成する関数
        public static String createBinaryData(List<Integer> list, int bitLength) {
                // bitLength 分の0を初期化
                char[] binaryArray = new char[bitLength];
                for (int i = 0; i < bitLength; i++) {
                        binaryArray[i] = '0'; // すべてのビットを0に初期化
                }
                // 指定された桁を1にセット
                for (int index : list) {
                        if (index < bitLength) {
                                binaryArray[bitLength - 1 - index] = '1'; // 桁数を反映
                        }
                }
                // char配列を文字列に変換して返す
                return new String(binaryArray);
        }

        // 2つのバイナリ文字列をXOR演算する関数
        public static String xorBinaryStrings(String binary1, String binary2) {
                // 結果を格納するchar配列
                char[] result = new char[binary1.length()];
                // 各ビットをXOR演算
                for (int i = 0; i < binary1.length(); i++) {
                        if (binary1.charAt(i) == binary2.charAt(i)) {
                                result[i] = '0'; // 両方のビットが同じなら0
                        } else {
                                result[i] = '1'; // 異なれば1
                        }
                }
                // char配列を文字列に変換して返す
                return new String(result);
        }

        // マスク処理を行う関数
        public static Color mask(byte maskNumber, Color color, int y, int x, int scale) {
                // スケールを考慮した元の座標
                int X = x / scale;
                int Y = y / scale;
                switch (maskNumber) {
                        case 000:
                                // (x + y) mod 2 = 0 の場合は色を反転
                                if ((X + Y) % 2 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        case 001:
                                // x mod 2 = 0 の場合は色を反転
                                if (X % 2 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        case 010:
                                // y mod 3 = 0 の場合は色を反転
                                if (Y % 3 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        case 011:
                                // (x + y) mod 3 = 0 の場合は色を反転
                                if ((X + Y) % 3 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        case 100:
                                // ((x div 2) + (y div 3)) mod 2 = 0 の場合は色を反転
                                if (((X / 2) + (Y / 3)) % 2 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        case 101:
                                // (x*y mod 2) + (x*y mod 3) = 0 の場合は色を反転
                                if ((X * Y) % 2 + (X * Y) % 3 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        case 110:
                                // ((x*y mod 2) + (x*y mod 3)) mod 2 = 0 の場合は色を反転
                                if (((X * Y) % 2 + (X * Y) % 3) % 2 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        case 111:
                                // (x*y mod 3 + (x + y) mod 2) mod 2 = 0 の場合は色を反転
                                if (((X * Y) % 3 + (X + Y) % 2) % 2 == 0) {
                                        color = (color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                                }
                                break;

                        default:
                                break;
                }
                return color;
        }

        // 2次元配列出力用ヘルパーメソッド
        public static void printMatrix(Integer[][] matrix) {
                for (Integer[] row : matrix) {
                        for (Integer obj : row) {
                                System.out.print(obj + " ");
                        }
                        System.out.println();
                }
        }

}
