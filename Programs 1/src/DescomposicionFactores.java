import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class DescomposicionFactores {
    public static void main(String[] args) {
        ArrayList<Integer> factores1 = new ArrayList<>(Arrays.asList(2, 3, 5));
        ArrayList<Integer> factores2 = new ArrayList<>(Arrays.asList(2, 2, 3, 5));
        ArrayList<Integer> factores3 = new ArrayList<>(Arrays.asList(2, 2, 3, 3, 3));
        ArrayList<Integer> factores4 = new ArrayList<>(Arrays.asList(2, 3, 5, 11));

        System.out.println(descomposicionFactores(factores1));
        System.out.println(descomposicionFactores(factores2));
        System.out.println(descomposicionFactores(factores3));
        System.out.println(descomposicionFactores(factores4));
    }

    public static List<List<Integer>> descomposicionFactores(ArrayList<Integer> factores) {
        /*
        Args:
            factores (List):Lista de factores primos cuya multiplicación es igual a k.

        Resultado:
            Lista: Lista anidada con todas las descomposiciones por factores del número k, sin incluir el mismo k
        */
        List<List<Integer>> descomposicionesFactores = new ArrayList<>();
        factores.sort(Integer::compareTo);
        descomposicionesFactores.add(new ArrayList<>(factores));

        List<List<Integer>> queue = new ArrayList<>();
        queue.add(new ArrayList<>(factores));

        while (!queue.isEmpty()) {
            List<Integer> factoresIt = queue.remove(0);
            List<List<Integer>> factoresItMultList = multiplicacionFactores(factoresIt);

            for (List<Integer> factorsItMult : factoresItMultList) {
                if (factorsItMult.size() > 1 && !descomposicionesFactores.contains(factorsItMult)) {
                    descomposicionesFactores.add(new ArrayList<>(factorsItMult));
                    queue.add(new ArrayList<>(factorsItMult));
                }
            }
        }
        return descomposicionesFactores;
    }

    public static List<List<Integer>> multiplicacionFactores(List<Integer> factores) {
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
