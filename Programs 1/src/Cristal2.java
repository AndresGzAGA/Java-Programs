import java.util.*;
import java.util.stream.Collectors;

public class Cristal2 {
    private double[] celdaUnitariaLados;
    private double[] celdaUnitariaAngulos;
    private List<String[]> atomos;
    private double[][] M;
    private double[][] M_inv;

    public Cristal2(Map<String, double[]> celda_unitaria, List<String[]> atomos) {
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
    }

    public List<Double> coordenadasCartesianas(List<Double> coordenadasFraccionarias) {
        return multiplicarMatriz(M, coordenadasFraccionarias);
    }

    /* Implementación correcta
    public ArrayList<ArrayList<String[]>> coordenadasAtomicas() {
        // Genera lista con atomos en coordenadas fraccionarias y con átomos en coordenadas cartesianas
        ArrayList<ArrayList<String[]>> coordAtomos = new ArrayList<>();
        coordAtomos.add((ArrayList<String[]>) atomos);
        ArrayList<String[]> coordCartAtomos = new ArrayList<>();
        for (String[] atomo : atomos) {
            List<Double> coordFraccionarias = Arrays.asList(Double.parseDouble(atomo[1]), Double.parseDouble(atomo[2]), Double.parseDouble(atomo[3]));
            List<Double> coordCartesianas = coordenadasCartesianas(coordFraccionarias);
            String[] coordAtomo = new String[]{atomo[0], String.valueOf(coordCartesianas.get(0)), String.valueOf(coordCartesianas.get(1)), String.valueOf(coordCartesianas.get(2))};
            coordCartAtomos.add(coordAtomo);
        }
        coordAtomos.add(coordCartAtomos);
        return coordAtomos;
    }
     */

    public List<List<Object>> coordenadasAtomicas() {
        // Genera lista con atomos en coordenadas fraccionarias y con átomos en coordenadas cartesianas
        List<List<Object>> coordenadasCartesianas = new ArrayList<>();
        for (String[] atomo : atomos) {
            List<Double> coordFraccionarias = Arrays.asList(Double.parseDouble(atomo[1]), Double.parseDouble(atomo[2]), Double.parseDouble(atomo[3]));
            coordenadasCartesianas.add(Arrays.asList(atomo[0], coordenadasCartesianas(coordFraccionarias).toArray()));
        }
        return coordenadasCartesianas;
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

    public static void main(String[] args) {
        Map<String, double[]> celda_unitaria = new HashMap<>();
        celda_unitaria.put("lados", new double[]{1, 1, 1});
        celda_unitaria.put("angulos", new double[]{Math.PI / 3, Math.PI / 3, Math.PI / 3});

        ArrayList<String[]> atomos = new ArrayList<>();
        atomos.add(new String[]{"C", "0.7", "0.7", "0.7"});
        atomos.add(new String[]{"H", "0.3", "0.3", "0"});
        atomos.add(new String[]{"H", "0.3", "0", "0.3"});
        atomos.add(new String[]{"H", "0", "0.3", "0.3"});

        Cristal2 cristal = new Cristal2(celda_unitaria, atomos);

        System.out.println(cristal.coordenadasAtomicas());

        /*
        ArrayList<ArrayList<String[]>> coordAtomos = cristal.coordenadasAtomicas();
        String[][][] arraycoordAtomos = coordAtomos.stream().map(u1 -> u1.stream().toArray(String[][]::new)).toArray(String[][][]::new);
        System.out.println(Arrays.deepToString(arraycoordAtomos));
        */

        /*
        Resultado esperado

        [[[C, 0.7, 0.7, 0.7], [H, 0.3, 0.3, 0], [H, 0.3, 0, 0.3], [H, 0, 0.3, 0.3]], [[C, 0.7, 0.956217782649107, 1.1236202008657772], [H, 0.3, 0.4098076211353316, 0.23660254037844392], [H, 0.3, 0.15000000000000002, 0.39494897427831777], [H, 0.0, 0.25980762113533157, 0.33155151465676164]]]
        */
    }
}

