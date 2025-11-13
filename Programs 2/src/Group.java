import java.util.*;
import java.util.List;


class GeneradorGrupos {
    public GeneradorGrupos() {}

    /*
    public static Grupo Cyclic(int n) {
        // Cyclic group of order n
        if (n <= 0) {
            throw new IllegalArgumentException("n must be a positive integer.");
        }
        List<GroupElement> Elements = new ArrayList<>();
        String[][] Group_table = new String[n+1][n+1];
        Group_table[0][0] = null;

        for (int i = 0; i < n; i++) {
            Elements.add(new GroupElement("x^"+i));
            Group_table[0][i+1] = "x^"+i;
            Group_table[i+1][0] = "x^"+i;
            for (int j = 0; j < n; j++) {
                Group_table[i+1][j+1] = "x^"+(i+j)%n;
            }
        }
        return new Group(Elements, Group_table);
    }
     */

    /*
    public Group Dihedral(int n) {
        // Dihedran group of order 2n
        if (n <= 0) {
            throw new IllegalArgumentException("n must be a positive integer.");
        }
        List<GroupElement> Elements = new ArrayList<>();
        String[][] Group_table = new String[2*n+1][2*n+1];
        Group_table[0][0] = null;

        for (int i = 0; i < n; i++) {
            Elements.add(new GroupElement("r"+i));
            Group_table[0][i+1] = "r"+i;
            Group_table[i+1][0] = "r"+i;
            for (int j = 0; j < n; j++) {
                Group_table[i+1][j+1] = "r"+(i+j)%n;
            }
        }
        for (int i = 0; i < n; i++) {
            Elements.add(new GroupElement("s"+i));
            Group_table[0][n+i+1] = "s"+i;
            Group_table[n+i+1][0] = "s"+i;
            for (int j = 0; j < n; j++) {
                Group_table[n+i+1][j+1] = "s"+(n+i-j)%n;
                Group_table[i+1][n+j+1] = "s"+(i+j)%n;
                Group_table[n+i+1][n+j+1] = "r"+(n+i-j)%n;
            }
        }
        return new Group(Elements, Group_table);
    }
     */

    public static Grupo Simetrico(int n) {
        /*
        Grupo simétrico
        Grupo de funciones biyectivas del conjunto {1,...,n} en sí mismo
         */
        if (n <= 0 || n >= 10) {
            throw new IllegalArgumentException("n debe ser un entero positivo menor a 10.");
        }
        List<ElementoGrupo> Elementos = new ArrayList<>();
        List<String> fila = new ArrayList<>();
        fila.add("");

        while (!fila.isEmpty()) {
            String p = fila.getFirst();
            fila.remove(0);

            for (int i = 1; i <= n; i++) {
                if (!p.contains(""+i)) {
                    fila.add(p+i);
                }
            }
            if (p.length() == n) {
                Elementos.add(new ElementoGrupo(p));
            }
        }
        String[][] Tabla_grupo = new String[Elementos.size()+1][Elementos.size()+1];
        Tabla_grupo[0][0] = null;
        for (int i = 1; i <= Elementos.size(); i++) {
            String si = Elementos.get(i-1).val;
            Tabla_grupo[0][i] = si;
            Tabla_grupo[i][0] = si;
            for (int j = 1; j <= Elementos.size(); j++) {
                String sj = Elementos.get(j-1).val;
                StringBuilder sij = new StringBuilder(sj);
                // StringBuilder sij = new StringBuilder();
                for (int k = 1; k <= n; k++) {
                    int sj_k = sj.indexOf(""+k)+1;
                    sij.setCharAt(si.indexOf(""+sj_k),(char)('0'+k));
                    // sij.append(si.indexOf(""+sj_k)+1);
                }
                Tabla_grupo[i][j] = sij.toString();
            }
        }
        return new Grupo(Elementos, Tabla_grupo);
    }
}

class ElementoGrupo {

    public String val;
    ElementoGrupo inversa;

    public ElementoGrupo(String val) {
        this.val = val;
    }

