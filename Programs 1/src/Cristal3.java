import java.util.*;
import java.util.stream.Collectors;

public class Cristal3 {
    private double[] celdaUnitariaLados;
    private double[] celdaUnitariaAngulos;
    private List<String[]> atomos;
    private double[][] M;
    private double[][] M_inv;

    public Cristal3(Map<String, double[]> celda_unitaria, List<String[]> atomos) {
        this.celdaUnitariaLados = celda_unitaria.get("lados");
        this.celdaUnitariaAngulos = celda_unitaria.get("angulos");
        this.atomos = atomos;

        // Calculamos matriz de rotacion
        double a = celdaUnitariaLados[0], b = celdaUnitariaLados[1], c = celdaUnitariaLados[2];
        double alpha = celdaUnitariaAngulos[0], beta = celdaUnitariaAngulos[1], gamma = celdaUnitariaAngulos[2];

        double n2 = (Math.cos(alpha) - Math.cos(gamma) * Math.cos(beta)) / Math.sin(gamma);
        M = new double[][]{
                {a, 0, 0},
                {b * Math.cos(gamma), b * Math.sin(gamma), 0},
                {c * Math.cos(beta), c * n2, c * Math.sqrt(Math.sin(beta) * Math.sin(beta) - n2 * n2)}
        };
        M_inv = invertirMatriz(M);
    }

    public List<Double> coordenadasCartesianas(List<Double> coordenadasFraccionarias) {
        return multiplicarMatriz(M, coordenadasFraccionarias);
    }

    public List<Double> coordenadasFraccionarias(List<Double> coordenadasCartesianas) {
        return multiplicarMatriz(M_inv, coordenadasCartesianas);
    }

    private List<Double> multiplicarMatriz(double[][] matriz, List<Double> vector) {
        double[] resultado = new double[vector.size()];
        for (int i = 0; i < matriz.length; i++) {
            resultado[i] = 0;
            for (int j = 0; j < matriz[0].length; j++) {
                resultado[i] += matriz[i][j] * vector.get(j);
            }
        }
        return Arrays.stream(resultado).boxed().collect(Collectors.toList());
    }

    /* Implementación correcta
    private double[][] invertirMatriz(double[][] matriz) {
        double[][] matrizCopia = matriz.clone(); // Creamos una copia profunda de matriz
        for (int i = 0; i < matriz.length; i++) {
            matrizCopia[i] = matriz[i].clone();
        }

        int n = matrizCopia.length;
        double[][] identidad = new double[n][n];
        for (int i = 0; i < n; i++) {
            identidad[i][i] = 1;
        }
        for (int i = 0; i < n; i++) {
            double diag = matrizCopia[i][i];
            for (int j = 0; j < n; j++) {
                matrizCopia[i][j] /= diag;
                identidad[i][j] /= diag;
            }
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    double cociente = matrizCopia[j][i];
                    for (int k = 0; k < n; k++) {
                        matrizCopia[j][k] -= cociente * matrizCopia[i][k];
                        identidad[j][k] -= cociente * identidad[i][k];
                    }
                }
            }
        }
        return identidad;
    }
    */

    private double[][] invertirMatriz(double[][] matriz) {
        int n = matriz.length;
        double[][] identidad = new double[n][n];
        for (int i = 0; i < n; i++) {
            identidad[i][i] = 1;
        }
        for (int i = 0; i < n; i++) {
            double diag = matriz[i][i];
            for (int j = 0; j < n; j++) {
                matriz[i][j] /= diag;
                identidad[i][j] /= diag;
            }
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    double cociente = matriz[j][i];
                    for (int k = 0; k < n; k++) {
                        matriz[j][k] -= cociente * matriz[i][k];
                        identidad[j][k] -= cociente * identidad[i][k];
                    }
                }
            }
        }
        return identidad;
    }

    public static void main(String[] args) {
        Map<String, double[]> celda_unitaria = new HashMap<>();
        celda_unitaria.put("lados", new double[]{1, 2, 2});
        celda_unitaria.put("angulos", new double[]{Math.PI / 3, 3 * Math.PI / 5, 3 * Math.PI / 5});

        ArrayList<String[]> atomos = new ArrayList<>();
        atomos.add(new String[]{"Si", "0.1", "0.7", "0.1"});
        atomos.add(new String[]{"O", "0.2", "0", "0"});
        atomos.add(new String[]{"O", "0", "0.2", "0"});
        atomos.add(new String[]{"O", "0", "0", "0.2"});

        Cristal3 cristal = new Cristal3(celda_unitaria, atomos);

        System.out.println(Arrays.deepToString(cristal.M));
        System.out.println(Arrays.deepToString(cristal.M_inv));

        /*
        Resultado esperado:

        [[1.0, 0.0, 0.0], [-0.6180339887498947, 1.9021130325903073, 0.0], [-0.6180339887498947, 0.8506508083520402, 1.7013016167040798]]
        [[1.0, 0.0, 0.0], [0.32491969623290623, 0.5257311121191336, 0.0], [0.20081141588622717, -0.2628655560595669, 0.5877852522924731]]
        */
    }
}
