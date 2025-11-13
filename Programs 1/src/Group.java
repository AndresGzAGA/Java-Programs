import java.util.*;
import java.util.List;

class GroupElement {

    public String val;
    GroupElement inverse;

    public GroupElement(String val) {
        this.val = val;
    }

    @Override
    public String toString() {
        return this.val;
    }

    public boolean isIn(Group G) {
        // Tests whether this element is part of the group G.
        return (G.Elements.contains(this) && Arrays.stream(G.Group_table[0]).anyMatch(this.val::equals));
    }
}

class GroupBijection {
    public List<GroupElement> Elements1;
    public List<GroupElement> Elements2;

    public GroupBijection(List<GroupElement> Elements1, List<GroupElement> Elements2) {
        // Group bijection defined by the map between Elements1 and Elements2
        this.Elements1 = Elements1;
        this.Elements2 = Elements2;

        if (this.Elements1.size() != this.Elements2.size()) {
            throw new IllegalArgumentException("Elements1 is not the same size as Elements2.");
        }
    }

    public GroupElement eval(GroupElement u) {
        int i = this.Elements1.indexOf(u);
        return this.Elements2.get(i);
    }

    public GroupElement invEval(GroupElement v) {
        int j = this.Elements2.indexOf(v);
        return this.Elements1.get(j);
    }

    public boolean isBijection() {
        for (GroupElement elem: this.Elements1) {
            if (elem != invEval(eval(elem))) {
                return false;
            }
        }
        return true;
    }
}

class GroupGenerator {
    public GroupGenerator() {}

    public Group Cyclic(int n) {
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

    public Group Symmetric(int n) {
        /* Symmetric group of order n
        Group of bijections over the set {1,...,n} to itself.
         */
        if (n <= 0 || n >= 10) {
            throw new IllegalArgumentException("n must be a positive integer smaller than 10.");
        }
        List<GroupElement> Elements = new ArrayList<>();
        List<String> queue = new ArrayList<>();
        queue.add("");

        while (!queue.isEmpty()) {
            String p = queue.getFirst();
            queue.remove(0);

            for (int i = 1; i <= n; i++) {
                if (!p.contains(""+i)) {
                    queue.add(p+i);
                }
            }
            if (p.length() == n) {
                Elements.add(new GroupElement(p));
            }
        }
        String[][] Group_table = new String[Elements.size()+1][Elements.size()+1];
        Group_table[0][0] = null;
        for (int i = 1; i <= Elements.size(); i++) {
            String si = Elements.get(i-1).val;
            Group_table[0][i] = si;
            Group_table[i][0] = si;
            for (int j = 1; j <= Elements.size(); j++) {
                String sj = Elements.get(j-1).val;
                StringBuilder sij = new StringBuilder(sj);
                // StringBuilder sij = new StringBuilder();
                for (int k = 1; k <= n; k++) {
                    int sj_k = sj.indexOf(""+k)+1;
                    sij.setCharAt(si.indexOf(""+sj_k),(char)('0'+k));
                    // sij.append(si.indexOf(""+sj_k)+1);
                }
                Group_table[i][j] = sij.toString();
            }
        }
        return new Group(Elements, Group_table);
    }
}

class Group {

    // Basic variables
    public List<GroupElement> Elements;
    public String[][] Group_table;
    public Boolean is_group;

    // Structure variables
    public int order; // Group order
    public GroupElement e; // Identity element
    public int[] Elements_order; // Order of each element
    public List<GroupElement> two_potent; // Elements g that satisfy g^{-1} = g
    public List<GroupElement> no_two_potent; // Elements g that satisfy g^{-1} != g

