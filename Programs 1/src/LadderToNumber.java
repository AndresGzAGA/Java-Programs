import java.util.ArrayList;
import java.util.List;

public class LadderToNumber {

    public static String ladderToNumber(List<String> O) {
        // Convert immutable list to mutable list
        O = new ArrayList<>(O);

        for (String o : O) {
            if (!o.equals("a") && !o.equals("b")) {
                throw new IllegalArgumentException("O must be a list of ladder operators represented by strings a and b");
            }
        }

        if (O.size() % 2 != 0) {
            throw new IllegalArgumentException("O must be an even list with an equal number of creation and annihilation operators");
        }

        long countA = O.stream().filter(o -> o.equals("a")).count();
        long countB = O.stream().filter(o -> o.equals("b")).count();
        if (countA != countB) {
            throw new IllegalArgumentException("O must be a list with an equal number of creation and annihilation operators");
        }

        while (countA + countB > 0) {
            int i = 0;
            while (i + 1 < O.size()) {
                if (O.get(i).equals("b") && O.get(i + 1).equals("a")) {
                    O.set(i, "N");
                    O.remove(i + 1);
                }
                if (O.get(i).equals("a") && O.get(i + 1).equals("b")) {
                    O.set(i, "N+1");
                    O.remove(i + 1);
                }
                i++;
            }

            i = 0;
            int n = 0;
            while (n + 1 < O.size()) {
                if (!O.get(i).equals("a") && !O.get(i).equals("b")) {
                    for (int j = i + 1; j < O.size(); j++) {
                        if (O.get(j).equals("a")) {
                            O.set(j, NStrSum(O.get(j - 1), -1));
                            O.set(j - 1, "a");
                        } else if (O.get(j).equals("b")) {
                            O.set(j, NStrSum(O.get(j - 1), 1));
                            O.set(j - 1, "b");
                        } else {
                            String temp = O.get(j - 1);
                            O.set(j - 1, O.get(j));
                            O.set(j, temp);
                        }
                    }
                    i--;
                }
                i++;
                n++;
            }
            countA = O.stream().filter(o -> o.equals("a")).count();
            countB = O.stream().filter(o -> o.equals("b")).count();
        }

        System.out.println(O);

        int[] coeff = new int[O.size() + 1];
        coeff[coeff.length - 1] = 1;

        long m = O.stream().filter(o -> o.equals("N")).count();
        List<String> comp = O.stream().filter(o -> !o.equals("N")).toList();
        int N = comp.size() - 1;

        if (m == O.size() && m != 1) {
            return "N^" + m;
        } else if (m == O.size() && m == 1) {
            return "N";
        }

        coeff[(int) m] = prodExcept(comp, List.of());

        for (int n = (int) m + 1; n < coeff.length - 1; n++) {
            List<Integer> indices = new java.util.ArrayList<>(java.util.stream.IntStream.range(0, n - (int) m).boxed().toList());
            coeff[n] = prodExcept(comp, indices);

            while (indices.get(0) != N - (n - (int) m) + 1) {
                int i = indices.size() - 1;
                while (indices.get(i) < N + i - (indices.size() - 1)) {
                    indices.set(i, indices.get(i) + 1);
                    coeff[n] += prodExcept(comp, indices);
                }

                if (indices.size() == 1) break;

                for (int j = 1; j <= indices.size(); j++) {
                    if (!indices.get(i - j).equals(indices.get(i - j + 1) - 1)) {
                        indices.set(i - j, indices.get(i - j) + 1);
                        for (int k = i - j + 1; k < indices.size(); k++) {
                            indices.set(k, indices.get(k - 1) + 1);
                        }
                        coeff[n] += prodExcept(comp, indices);
                        break;
                    }
                }
            }
        }

        StringBuilder polynomial = new StringBuilder();
        for (int n = (int) m; n < coeff.length; n++) {
            if (n == 0) {
                polynomial.append(coeff[0]);
            } else if (n == 1) {
                if (coeff[n] > 0 && polynomial.length() != 0) {
                    polynomial.append("+").append(coeff[n]).append("N");
                } else {
                    polynomial.append(coeff[n]).append("N");
                }
            } else if (coeff[n] > 0 && polynomial.length() != 0) {
                polynomial.append("+").append(coeff[n]).append("N^").append(n);
            } else {
                polynomial.append(coeff[n]).append("N^").append(n);
            }
        }

        return polynomial.toString();
    }

    private static String NStrSum(String NStr, int n) {
        if (NStr.length() == 1) {
            return NStr + (n >= 0 ? "+" + n : String.valueOf(n));
        } else {
            int s = Integer.parseInt(NStr.substring(1, 3)) + n;
            if (s > 0) {
                return NStr.substring(0, 2) + s;
            } else if (s < 0) {
                return NStr.charAt(0) + String.valueOf(s);
            } else {
                return NStr.substring(0, 1);
            }
        }
    }

    private static int prodExcept(List<String> comp, List<Integer> indices) {
        int c = 1;
        for (int i = 0; i < comp.size(); i++) {
            if (!indices.contains(i)) {
                c *= Integer.parseInt(comp.get(i).substring(1, 3));
            }
        }
        return c;
    }

    public static void main(String[] args) {
        System.out.println(ladderToNumber(new ArrayList<>(List.of("a", "a", "b", "b"))));
        System.out.println(ladderToNumber(new ArrayList<>(List.of("a", "b", "a", "b", "b", "a", "a", "a", "b", "b"))));
    }
}