    @Override
    public String toString() {
        return this.val;
    }

    public boolean estaEn(Grupo G) {
        // Prueba que el elemento esté dentro del grupo G
        return (G.Elementos.contains(this) && Arrays.stream(G.Tabla_grupo[0]).anyMatch(this.val::equals));
    }
}

class Grupo {

    // Variables básicas
    public List<ElementoGrupo> Elementos;
    public String[][] Tabla_grupo;
    public Boolean es_grupo;

    // Variables de estructura
    public int orden; // Orden del grupo
    public ElementoGrupo e; // Elemento identidad
    public int[] Elementos_orden;

    public Grupo(List<ElementoGrupo> Elementos, String[][] Tabla_grupo) {
        this.Elementos = new ArrayList<>(Elementos);
        this.Tabla_grupo = Tabla_grupo;
        this.orden = Elementos.size();
        this.Elementos_orden = new int[Elementos.size()];

        // Checa que Elementos concuerda con Group_table
        if (this.Elementos.size() != this.Tabla_grupo.length - 1) {
            throw new IllegalArgumentException("Longitud de Elementos no concuerda con el tamaño de Tabla_grupo.");
        }

        for (ElementoGrupo elem : this.Elementos) {
            if (!elem.estaEn(this)) {
                throw new IllegalArgumentException("El Elemento " + elem + " no forma parte del grupo.");
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder tabla = new StringBuilder();
        for (int i = 0; i < this.orden; i++) {
            tabla.append(Arrays.toString(this.Tabla_grupo[i])+"\n");
        }
        tabla.append(Arrays.toString(this.Tabla_grupo[this.orden]));
        return tabla.toString();
    }

    public ElementoGrupo multiplicar(ElementoGrupo x, ElementoGrupo y) {
        if (!x.estaEn(this)) {
            throw new IllegalArgumentException(x.val + " no forma parte del grupo.");
        }

        if (!y.estaEn(this)) {
            throw new IllegalArgumentException(y.val + " no forma parte del grupo.");
        }

        int x_index = Arrays.asList(this.Tabla_grupo[0]).indexOf(x.val);
        int y_index = Arrays.asList(this.Tabla_grupo[0]).indexOf(y.val);

        String xy = this.Tabla_grupo[x_index][y_index];
        return this.Elementos.stream().filter(elem -> elem.val.equals(xy)).findFirst().orElse(null);
    }

    public boolean esGrupoValido() {
        if (this.es_grupo != null) {
            return this.es_grupo;
        }

        // Associatividad
        boolean Associatividad = true;
        for (ElementoGrupo elem1 : this.Elementos) {
            for (ElementoGrupo elem2 : this.Elementos) {
                for (ElementoGrupo elem3 : this.Elementos) {
                    if (!multiplicar(elem1, multiplicar(elem2, elem3)).val.equals(multiplicar(multiplicar(elem1, elem2), elem3).val)) {
                        Associatividad = false;
                    }
                }
            }
        }

        // Elemento de identidad
        boolean Identidad_encontrada = false;
        for (ElementoGrupo elem1 : this.Elementos) {
            int elem1_identidad = 0;
            for (ElementoGrupo elem2 : this.Elementos) {
                if (multiplicar(elem1, elem2).val.equals(elem2.val)) {
                    elem1_identidad += 1;
                }
            }
            if (elem1_identidad == this.orden) {
                Identidad_encontrada = true;
                this.e = elem1; // Elemento identidad del grupo
                break;
            }
        }

        // Elemento inverso
        if (!Identidad_encontrada) {
            this.es_grupo = false;
            return this.es_grupo;
        }

        int elementos_inversa = 0;
        for (int i = 0; i < this.orden; i++) {
            ElementoGrupo elem1 = this.Elementos.get(i);
            for (ElementoGrupo elem2 : this.Elementos) {
                if (multiplicar(elem1, elem2).val.equals(this.e.val) && multiplicar(elem2, elem1).val.equals(this.e.val)) {
                    elem1.inversa = elem2;
                    elem2.inversa = elem1;
                    elementos_inversa++;
                }
            }
        }
        boolean Inversa = (elementos_inversa == this.orden);

        // En este punto Identidad_encontrada siempre es true
        this.es_grupo = Associatividad && Inversa;
        return this.es_grupo;
    }

    /*
    public Grupo SubGrupoCiclico(ElementoGrupo g) {
        if (!g.estaEn(this)) {
            throw new IllegalArgumentException("The element " + g + " is not a member of the group.");
        }
        int g_index = this.Elementos.indexOf(g);
        List<ElementoGrupo> Elementos_C = new ArrayList<>();
        Elementos_C.add(g);
        ElementoGrupo elem_g = g;
        int g_order = 1;

        while (!elem_g.val.equals(this.e.val)) {
            elem_g = multiplicar(elem_g, g);
            Elementos_C.add(elem_g);
            g_order++;
        }

        this.Elementos_orden[g_index] = g_order;

        String[][] Tabla_grupo_C = new String[Elementos_C.size()+1][Elementos_C.size()+1];
        Tabla_grupo_C[0][0] = null;
        for (int i = 1; i <= Elementos_C.size(); i++) {
            Tabla_grupo_C[i][0] = Elementos_C.get(i-1).val;
            Tabla_grupo_C[0][i] = Elementos_C.get(i-1).val;
            for (int j = 1; j <= Elementos_C.size(); j++){
                Tabla_grupo_C[i][j] = multiplicar(Elementos_C.get(i-1), Elementos_C.get(j-1)).val;
            }
        }

        String[][] Tabla_grupo_C = new String[Elementos_C.size()][Elementos_C.size()];
        for (int i = 0; i < Tabla_grupo_C.length; i++) {
            for (int j = 0; j < Tabla_grupo_C.length; j++){
                Tabla_grupo_C[i][j] = multiplicar(Elementos_C.get(i), Elementos_C.get(j)).val;
            }
        }
        return new Grupo(Elementos_C, Tabla_grupo_C);
    }
    */

    /*
    public Grupo ProductoDirecto(Grupo H) {
        // Crea el grupo construido a partir del producto directo de este grupo con el grupo H.
        List<ElementoGrupo> Elementos_gh = new ArrayList<>();
        String[][] Tabla_grupo_gh = new String[this.orden*H.orden+1][this.orden*H.orden+1];
        Tabla_grupo_gh[0][0] = null;

        for (int i = 0; i < this.orden; i++) {
            ElementoGrupo elem_g = this.Elementos.get(i);
            for (int j = 0; j < H.orden; j++) {
                ElementoGrupo elem_h = H.Elementos.get(j);
                ElementoGrupo gh = new ElementoGrupo("("+elem_g.val+","+elem_h.val+")");
                Elementos_gh.add(gh);
                int index = i*H.orden+j+1; // i1*j1 with i1=1, j1=1 would be wrong
                Tabla_grupo_gh[0][index] = gh.val;
                Tabla_grupo_gh[index][0] = gh.val;

                for (int k = 1; k <= index; k++) {
                    ElementoGrupo multG_ik = multiplicar(elem_g, this.Elementos.get((k-1)/H.orden));
                    ElementoGrupo multG_ki = multiplicar(this.Elementos.get((k-1)/H.orden), elem_g);
                    ElementoGrupo multH_jk = H.multiplicar(elem_h, H.Elementos.get(Math.floorMod(k-1, H.orden)));
                    ElementoGrupo multH_kj = H.multiplicar(H.Elementos.get(Math.floorMod(k-1, H.orden)), elem_h);

                    String multGH_indexk = "("+multG_ik.val+","+multH_jk+")";
                    String multGH_kindex = "("+multG_ki.val+","+multH_kj+")";

                    Tabla_grupo_gh[index][k] = multGH_indexk;
                    Tabla_grupo_gh[k][index] = multGH_kindex;
                }
            }
        }
        return new Grupo(Elementos_gh, Tabla_grupo_gh);
    }
     */

    // Método para calcular el producto directo con otro grupo
    public Grupo ProductoDirecto(Grupo H) {
        // Crear una lista para los elementos del grupo producto directo
        List<ElementoGrupo> elementosProducto = new ArrayList<>();

        // Rellenar la lista de elementos producto directo
        for (ElementoGrupo g : this.Elementos) {
            for (ElementoGrupo h : H.Elementos) {
                elementosProducto.add(new ElementoGrupo("(" + g.val + "," + h.val + ")"));
            }
        }

        // Crear una tabla para el grupo producto directo
        int m = this.orden;
        int n = H.orden;
        String[][] tablaProducto = new String[m * n + 1][m * n + 1];

        // Llenar la primera fila y columna de la tabla con los elementos del producto
        tablaProducto[0][0] = null;
        for (int i = 0; i < m * n; ++i) {
            tablaProducto[0][i + 1] = elementosProducto.get(i).val;
            tablaProducto[i + 1][0] = elementosProducto.get(i).val;
        }

        // Llenar el resto de la tabla usando la definición de operación del producto directo
        for (int i = 0; i < m * n; ++i) {
            for (int j = 0; j < m * n; ++j) {
                ElementoGrupo g1 = this.Elementos.get(i / n);
                ElementoGrupo h1 = H.Elementos.get(i % n);
                ElementoGrupo g2 = this.Elementos.get(j / n);
                ElementoGrupo h2 = H.Elementos.get(j % n);

                ElementoGrupo g1g2 = this.multiplicar(g1, g2);
                ElementoGrupo h1h2 = H.multiplicar(h1, h2);

                tablaProducto[i + 1][j + 1] = "(" + g1g2.val + "," + h1h2.val + ")";
            }
        }

        // Crear y retornar el nuevo grupo producto directo
        return new Grupo(elementosProducto, tablaProducto);
    }
}

class Main2 {
    public static void main(String[] args) {
        ElementoGrupo A = new ElementoGrupo("A");
        ElementoGrupo B = new ElementoGrupo("B");
        List<ElementoGrupo> Elementos1 = Arrays.asList(B, A);

        System.out.println("Grupo Ciclico de orden 2");
        String[][] Tabla_grupo1 = {
                {null, "A", "B"},
                {"A", "A", "B"},
                {"B", "B", "A"}
        };

        Grupo Z2 = new Grupo(Elementos1, Tabla_grupo1);
        System.out.println(Z2);

        ElementoGrupo r0 = new ElementoGrupo("r0");
        ElementoGrupo r1 = new ElementoGrupo("r1");
        ElementoGrupo r2 = new ElementoGrupo("r2");
        ElementoGrupo s0 = new ElementoGrupo("s0");
        ElementoGrupo s1 = new ElementoGrupo("s1");
        ElementoGrupo s2 = new ElementoGrupo("s2");
        List<ElementoGrupo> Elementos2 = Arrays.asList(r0, r2, r1, s0, s2, s1);

        System.out.println("Grupo diédrico D3 (orden 6).");
        String[][] Tabla_grupo2 = {
                {null, "r0", "r1", "r2", "s0", "s1", "s2"},
                {"r0", "r0", "r1", "r2", "s0", "s1", "s2"},
                {"r1", "r1", "r2", "r0", "s1", "s2", "s0"},
                {"r2", "r2", "r0", "r1", "s2", "s0", "s1"},
                {"s0", "s0", "s2", "s1", "r0", "r2", "r1"},
                {"s1", "s1", "s0", "s2", "r1", "r0", "r2"},
                {"s2", "s2", "s1", "s0", "r2", "r1", "r0"}
        };
        Grupo D3 = new Grupo(Elementos2, Tabla_grupo2);
        System.out.println(D3);

        System.out.println("Producto directo D3xZ2.");
        Grupo D3xZ2 = D3.ProductoDirecto(Z2);
        System.out.println(D3xZ2);
    }
}
