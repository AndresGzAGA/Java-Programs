import java.util.*;
import java.util.stream.Collectors;

public class Cristal5 {
    private double[] celdaUnitariaLados;
    private double[] celdaUnitariaAngulos;
    private List<String[]> atomos;

    public Cristal5(Map<String, double[]> celda_unitaria, List<String[]> atomos) {
        this.celdaUnitariaLados = celda_unitaria.get("lados");
        this.celdaUnitariaAngulos = celda_unitaria.get("angulos");
        this.atomos = atomos;
    }

    public List<List<String[]>> vecinosCercanos() {
        double a = celdaUnitariaLados[0], b = celdaUnitariaLados[1], c = celdaUnitariaLados[2];
        List<List<String[]>> vecinos = new ArrayList<>();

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
            List<String[]> vecinosAtomo = new ArrayList<>();

            // Juntamos todos los vecinos cercanos
            for (int i = 0; i < vecinosPosibles.size(); i++) {
                vecinosAtomo.add(vecinosPosibles.get(i));
            }
            vecinos.add(vecinosAtomo);
        }

        return vecinos;
    }

    public static void main(String[] args) {
        Map<String, double[]> celda_unitaria = new HashMap<>();
        celda_unitaria.put("lados", new double[]{1, 1, 1});
        celda_unitaria.put("angulos", new double[]{Math.PI / 3, Math.PI / 3, Math.PI / 3});

        ArrayList<String[]> atomos = new ArrayList<>();
        atomos.add(new String[]{"H", "0", "0", "0"});
        atomos.add(new String[]{"C", "0.5", "0.5", "0.5"});

        Cristal5 cristal = new Cristal5(celda_unitaria, atomos);

        // System.out.println(cristal.vecinosCercanos());
        List<List<String[]>> vecCercanos = cristal.vecinosCercanos();
        String[][][] arrayvecCercanos = vecCercanos.stream().map(u1 -> u1.stream().toArray(String[][]::new)).toArray(String[][][]::new);
        System.out.println(Arrays.deepToString(arrayvecCercanos));

        /*
        Resultado esperado:

        [[[C, 0.5, 0.5, 0.5], [C, -0.5, 0.5, 0.5], [C, 0.5, -0.5, 0.5], [C, 0.5, 0.5, -0.5]], [[H, 0, 0, 0], [H, 0, 0, 0], [H, 1.0, 0, 0], [H, 0, 1.0, 0], [H, 0, 0, 1.0], [H, 1.0, 0, 0], [H, 0, 1.0, 0], [H, 0, 0, 1.0]], [[C, 0.5, 0.5, 0.5], [C, -0.5, 0.5, 0.5], [C, 0.5, -0.5, 0.5], [C, 0.5, 0.5, -0.5]]]

        */
    }
}
