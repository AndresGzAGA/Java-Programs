import java.util.*;
import java.util.stream.Collectors;

public class Cristal1 {
    private double[] celdaUnitariaLados;
    private double[] celdaUnitariaAngulos;
    private List<String[]> atomos;

    public Cristal1(Map<String, double[]> celda_unitaria, List<String[]> atomos) {
        this.celdaUnitariaLados = celda_unitaria.get("lados");
        this.celdaUnitariaAngulos = celda_unitaria.get("angulos");
        this.atomos = atomos;
        this.checarAtomos();
    }

    public void checarAtomos() {
        // Normalizamos todas las coordenadas a dentro de la celda unitaria
        for (String[] atomo : atomos) {
            for (int i = 1; i < 4; i++) {
                double coord = Double.parseDouble(atomo[i]);
                atomo[i] = String.format("%.6f", coord - Math.floor(coord));
            }
        }

        // Quitamos atomos duplicados
        List<String[]> atomosUnicos = new ArrayList<>();
        for (String[] atomo : atomos) {
            boolean estaRepetido = false;
            for (String[] atomoUnico : atomosUnicos) {
                if (atomoUnico[0].equals(atomo[0]) &&
                        Arrays.equals(Arrays.copyOfRange(atomoUnico, 1, 4), Arrays.copyOfRange(atomo, 1, 4))) {
                    estaRepetido = true;
                    break;
                }
            }
            if (!estaRepetido) {
                atomosUnicos.add(atomo);
            } else {
                System.out.println("Atomo " + atomo[0] + " en coordenadas "
                        + Arrays.toString(Arrays.copyOfRange(atomo, 1, 4)) + " ha sido eliminado como duplicado.");
            }
        }
        atomos = atomosUnicos;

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
    }

    /* Implementación correcta
    private void checarAtomos() {
        // Nos aseguramos que todos los atomos estén en la misma celda unitaria
        for (String[] atomo : atomos) {
            for (int i = 1; i < 4; i++) {
                if (Double.parseDouble(atomo[i]) < 0 || Double.parseDouble(atomo[i]) >= 1) {
                    atomo[i] = String.format("%.2f",Double.parseDouble(atomo[i]) - Math.floor(Double.parseDouble(atomo[i])));
                }
            }
        }

        // Quitamos atomos duplicados
        List<String[]> atomosUnicos = new ArrayList<>();
        for (int i = 0; i < atomos.size(); i++) {
            String[] atomoi = atomos.get(i);
            boolean repetido = false;
            for (int j = i+1; j < atomos.size(); j++){
                String[] atomoj = atomos.get(j);
                if ( (Double.parseDouble(atomoi[1]) == Double.parseDouble(atomoj[1])) && (Double.parseDouble(atomoi[2]) == Double.parseDouble(atomoj[2])) && (Double.parseDouble(atomoi[3]) == Double.parseDouble(atomoj[3])) ) {
                    if (!atomoi[0].equals(atomoj[0])){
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
    }
     */


    /*
    private void checarAtomos() {
        // Nos aseguramos que todos los atomos estén en la misma celda unitaria
        for (String[] atomo : atomos) {
            for (int i = 1; i < 4; i++) {
                if (Double.parseDouble(atomo[i]) < 0 || Double.parseDouble(atomo[i]) >= 1) {
                    atomo[i] = String.format("%.2f",Double.parseDouble(atomo[i]) - Math.floor(Double.parseDouble(atomo[i])));
                }
            }
        }

        // Quitamos atomos duplicados
        List<String[]> atomosUnicos = atomos.stream().distinct().collect(Collectors.toList());

        if (atomos.size() != atomosUnicos.size()) {
            System.out.println("Atomos duplicados han sido quitados");
        }
        atomos = atomosUnicos;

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
    }
     */

    public static void main(String[] args) {
        Map<String, double[]> celda_unitaria = new HashMap<>();
        celda_unitaria.put("lados", new double[]{1, 1, 1});
        celda_unitaria.put("angulos", new double[]{Math.PI / 3, Math.PI / 3, Math.PI / 3});

        ArrayList<String[]> atomos = new ArrayList<>();
        atomos.add(new String[]{"H", "0.25", "0.25", "0.25"});
        atomos.add(new String[]{"C", "0.50", "0.50", "0.50"});
        atomos.add(new String[]{"H", "1.25", "1.25", "2.25"});
        atomos.add(new String[]{"C", "1.50", "-1.00", "3.00"});

        Cristal1 cristal = new Cristal1(celda_unitaria, atomos);

        List<String[]> atomosProcesados = cristal.atomos;
        System.out.println(Arrays.deepToString(atomosProcesados.toArray()));

        /*
        Resultado esperado:

        Atomos duplicados han sido quitados
        [[C, 0.50, 0.50, 0.50], [H, 0.25, 0.25, 0.25], [C, 0.50, 0.00, 0.00]]
        */
    }
}
