import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class MultiplicacionFactores {
    public static void main(String[] Args) {
        ArrayList<Integer> factores1 = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        ArrayList<Integer> factores2 = new ArrayList<>(Arrays.asList(2, 2, 3, 5));
        ArrayList<Integer> factores3 = new ArrayList<>(Arrays.asList(3, 3, 3, 4));
        ArrayList<Integer> factores4 = new ArrayList<>(Arrays.asList(2, 4, 8, 16));

        System.out.println(multiplicacionFactores(factores1));
        System.out.println(multiplicacionFactores(factores2));
        System.out.println(multiplicacionFactores(factores3));
        System.out.println(multiplicacionFactores(factores4));
    }

    public static List<List<Integer>> multiplicacionFactores(ArrayList<Integer> factores) {
        /*
        Multiplica consecutivamente un elemento en de la lista 'factores' con los demás elementos de la lista.
        Cada forma de multiplicar un elemento por otro la guarda en una lista,
        y regresa la lista de todas las formas de multiplicar un elemento con otro, ingorando repeticiones.
        */
        List<List<Integer>> multiplicacionFactores = new ArrayList<>();
        factores.sort(Integer::compareTo);

        for (int i = 0; i < factores.size(); i++) {
            List<Integer> descomposicion = new ArrayList<>(factores);
            int a = descomposicion.remove(i);

            if (descomposicion.subList(0, i).contains(a)) {
                continue;
            }

            List<Integer> multiplicado = new ArrayList<>();
            for (int j = i; j < descomposicion.size(); j++) {
                if (!multiplicado.contains(descomposicion.get(j))) {
                    descomposicion.set(j, descomposicion.get(j) * a);
                    multiplicacionFactores.add(new ArrayList<>(descomposicion));
                    descomposicion.set(j, descomposicion.get(j) / a);
                    multiplicado.add(descomposicion.get(j));
                }
            }
        }
        return multiplicacionFactores;
    }
}
