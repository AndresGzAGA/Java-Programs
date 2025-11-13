import java.util.*;
import java.util.stream.Collectors;

public class Cristal {
    private double[] celdaUnitariaLados;
    private double[] celdaUnitariaAngulos;
    private List<String[]> atomos;
    private double[][] M;
    private double[][] M_inv;

    public Cristal(Map<String, double[]> celda_unitaria, List<String[]> atomos) {
        this.celdaUnitariaLados = celda_unitaria.get("lados");
        this.celdaUnitariaAngulos = celda_unitaria.get("angulos");
        this.atomos = atomos;
        this.checarAtomos();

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

    private void checarAtomos() {
        // Nos aseguramos que todos los atomos estén en la misma celda unitaria
        for (String[] atomo : atomos) {
            for (int i = 1; i < 4; i++) {
                if (Double.parseDouble(atomo[i]) < 0 || Double.parseDouble(atomo[i]) >= 1) {
                    atomo[i] = String.valueOf(Double.parseDouble(atomo[i]) - Math.floor(Double.parseDouble(atomo[i])));
                }
            }
        }

        // Quitamos atomos duplicados
        // List<String[]> atomosUnicos = atomos.stream().distinct().collect(Collectors.toList());
        List<String[]> atomosUnicos = new ArrayList<>();
        for (int i = 0; i < atomos.size(); i++) {
            boolean repetido = false;
            for (int j = i+1; j < atomos.size(); j++){
                if (atomos.get(i)[1].equals(atomos.get(j)[1]) && atomos.get(i)[2].equals(atomos.get(j)[2]) && atomos.get(i)[3].equals(atomos.get(j)[3])) {
                    if (!atomos.get(i)[0].equals(atomos.get(j)[0])){
                        throw new IllegalArgumentException("Hay dos átomos diferentes en las mismas coordenadas!");
                    }
                    else {
                        repetido = true;
                    }
                }
            }
            if (!repetido) {
                atomosUnicos.add(atomos.get(i));
            }
        }

        if (atomos.size() != atomosUnicos.size()) {
            System.out.println("Atomos duplicados han sido quitados");
        }
        atomos = atomosUnicos;

        /*

        // Checamos que no hayan átomos con nombres diferentes en las mismas coordenadas
        for (int i = 0; i < atomos.size(); i++) {
            String[] atomo1 = atomos.get(i);
            for (int j = i + 1; j < atomos.size(); j++) {
                String[] atomo2 = atomos.get(j);
                if (Arrays.equals(Arrays.copyOfRange(atomo1, 1, 4), Arrays.copyOfRange(atomo2, 1, 4))) {
                    throw new IllegalArgumentException("Hay dos átomos diferentes en las mismas coordenadas!");
                }
            }
        }

         */
    }

    public List<Double> coordenadasCartesianas(List<Double> coordenadasFraccionarias) {
        return multiplicarMatriz(M, coordenadasFraccionarias);
    }

    public List<Double> coordenadasFraccionarias(List<Double> coordenadasCartesianas) {
        return multiplicarMatriz(M_inv, coordenadasCartesianas);
    }

    // public List<List<Object>> coordenadasAtomicas() {
    public ArrayList<ArrayList<String[]>> coordenadasAtomicas() {
        // Lista con atomos en coordenadas fraccionarias y con átomos en coordenadas cartesianas
        // List<List<Object>> coordenadasCartesianas = new ArrayList<>();
        ArrayList<ArrayList<String[]>> coordAtomos = new ArrayList<>();
        coordAtomos.add((ArrayList<String[]>) atomos);
        ArrayList<String[]> coordCartAtomos = new ArrayList<>();
        for (String[] atomo : atomos) {
            List<Double> coordFraccionarias = Arrays.asList(Double.parseDouble(atomo[1]), Double.parseDouble(atomo[2]), Double.parseDouble(atomo[3]));
            List<Double> coordCartesianas = coordenadasCartesianas(coordFraccionarias);
            String[] coordAtomo = new String[]{atomo[0], String.valueOf(coordCartesianas.get(0)), String.valueOf(coordCartesianas.get(1)), String.valueOf(coordCartesianas.get(2))};
            coordCartAtomos.add(coordAtomo);
            // coordAtomos.add(Arrays.asList(atomo[0], coordenadasCartesianas(coordFraccionarias).toArray());
        }
        coordAtomos.add(coordCartAtomos);
        return coordAtomos;
    }

    // public List<List<Object>> vecinosCercanos() {
    public ArrayList<ArrayList<String[]>> vecinosCercanos() {
        double a = celdaUnitariaLados[0], b = celdaUnitariaLados[1], c = celdaUnitariaLados[2];
        // List<List<Object>> vecinos = new ArrayList<>();
        ArrayList<ArrayList<String[]>> vecinos = new ArrayList<>();

        // Posibles vecinos cercanos estarían en las celdas unitarias más cercanas
        ArrayList<String[]> vecinosPosibles = new ArrayList<>(atomos);
        for (String[] atomo : atomos) {
            vecinosPosibles.add(new String[]{atomo[0], String.valueOf(Double.parseDouble(atomo[1]) + a), atomo[2], atomo[3]});
            vecinosPosibles.add(new String[]{atomo[0], String.valueOf(Double.parseDouble(atomo[1]) - a), atomo[2], atomo[3]});
            vecinosPosibles.add(new String[]{atomo[0], atomo[1], String.valueOf(Double.parseDouble(atomo[2]) + b), atomo[3]});
            vecinosPosibles.add(new String[]{atomo[0], atomo[1], String.valueOf(Double.parseDouble(atomo[2]) - b), atomo[3]});
            vecinosPosibles.add(new String[]{atomo[0], atomo[1], atomo[2], String.valueOf(Double.parseDouble(atomo[3]) + c)});
            vecinosPosibles.add(new String[]{atomo[0], atomo[1], atomo[2], String.valueOf(Double.parseDouble(atomo[3]) - c)});
        }

        for (String[] atomo : atomos) {
            // List<Object> vecinosAtomo = new ArrayList<>();
            ArrayList<String[]> vecinosAtomo = new ArrayList<>();
            List<Double> distancias = new ArrayList<>();

            // Medimos las distancias entre todos los posibles vecinos y encontramos la distancia más cercana
            double distanciaMinima = 0;
            for (String[] otroAtomo : vecinosPosibles) {
                double distancia = 0;
                if (!Arrays.equals(atomo, otroAtomo)) {
                    for (int i = 1; i < 4; i++) {
                        distancia += Math.pow(Double.parseDouble(atomo[i]) - Double.parseDouble(otroAtomo[i]), 2);
                    }
                    distancia = Math.sqrt(distancia);
                    if (distanciaMinima == 0 || distanciaMinima > distancia) {
                        distanciaMinima = distancia;
                    }
                }
                distancias.add(distancia);
            }

            // Juntamos todos los vecinos con la misma distancia mínima
            for (int i = 0; i < vecinosPosibles.size(); i++) {
                if (distancias.get(i) == distanciaMinima) {
                    vecinosAtomo.add(vecinosPosibles.get(i));
                }
            }
            vecinos.add(vecinosAtomo);
        }

        return vecinos;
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

    public static void main(String[] args) {
        Map<String, double[]> celda_unitaria = new HashMap<>();
        celda_unitaria.put("lados", new double[]{1, 1, 1});
        celda_unitaria.put("angulos", new double[]{Math.PI / 3, Math.PI / 3, Math.PI / 3});

        ArrayList<String[]> atomos = new ArrayList<>();
        atomos.add(new String[]{"H", "0", "0", "0"});
        atomos.add(new String[]{"C", "0.5", "0.5", "0.5"});
        atomos.add(new String[]{"H", "0", "0", "0"});

        // System.out.println(atomos.get(0).equals(atomos.get(2))); // false, razón por la cual no remueve el segundo H ni con el metodo .distinct() ni con un HashSet


        ArrayList<ArrayList<String[]>> test = new ArrayList<ArrayList<String[]>>();
        test.add(new ArrayList<>(atomos));
        String[][][] arraytest = new String[1][1][4];
        // arraytest = test.toArray(arraytest); // Doesn't works for 3D arrays
        // String[][][] arraytest = test.stream().map(u1 -> u1.stream().map(u2 -> u2.toArray(new String[0])).toArray(String[][]::new)).toArray(String[][][]::new); // u2 is already an array
        arraytest = test.stream().map(u1 -> u1.stream().toArray(String[][]::new)).toArray(String[][][]::new);
        System.out.println(Arrays.deepToString(arraytest));

        String[][] arrayatomos = new String [2][4];
        arrayatomos = atomos.toArray(arrayatomos);
        System.out.println(Arrays.deepToString(arrayatomos));

        // System.out.println(Arrays.deepToString(test.toArray())); // Doesn't works for 3D arrays
        // System.out.println(test);
        // System.out.println(Arrays.deepToString(atomos.toArray())); // Works for 2D arrays

        atomos.add(new String[]{"H", "0", "0", "0"}); // test doesn't gets modified by this
        arraytest = test.stream().map(u1 -> u1.stream().toArray(String[][]::new)).toArray(String[][][]::new);
        System.out.println(Arrays.deepToString(arraytest));


        /*
        Cristal cristal = new Cristal(celda_unitaria, atomos);

        // System.out.println(cristal.coordenadasAtomicas());
        ArrayList<ArrayList<String[]>> coordAtomos = cristal.coordenadasAtomicas();
        String[][][] arraycoordAtomos = coordAtomos.stream().map(u1 -> u1.stream().toArray(String[][]::new)).toArray(String[][][]::new);
        System.out.println(Arrays.deepToString(arraycoordAtomos));

        // System.out.println(cristal.vecinosCercanos());
        ArrayList<ArrayList<String[]>> vecCercanos = cristal.vecinosCercanos();
        String[][][] arrayvecCercanos = vecCercanos.stream().map(u1 -> u1.stream().toArray(String[][]::new)).toArray(String[][][]::new);
        System.out.println(Arrays.deepToString(arrayvecCercanos));

        // System.out.println(Arrays.deepToString(cristal.M));
        // System.out.println(Arrays.deepToString(cristal.M_inv));
         */

        /*
        #Output

        #([['H', 0, 0, 0], ['C', 0.5, 0.5, 0.5]], [['H', 0.0, 0.0, 0.0], ['C', 0.5, 0.6830127018922194, 0.8025858577612694]])
        #[[['C', 0.5, 0.5, 0.5], ['C', -0.5, 0.5, 0.5], ['C', 0.5, -0.5, 0.5], ['C', 0.5, 0.5, -0.5]], [['H', 0, 0, 0], ['H', 1, 0, 0], ['H', 0, 1, 0], ['H', 0, 0, 1]]]
        */
    }
}