    public Group(List<GroupElement> Elements, String[][] Group_table) {
        this.Elements = new ArrayList<>(Elements);
        this.Group_table = Group_table;
        this.order = Elements.size();
        this.Elements_order = new int[Elements.size()];

        // Check that Elements matches Group_table and assigns indexes
        if (this.Elements.size() != this.Group_table.length - 1) {
            throw new IllegalArgumentException("Elements array length does not matches length of Group_table.");
        }

        for (GroupElement elem: this.Elements) {
            if (!elem.isIn(this)) {
                throw new IllegalArgumentException("Element " + elem + " is not part of the group.");
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder table = new StringBuilder();
        for (int i = 0; i < this.order; i++) {
            table.append(Arrays.toString(this.Group_table[i])+"\n");
        }
        table.append(Arrays.toString(this.Group_table[this.order]));
        return table.toString();
        // return Arrays.deepToString(this.Group_table);
    }

    public void compute_structure() {
        if (!isValidGroup()) {
            throw new IllegalArgumentException("This is not a group.");
        }

        for (GroupElement elem: this.Elements) {
            if (elem == this.e) {
                continue;
            }

            if (elem.inverse != elem) {
                this.no_two_potent.add(elem);
            }
            else {
                this.two_potent.add(elem);
            }
        }
    }

    public boolean isIsomorphic(Group H) {
        /*
        WORK IN PROGRESS
         */
        if (!isValidGroup() || !H.isValidGroup()) {
            throw new IllegalArgumentException("These are not valid groups.");
        }

        if (this.order != H.order) {
            return false;
        }

        if (this.order <= 2) {
            return true; // Empty, trivial or binary groups are always trivially isomorphic
        }

        compute_structure();
        H.compute_structure();
        if (this.two_potent.size() != H.two_potent.size()) {
            return false;
        }

        // We attempt to find an Isomorphism between this group and H
        List<GroupElement> Elements1 = Arrays.asList(this.e);
        List<GroupElement> Elements2 = Arrays.asList(H.e);


        int i = 1; // Index corresponding to number of elements added.
        while (Elements1.size() < this.order) {
            GroupElement elem = this.Elements.get(i-1);
            if (elem == this.e) {
                i++;
                continue;
            }
            Elements1.add(elem);
            if (i < 3) {
                i++;
                continue;
            }
            for (int j = 1; j < i-1; j++) {
                GroupElement u1 = Elements1.get(j);
                GroupElement u2 = Elements1.get(j+1);
                GroupElement u3 = multiply(u1, u2);
            }
        }
        return true;

    }

    public GroupElement multiply(GroupElement x, GroupElement y) {
        if (!x.isIn(this)) {
            throw new IllegalArgumentException(x.val + " is not an element of the group.");
        }

        if (!y.isIn(this)) {
            throw new IllegalArgumentException(y.val + " is not an element of the group.");
        }

        int x_index = Arrays.asList(this.Group_table[0]).indexOf(x.val);
        int y_index = Arrays.asList(this.Group_table[0]).indexOf(y.val);

        String xy = this.Group_table[x_index][y_index];
        return this.Elements.stream().filter(elem -> elem.val.equals(xy)).findFirst().orElse(null);
    }

    public GroupElement commutator(GroupElement x, GroupElement y) {
        if (!x.isIn(this)) {
            throw new IllegalArgumentException(x.val + " is not an element of the group.");
        }

        if (!y.isIn(this)) {
            throw new IllegalArgumentException(y.val + " is not an element of the group.");
        }

        return multiply(multiply(x.inverse, y.inverse), multiply(x, y));
    }

    public String[][] subGroupTable(List<GroupElement> Elements) {
        String[][] Group_table_sub = new String[Elements.size()+1][Elements.size()+1];
        Group_table_sub[0][0] = null;
        for (int i = 1; i <= Elements.size(); i++) {
            Group_table_sub[i][0] = Elements.get(i-1).val;
            Group_table_sub[0][i] = Elements.get(i-1).val;
            for (int j = 1; j <= Elements.size(); j++){
                Group_table_sub[i][j] = this.multiply(Elements.get(i-1), Elements.get(j-1)).val;
            }
        }
        return Group_table_sub;
    }

    public boolean isValidGroup() {
        if (this.is_group != null) {
            return this.is_group;
        }

        // Associativity
        boolean Associativity = true;
        for (GroupElement elem1 : this.Elements) {
            for (GroupElement elem2 : this.Elements) {
                for (GroupElement elem3 : this.Elements) {
                    if (!multiply(elem1,multiply(elem2, elem3)).val.equals(multiply(multiply(elem1, elem2),elem3).val)) {
                        Associativity = false;
                    }
                }
            }
        }

        // Identity element
        boolean Identity_found = false;
        for (GroupElement elem1 : this.Elements) {
            int elem1_identity = 0;
            for (GroupElement elem2 : this.Elements) {
                if (multiply(elem1, elem2).val.equals(elem2.val)) {
                    elem1_identity += 1;
                }
            }
            if (elem1_identity == this.order) {
                Identity_found = true;
                this.e = elem1; // Identity of the group
                break;
            }
        }

        // Inverse element
        if (!Identity_found) {
            this.is_group = false;
            return this.is_group;
        }

        int elements_inverse = 0;
        for (int i = 0; i < this.order; i++) {
            GroupElement elem1 = this.Elements.get(i);
            for (GroupElement elem2 : this.Elements) {
                if (multiply(elem1, elem2).val.equals(this.e.val) && multiply(elem2, elem1).val.equals(this.e.val)) {
                    elem1.inverse = elem2;
                    elem2.inverse = elem1;
                    elements_inverse++;
                }
            }
        }
        boolean Inverse = (elements_inverse == this.order);

        // At this point Identity_found is always true
        this.is_group = Associativity && Inverse;
        return this.is_group;
    }

    public Group DirectProduct(Group H) { // used
        /*
        Computes the group constructed from taking the direct product of this group and the group H.
         */
        List<GroupElement> Elements_gh = new ArrayList<>();
        String[][] Group_table_gh = new String[this.order*H.order+1][this.order*H.order+1];
        Group_table_gh[0][0] = null;

        for (int i = 0; i < this.order; i++) {
            GroupElement elem_g = this.Elements.get(i);
            for (int j = 0; j < H.order; j++) {
                GroupElement elem_h = H.Elements.get(j);
                GroupElement gh = new GroupElement("("+elem_g.val+","+elem_h.val+")");
                Elements_gh.add(gh);
                int index = i*H.order+j+1; // i1*j1 with i1=1, j1=1 would be wrong
                Group_table_gh[0][index] = gh.val;
                Group_table_gh[index][0] = gh.val;

                for (int k = 1; k <= index; k++) {
                    GroupElement multG_ik = multiply(elem_g, this.Elements.get((k-1)/H.order));
                    GroupElement multG_ki = multiply(this.Elements.get((k-1)/H.order), elem_g);
                    GroupElement multH_jk = H.multiply(elem_h, H.Elements.get(Math.floorMod(k-1, H.order)));
                    GroupElement multH_kj = H.multiply(H.Elements.get(Math.floorMod(k-1, H.order)), elem_h);

                    String multGH_indexk = "("+multG_ik.val+","+multH_jk+")";
                    String multGH_kindex = "("+multG_ki.val+","+multH_kj+")";

                    Group_table_gh[index][k] = multGH_indexk;
                    Group_table_gh[k][index] = multGH_kindex;
                }
            }
        }
        return new Group(Elements_gh, Group_table_gh);
    }

    public boolean isAbelian() {
        for (GroupElement elem1: this.Elements) {
            for (GroupElement elem2: this.Elements) {
                if (!multiply(elem1,elem2).val.equals(multiply(elem2,elem1).val)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Group CommutatorSubgroup() {
        // Computes the subgroup generated by the commutators of the group
        if (!this.isValidGroup()) {
            throw new IllegalArgumentException("This is not a valid group.");
        }
        List<GroupElement> GroupGenerator = new ArrayList<>();
        GroupGenerator.add(this.e);
        for (int i = 0; i < this.order; i++) {
            GroupElement elem1 = this.Elements.get(i);
            for (int j = i+1; j < this.order; j++) {
                GroupElement elem2 = this.Elements.get(j);
                GroupElement comm12 = this.commutator(elem1, elem2);
                if (!GroupGenerator.contains(comm12)) {
                    GroupGenerator.add(comm12);
                }
            }
        }

        List<GroupElement> Elements_C = new ArrayList<>(GroupGenerator);
        for (GroupElement elem1: GroupGenerator) {
            GroupElement elem2 = multiply(elem1, elem1);

            while (!Elements_C.contains(elem2)) {
                Elements_C.add(elem2);
                elem2 = multiply(elem2, elem1);
            }
        }

        String[][] Group_table_C = this.subGroupTable(Elements_C);
        return new Group(Elements_C, Group_table_C);
    }

    public Group Center() {
        // Subgroup of all elements that commute with every element of the group.
        List<GroupElement> Elements_C = new ArrayList<>();
        for (GroupElement elem1: this.Elements) {
            int n = 0;
            for (GroupElement elem2: this.Elements) {
                if (multiply(elem1,elem2).val.equals(multiply(elem2,elem1).val)) {
                    n++;
                }
            }
            if (n == this.order) {
                Elements_C.add(elem1);
            }
        }
        String[][] Group_table_C = this.subGroupTable(Elements_C);
        return new Group(Elements_C, Group_table_C);
    }

    public boolean isCyclic() { // used
        for (GroupElement elem1: this.Elements) {
            int k = 1;
            GroupElement elem2 = elem1;
            while (!elem2.val.equals(this.e.val)) {
                elem2 = multiply(elem2, elem1);
                k++;
            }
            if (k == this.order) {
                return true;
            }
        }
        return false;
    }

    public Group cyclicSubgroup(GroupElement g) { // used
        if (!g.isIn(this)) {
            throw new IllegalArgumentException("The element " + g + " is not a member of the group.");
        }
        int g_index = this.Elements.indexOf(g);
        List<GroupElement> Elements_C = new ArrayList<>();
        Elements_C.add(g);
        GroupElement elem_g = g;
        int g_order = 1;

        while (!elem_g.val.equals(this.e.val)) {
            elem_g = multiply(elem_g, g);
            Elements_C.add(elem_g);
            g_order++;
        }

        this.Elements_order[g_index] = g_order;

        String[][] Group_table_C = this.subGroupTable(Elements_C);
        return new Group(Elements_C, Group_table_C);
    }

    public boolean isSubGroupOf(Group G) {
        if (!this.isValidGroup() || !G.isValidGroup()) {
            throw new IllegalArgumentException("These are not valid groups.");
        }

        for (GroupElement n: this.Elements) {
            if (!n.isIn(G)) {
                return false;
            }
        }
        return true;
    }

    public boolean isNormalSubGroupOf(Group G) {
        /*
        Tests whether this group is a normal subgroup of G.
         */
        if (!isValidGroup() || !G.isValidGroup()) {
            throw new IllegalArgumentException("These are not valid groups.");
        }

        for (GroupElement n: this.Elements) {
            if (!n.isIn(G)) {
                return false;
            }
            for (GroupElement g: G.Elements) {
                GroupElement conj_n = G.multiply(g, G.multiply(n, g.inverse));
                if (!conj_n.isIn(this)) {
                    return false;
                }
            }
        }
        return true;
    }

    public List<List<GroupElement>> leftCosetsIn(Group G) {
        /*
        Compues the left cosets of this group (H) in G.
        This group must be a subgroup of G.
        */
        if (!this.isSubGroupOf(G)) {
            throw new IllegalArgumentException("This is not a subgroup of G");
        }
        List<List<GroupElement>> leftCosetsOfHInG = new ArrayList<>();
        for (GroupElement g: G.Elements) {
            List<GroupElement> Elements_gH =  new ArrayList<>();
            for (GroupElement h: this.Elements) {
                GroupElement gh = G.multiply(g,h);
                if (!Elements_gH.contains(gh)) {
                    Elements_gH.add(gh);
                }
            }
            if (leftCosetsOfHInG.stream().noneMatch(coset_Elements -> coset_Elements.containsAll(Elements_gH) && Elements_gH.containsAll(coset_Elements))) {
                leftCosetsOfHInG.add(Elements_gH);
            }
        }
        return leftCosetsOfHInG;
    }

    public List<List<GroupElement>> rightCosetsIn(Group G) {
        /*
        Compues the right cosets of this group (H) in G.
        This group must be a subgroup of G.
        */
        if (!this.isSubGroupOf(G)) {
            throw new IllegalArgumentException("This is not a subgroup of G");
        }
        List<List<GroupElement>> rightCosetsOfHInG = new ArrayList<>();
        for (GroupElement g: G.Elements) {
            List<GroupElement> Elements_Hg =  new ArrayList<>();
            for (GroupElement h: this.Elements) {
                GroupElement hg = G.multiply(h,g);
                if (!Elements_Hg.contains(hg)) {
                    Elements_Hg.add(hg);
                }
            }
            if (rightCosetsOfHInG.stream().noneMatch(coset_Elements -> coset_Elements.containsAll(Elements_Hg) && Elements_Hg.containsAll(coset_Elements))) {
                rightCosetsOfHInG.add(Elements_Hg);
            }
        }
        return rightCosetsOfHInG;
    }

    public Group QuotientGroupOfThisOver(Group N) {
        /*
        Compues the Quotient group G/N of this group (G) over N.
        N must be a normal subgroup of this.
        */
        if (!N.isNormalSubGroupOf(this)) {
            throw new IllegalArgumentException("N must be a normal subgroup of this.");
        }

        // Retrieve cosets and distinct coset generators
        List<List<GroupElement>> leftCosetsOfNInG = new ArrayList<>();
        List<GroupElement> g_coset_generator = new ArrayList<>();
        for (GroupElement g: this.Elements) {
            List<GroupElement> Elements_gN =  new ArrayList<GroupElement>();
            for (GroupElement n: N.Elements) {
                GroupElement gn = this.multiply(g,n);
                if (!Elements_gN.contains(gn)) {
                    Elements_gN.add(gn);
                }
            }
            if (leftCosetsOfNInG.stream().noneMatch(
                    coset_Elements -> coset_Elements.containsAll(Elements_gN)
                            && Elements_gN.containsAll(coset_Elements))) {
                leftCosetsOfNInG.add(Elements_gN);
                g_coset_generator.add(g);
            }
        }

        // Define elements and compute coset multiplication
        List<GroupElement> Quotient_Elements = new ArrayList<>();
        String[][] Quotient_Group_table = new String[leftCosetsOfNInG.size()+1][leftCosetsOfNInG.size()+1];
        Quotient_Group_table[0][0] = null;
        for (int i = 1; i <= leftCosetsOfNInG.size(); i++) {
            GroupElement gi = g_coset_generator.get(i-1);
            GroupElement gN = new GroupElement(leftCosetsOfNInG.get(i-1).toString());
            Quotient_Elements.add(gN);
            Quotient_Group_table[0][i] = gN.val;
            Quotient_Group_table[i][0] = gN.val;
            for (int j = 1; j <= leftCosetsOfNInG.size(); j++) {
                GroupElement gj = g_coset_generator.get(j-1);
                GroupElement gij = this.multiply(gi, gj);

                // (gi N)(gj N) = (gi*gj)N
                List<GroupElement> Elements_gijN =  new ArrayList<>();
                for (GroupElement n: N.Elements) {
                    GroupElement gijn = this.multiply(gij,n);
                    if (!Elements_gijN.contains(gijn)) {
                        Elements_gijN.add(gijn);
                    }
                }

                Quotient_Group_table[i][j] = leftCosetsOfNInG.stream().filter(
                        coset_Elements -> coset_Elements.containsAll(Elements_gijN)
                                && Elements_gijN.containsAll(coset_Elements)).findFirst().orElse(null).toString();
            }
        }
    return new Group(Quotient_Elements, Quotient_Group_table);
    }

    public List<Group> ProperSubGroups() {
        if (!isValidGroup()) {
            throw new IllegalArgumentException("This is not a group.");
        }

        List<Group> properSubGroups = new ArrayList<>();

        // Trivial subgroup
        List<GroupElement> Elements_e = Arrays.asList(this.e);
        String[][] Group_table_e = {
                {null, "a"},
                {"a", "a"}};
        Group H_e = new Group(Elements_e, Group_table_e);
        properSubGroups.add(H_e);

        // Search for other non-trivial subgroups


        return properSubGroups;
    }

    public static void main(String[] args) {
        GroupGenerator Gen = new GroupGenerator();
        GroupElement a = new GroupElement("a");
        GroupElement b = new GroupElement("b");
        GroupElement c = new GroupElement("c");
        GroupElement d = new GroupElement("d");
        List<GroupElement> Elements1 = Arrays.asList(b, a, c, d);

        // Not a group
        String[][] Group_table1 = {
                {null, "a", "b", "c", "d"},
                {"a", "a", "b", "c", "d"},
                {"b", "b", "c", "d", "a"},
                {"c", "c", "d", "a", "b"},
                {"d", "d", "a", "b", "d"}
        };

        System.out.println("Not a valid group.");
        Group G = new Group(Elements1, Group_table1);
        System.out.println(G.Elements);

        System.out.println(G.multiply(c,d));
        System.out.println(G.multiply(b,G.multiply(c,d)));
        System.out.println(G.isValidGroup());

        System.out.println("Klein group of order 4");
        String[][] Group_table2 = {
                {null, "a", "b", "c", "d"},
                {"a", "a", "b", "c", "d"},
                {"b", "b", "a", "d", "c"},
                {"c", "c", "d", "a", "b"},
                {"d", "d", "c", "b", "a"}
        };

        Group K = new Group(Elements1, Group_table2);
        System.out.println(K.Elements);

        System.out.println(K.multiply(c,d));
        System.out.println(K.multiply(b,K.multiply(c,d)));
        System.out.println(K.isValidGroup());
        System.out.println(K.isAbelian());
        System.out.println(K.isCyclic());

        // System.out.println("Cyclic subgroup of order 2.");
        // Group Z2 = K.cyclicSubgroup(b);
        // System.out.println(Z2);
        // System.out.println(Z2.isValidGroup());
        // System.out.println(Z2.isNormalSubGroupOf(K));

        System.out.println("Cyclic group of order 10.");
        Group Z10 = Gen.Cyclic(10);
        System.out.println(Z10);
        System.out.println(Z10.isValidGroup());
        System.out.println(Z10.isAbelian());

        System.out.println("Dihedral group D4 (order 8).");
        Group D4 = Gen.Dihedral(4);
        System.out.println(D4);
        System.out.println(D4.isValidGroup());
        System.out.println(D4.isAbelian());
        System.out.println(D4.isCyclic());

        Group D4_C = D4.Center();
        System.out.println(D4_C);
        System.out.println(D4_C.isValidGroup());

        Group Z2 = D4.cyclicSubgroup(D4.Elements.get(4));
        System.out.println(Z2.leftCosetsIn(D4));
        System.out.println(Z2.rightCosetsIn(D4));

        // System.out.println("Direct product D3xZ2.");
        // Group D3xZ2 = D3.DirectProduct(Z2);
        // System.out.println(D3xZ2);
        // System.out.println(D3xZ2.isValidGroup());

        System.out.println("Symmetric group S4 (order 24).");
        Group S4 = Gen.Symmetric(4);
        System.out.println(S4);
        System.out.println(S4.isValidGroup());

        System.out.println("Alternating group A4 (order 12).");
        Group A4 = S4.CommutatorSubgroup();
        System.out.println(A4);
        System.out.println(A4.isValidGroup());

        System.out.println("Klein group of order 4 as subgroup of A4");
        List<GroupElement> Elements_V4 = new ArrayList<>();
        Elements_V4.add(A4.Elements.get(0)); //1234 = ()
        Elements_V4.add(A4.Elements.get(5)); //2143 = (1,2)(3,4)
        Elements_V4.add(A4.Elements.get(10)); //3412 = (1,3)(2,4)
        Elements_V4.add(A4.Elements.get(7)); //4321 = (1,4)(2,3)
        // Group V4 = A4.Center(); //Not its center!
        Group V4 = new Group(Elements_V4,A4.subGroupTable(Elements_V4));
        System.out.println(V4);
        System.out.println(V4.isValidGroup());
        System.out.println(V4.leftCosetsIn(A4));
        System.out.println(V4.rightCosetsIn(A4));
        System.out.println(V4.isNormalSubGroupOf(A4));
        Group Z3 = A4.QuotientGroupOfThisOver(V4);
        System.out.println(Z3);
        System.out.println(Z3.isValidGroup());
    }
}
