import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Secuencia2 { //Already did de-bugging and code explanation
    public static void main(String[] args) {
        for (int n = 1; n <= 16; n++) {
            List<List<Integer>> resultado = secuencia(n);
            Integer[][] arrayresultado = resultado.stream().map(u1 -> u1.stream().toArray(Integer[]::new)).toArray(Integer[][]::new);
            System.out.println(Arrays.deepToString(arrayresultado));
        }
    }

    public static List<List<Integer>> secuencia(int n) {
        /*Encuentra todas las secuencias de enteros positivos que cumplen las siguientes dos reglas:

        1. La regla de la suma: La suma de todos los elementos en la secuencia es igual a `n`.
        2. La regla del producto: El producto de `n` por el primer elemento de la secuencia es igual al producto de todos los demás elementos restantes de la secuencia.

        Los números en la secuencia se pueden repetir y están guardados en una lista que no está necesariamente ordenada. El único orden relevante es el del primer elemento, que es el que se usa para la regla del producto.

        Args:
            n (int): Un entero positivo.

        Resultado:
            Lista anidada de enteros: Una lista sin un orden en particular con las listas de todas las secuencias que cumplen con las dos reglas.*/
        if (n <= 0) {
            throw new IllegalArgumentException("n debe ser un entero positivo");
        }

        // Encontramos todos los factores primos de n
        int N = n;
        int i = 2;
        List<Integer> factores = new ArrayList<>();
        while (i * i <= N) {
            if (N % i != 0) {
                i++;
            } else {
                N /= i;
                factores.add(i);
            }
        }
        if (N > 1) {
            factores.add(N);
        } else {
            return new ArrayList<>();
        }

        if (factores.size() == 1) {
            return new ArrayList<>();
        }

        // Secuencia base
        if (factores.stream().mapToInt(Integer::intValue).sum() > n) {
            return new ArrayList<>();
        }

        int m = n - factores.stream().mapToInt(Integer::intValue).sum();
        List<Integer> secuenciaBase = new ArrayList<>();
        for (int j = 0; j < m; j++) {
            secuenciaBase.add(1);
        }
        secuenciaBase.addAll(factores);

        // Generamos todas las posibles descomposiciones por factores
        List<List<Integer>> descomposicionesFactores = descomposicionFactores(factores);

        List<List<Integer>> result = new ArrayList<>();
        for (List<Integer> factoresMult : descomposicionesFactores) {
            factoresMult.sort(null);
            int s = factoresMult.stream().mapToInt(Integer::intValue).sum();
            if (s < n) {
                m = n - s;
                List<Integer> secuenciaMult = new ArrayList<>();
                for (int j = 0; j < m; j++) {
                    secuenciaMult.add(1);
                }
                secuenciaMult.addAll(factoresMult);
                result.add(new ArrayList<>(secuenciaMult));

                if (m >= 4) {
                    for (int j = 2; j <= m / 2; j++) {
                        List<Integer> multiplicado = new ArrayList<>();
                        for (int k = 0; k < factoresMult.size(); k++) {
                            if (!multiplicado.contains(factoresMult.get(k))) {
                                factoresMult.set(k, factoresMult.get(k) * j);
                                int sJ = j + factoresMult.stream().mapToInt(Integer::intValue).sum();
                                if (sJ <= n) {
                                    int mJ = n - sJ; // estaba definido como m
                                    List<Integer> secuenciaMultJ = new ArrayList<>();
                                    secuenciaMultJ.add(j);
                                    for (int l = 0; l < mJ; l++) {
                                        secuenciaMultJ.add(1);
                                    }
                                    List<Integer> factoresMult_orden = new ArrayList<>(factoresMult); //Agregado copia y orden
                                    factoresMult_orden.sort(null); //
                                    secuenciaMultJ.addAll(factoresMult_orden);
                                    if (!result.contains(secuenciaMultJ)) {
                                        result.add(new ArrayList<>(secuenciaMultJ));
                                    }
                                }
                                factoresMult.set(k, factoresMult.get(k) / j);
                                multiplicado.add(factoresMult.get(k));
                            }
                        }
                        // Edge case for when a one can be multiplied by j
                        List<Integer> factoresMultJ = new ArrayList<>();
                        factoresMultJ.add(j);
                        factoresMultJ.addAll(new ArrayList<>(factoresMult));
                        int sJ = j + factoresMultJ.stream().mapToInt(Integer::intValue).sum();
                        // Sequence automatically satisfies sum rule after multiplication in this edge case
                        int mJ = n-sJ;
                        List<Integer> secuenciaMultJ = new ArrayList<>();
                        secuenciaMultJ.add(j);
                        for (int l = 0; l < mJ; l++) {
                            secuenciaMultJ.add(1);
                        }
                        factoresMultJ.sort(null);
                        secuenciaMultJ.addAll(factoresMultJ);
                        if (!result.contains(secuenciaMultJ)) {
                            result.add(new ArrayList<>(secuenciaMultJ));
                        }
                    }
                }
            }
        }
        return result;
    }

    public static List<List<Integer>> descomposicionFactores(List<Integer> factores) {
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

    /*
[]
[]
[]
[]
[]
[[1, 2, 3]]
[]
[[1, 1, 2, 2, 2], [1, 1, 2, 4]]
[[1, 1, 1, 3, 3]]
[[1, 1, 1, 2, 5]]
[]
[[1, 1, 1, 1, 1, 2, 2, 3], [2, 1, 2, 3, 4], [2, 2, 2, 6], [2, 1, 2, 2, 2, 3], [1, 1, 1, 1, 1, 3, 4], [2, 4, 6], [1, 1, 1, 1, 2, 6]]
[]
[[1, 1, 1, 1, 1, 2, 7], [2, 1, 4, 7], [2, 1, 2, 2, 7]]
[[1, 1, 1, 1, 1, 1, 1, 3, 5], [2, 1, 1, 5, 6], [2, 3, 10], [2, 1, 1, 1, 2, 3, 5], [3, 1, 3, 3, 5]]
[[1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2], [2, 1, 1, 1, 1, 2, 2, 2, 4], [2, 1, 1, 1, 1, 2, 2, 2, 2, 2], [3, 1, 2, 2, 2, 6], [3, 1, 1, 2, 2, 2, 2, 3], [4, 2, 2, 2, 2, 4], [1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 4], [2, 1, 1, 1, 1, 2, 4, 4], [2, 1, 1, 2, 2, 8], [3, 1, 2, 4, 6], [3, 1, 1, 2, 2, 3, 4], [4, 2, 2, 4, 4], [1, 1, 1, 1, 1, 1, 1, 1, 4, 4], [2, 1, 1, 4, 8], [3, 1, 1, 3, 4, 4], [4, 4, 4, 4], [1, 1, 1, 1, 1, 1, 2, 8], [3, 2, 3, 8]]
    */
}