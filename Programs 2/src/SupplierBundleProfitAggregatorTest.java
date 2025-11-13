import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class SupplierBundleProfitAggregatorTest {

    private SupplierBundleProfitAggregator.Product product(String id, String supplier, int profit, boolean active) {
        return new SupplierBundleProfitAggregator.Product(id, supplier, profit, active);
    }

    @Test
    public void test_product_constructor_and_getters_store_values_accurately() {
        SupplierBundleProfitAggregator.Product p = product("p1", "s1", 42, true);

        assertEquals("p1", p.getProductId(), "Product ID should match constructor argument");
        assertEquals("s1", p.getSupplierId(), "Supplier ID should match constructor argument");
        assertEquals(42, p.getProfit(), "Profit should match constructor argument");
        assertTrue(p.isActive(), "Active flag should match constructor argument (true)");
    }

    @Test
    public void test_empty_catalog_and_bundle_size_behaviors() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // With no products, any k should yield total 0, and totals for all bundle sizes should be empty
        assertEquals(Long.valueOf(0), agg.computeTotalForBundleSize(1),
                "With no products, total for any k should be 0");
        List<Long> totals = agg.computeTotalsForAllBundleSizes();
        assertNotNull(totals, "Totals list should not be null even when there are no active products");
        assertEquals(0, totals.size(), "Totals list should be empty when there are no active products");
    }

    @Test
    public void test_single_supplier_multiple_bundles_and_leftovers() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // Supplier A with profits [10, 8, 7, 6, 5], all active
        List<SupplierBundleProfitAggregator.Product> products = Arrays.asList(
                product("a1", "A", 10, true),
                product("a2", "A", 8, true),
                product("a3", "A", 7, true),
                product("a4", "A", 6, true),
                product("a5", "A", 5, true)
        );
        agg.ingestCatalog(products);

        // k=2 -> use top 4 profits: 10+8+7+6=31
        assertEquals(Long.valueOf(31), agg.computeTotalForBundleSize(2),
                "k=2: Expected sum of top 4 profits for single supplier");
        // k=3 -> use top 3 profits: 10+8+7=25
        assertEquals(Long.valueOf(25), agg.computeTotalForBundleSize(3),
                "k=3: Expected sum of top 3 profits for single supplier");
        // k=5 -> use all 5 profits: 10+8+7+6+5=36
        assertEquals(Long.valueOf(36), agg.computeTotalForBundleSize(5),
                "k=5: Expected sum of all profits for single supplier");
        // k=6 -> not enough to form a bundle
        assertEquals(Long.valueOf(0), agg.computeTotalForBundleSize(6),
                "k>active count: Expected 0 when no bundles can be formed");
    }

    @Test
    public void test_multiple_suppliers_aggregation_each_prefers_high_profit() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // Supplier A: [9,7,3], Supplier B: [8,2], Supplier C: [10], all active
        List<SupplierBundleProfitAggregator.Product> products = Arrays.asList(
                product("a1", "A", 9, true),
                product("a2", "A", 7, true),
                product("a3", "A", 3, true),
                product("b1", "B", 8, true),
                product("b2", "B", 2, true),
                product("c1", "C", 10, true)
        );
        agg.ingestCatalog(products);

        // k=1: sum of all active profits
        assertEquals(Long.valueOf(39), agg.computeTotalForBundleSize(1),
                "k=1: Expected total sum across all active products");
        // k=2: A provides 9+7=16, B provides 8+2=10, C provides none => 26
        assertEquals(Long.valueOf(26), agg.computeTotalForBundleSize(2),
                "k=2: Expected sum of best bundles per supplier (A and B)");
        // k=3: A provides 9+7+3=19, B and C cannot form bundles => 19
        assertEquals(Long.valueOf(19), agg.computeTotalForBundleSize(3),
                "k=3: Only supplier A can form one bundle");
    }

    @Test
    public void test_inactive_ignored_and_activation_updates_affect_totals() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // A: [10 (active)]
        // B: [9 (inactive), 8 (active), 1 (inactive)]
        List<SupplierBundleProfitAggregator.Product> products = Arrays.asList(
                product("pa10", "A", 10, true),
                product("pb9", "B", 9, false),
                product("pb8", "B", 8, true),
                product("pb1", "B", 1, false)
        );
        agg.ingestCatalog(products);

        // Initially, only A: [10], B: [8]; k=2 cannot form any supplier bundles => 0
        assertEquals(Long.valueOf(0), agg.computeTotalForBundleSize(2),
                "Initial: No supplier has 2 active items, expected total 0 for k=2");

        // Activate B's 9 -> B has [9,8], can form one bundle: 17
        agg.updateActivationStatus("pb9", true);
        assertEquals(Long.valueOf(17), agg.computeTotalForBundleSize(2),
                "After activating 9 (B): One B bundle (9+8)=17");

        // Deactivate A's 10 -> should not affect k=2 total; still 17 from B
        agg.updateActivationStatus("pa10", false);
        assertEquals(Long.valueOf(17), agg.computeTotalForBundleSize(2),
                "After deactivating A's 10: B still contributes 17 for k=2");

        // Activate B's 1 -> B has [9,8,1]
        agg.updateActivationStatus("pb1", true);
        assertEquals(Long.valueOf(17), agg.computeTotalForBundleSize(2),
                "With B active [9,8,1]: k=2 still uses top two (9+8)=17");
        assertEquals(Long.valueOf(18), agg.computeTotalForBundleSize(3),
                "With B active [9,8,1]: k=3 uses all three (9+8+1)=18");

        // Verify computeTotalsForAllBundleSizes reflects current active items [9,8,1]
        List<Long> totals = agg.computeTotalsForAllBundleSizes();
        assertEquals(3, totals.size(), "There should be 3 active items, so 3 totals for k=1..3");
        assertEquals(Arrays.asList(18L, 17L, 18L), totals,
                "Totals for k=1..3 should be [sum all, sum best 2, sum all]=[18,17,18]");
    }

    @Test
    public void test_add_product_and_totals_for_all_bundle_sizes() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // Start with A:[5], B:[4], both active
        agg.ingestCatalog(Arrays.asList(
                product("a5", "A", 5, true),
                product("b4", "B", 4, true)
        ));

        // Active count 2: k=1 => 9, k=2 => 0 (no supplier has 2 active items)
        List<Long> totalsInitial = agg.computeTotalsForAllBundleSizes();
        assertEquals(Arrays.asList(9L, 0L), totalsInitial,
                "Initial totals for k=1..2 should be [9, 0]");

        // Add A:[1] active -> now A has [5,1], B:[4]; active count 3
        agg.addProduct(product("a1", "A", 1, true));

        List<Long> totalsAfterAdd = agg.computeTotalsForAllBundleSizes();
        assertEquals(3, totalsAfterAdd.size(), "After adding one active product, totals size should be 3 for k=1..3");

        // k=1: 5+4+1=10; k=2: A can form one bundle (5+1)=6; k=3: no supplier has 3 items => 0
        assertEquals(Arrays.asList(10L, 6L, 0L), totalsAfterAdd,
                "Totals after adding A:1 should be [10, 6, 0] for k=1..3");
    }

    @Test
    public void test_zero_profit_items_can_complete_bundles_but_do_not_add_profit() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // Supplier A: [5,0,0], all active
        agg.ingestCatalog(Arrays.asList(
                product("a5", "A", 5, true),
                product("a0x", "A", 0, true),
                product("a0y", "A", 0, true)
        ));

        // k=1: sum of all active profits = 5
        assertEquals(Long.valueOf(5), agg.computeTotalForBundleSize(1),
                "k=1: Sum of all active profits including zeros should be 5");
        // k=2: best two within A are 5 and 0 => 5
        assertEquals(Long.valueOf(5), agg.computeTotalForBundleSize(2),
                "k=2: Best two profits (5 and 0) sum to 5");
        // k=3: 5+0+0 = 5
        assertEquals(Long.valueOf(5), agg.computeTotalForBundleSize(3),
                "k=3: All three items sum to 5 for one bundle");
    }

    // ADDITIONAL TESTS

    @Test
    public void test_negative_profit_rejected_by_constructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new SupplierBundleProfitAggregator.Product("neg1", "S", -1, true));
    }

    @Test
    public void test_null_product_id_rejected_by_constructor() {
        // Insert a product with null productId
        assertThrows(IllegalArgumentException.class,
                () -> new SupplierBundleProfitAggregator.Product(null, "S", 5, true));
    }

    @Test
    public void test_update_activation_status_null_productId_throws() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();
        assertThrows(NullPointerException.class, () -> agg.updateActivationStatus(null, true));
    }

    @Test
    public void test_empty_ids_rejected_by_constructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new SupplierBundleProfitAggregator.Product("", "S", 1, true));
        assertThrows(IllegalArgumentException.class,
                () -> new SupplierBundleProfitAggregator.Product("p", "", 1, true));
    }

    @Test
    public void test_sorting_with_equal_profits_remains_consistent() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();
        // All equal profits within a supplier; k=2 should consistently pick two highest (ties allowed)
        agg.ingestCatalog(Arrays.asList(
                product("a1", "A", 5, true),
                product("a2", "A", 5, true),
                product("a3", "A", 4, true)
        ));

        Long first = agg.computeTotalForBundleSize(2);
        Long second = agg.computeTotalForBundleSize(2);
        assertEquals(first, second, "Repeated computations with equal profits should be deterministic");
        assertEquals(Long.valueOf(10L), first, "k=2 should sum the two 5s for supplier A");
    }

    /*@Timeout(5)
    @Test
    public void test_large_input_performance() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();
        final List<SupplierBundleProfitAggregator.Product> catalog = new ArrayList<>();
        final int suppliers = 500; // increased suppliers
        final int itemsPerSupplier = 200; // increased items per supplier -> total 100,000
        for (int s = 0; s < suppliers; s++) {
            final String supplierId = "S" + s;
            for (int i = 0; i < itemsPerSupplier; i++) {
                catalog.add(new SupplierBundleProfitAggregator.Product(
                        "p" + s + "_" + i, supplierId, (i % 50), true));
            }
        }
        agg.ingestCatalog(catalog);

        final List<Long> totals = agg.computeTotalsForAllBundleSizes();
        assertNotNull(totals);
        assertEquals(suppliers * itemsPerSupplier, totals.size(), "Totals size should equal number of active items");
        // Spot-check a few bundle sizes map to per-k computation
        int[] sampleKs = {1, 2, 5, 10, 20, 50, 100, 200};
        for (final int k : sampleKs) {
            assertEquals(agg.computeTotalForBundleSize(k), totals.get(k - 1));
        }
    }*/

    @Test
    public void test_product_getters_inactive_and_zero_profit() {
        SupplierBundleProfitAggregator.Product p = product("x0", "S", 0, false);
        assertEquals("x0", p.getProductId(), "Product ID should be stored");
        assertEquals("S", p.getSupplierId(), "Supplier ID should be stored");
        assertEquals(0, p.getProfit(), "Profit should be stored correctly (0)");
        assertFalse(p.isActive(), "Active flag should reflect inactive state");
    }

    @Test
    public void test_large_profits_use_long_sum_without_overflow_and_bundle_logic() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        int M = Integer.MAX_VALUE;
        agg.ingestCatalog(Arrays.asList(
                product("a1", "A", M, true),
                product("a2", "A", M, true),
                product("b1", "B", M, true)
        ));

        // k=1: sum of all three MAX_VALUE profits
        assertEquals(Long.valueOf(3L * M), agg.computeTotalForBundleSize(1),
                "k=1: Sum should be 3 * Integer.MAX_VALUE using long");

        // k=2: Only supplier A can form one bundle of 2 items
        assertEquals(Long.valueOf(2L * M), agg.computeTotalForBundleSize(2),
                "k=2: Only A contributes 2 * Integer.MAX_VALUE");

        // k=3: No supplier has 3 items
        assertEquals(Long.valueOf(0L), agg.computeTotalForBundleSize(3),
                "k=3: No complete bundles across suppliers");

        // Totals for all bundle sizes should reflect active count 3
        assertEquals(Arrays.asList(3L * M, 2L * M, 0L), agg.computeTotalsForAllBundleSizes(),
                "Totals for k=1..3 should match expected long sums");
    }

    @Test
    public void test_multiple_suppliers_with_many_bundles_across_various_k() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // A: [9,8,7,6], B: [5,4,3,2,1], C: [10,0]
        agg.ingestCatalog(Arrays.asList(
                product("a9", "A", 9, true),
                product("a8", "A", 8, true),
                product("a7", "A", 7, true),
                product("a6", "A", 6, true),
                product("b5", "B", 5, true),
                product("b4", "B", 4, true),
                product("b3", "B", 3, true),
                product("b2", "B", 2, true),
                product("b1", "B", 1, true),
                product("c10", "C", 10, true),
                product("c0", "C", 0, true)
        ));

        // Expected for k=1..11
        List<Long> expected = Arrays.asList(
                55L, // sum all
                54L, // A:30, B:14, C:10
                36L, // A:24, B:12, C:0
                44L, // A:30, B:14
                15L, // B:15
                0L, 0L, 0L, 0L, 0L, 0L
        );
        List<Long> totals = agg.computeTotalsForAllBundleSizes();
        assertEquals(11, totals.size(), "Totals size should equal number of active items (11)");
        assertEquals(expected, totals, "Totals for k=1..11 should match computed per-supplier bundles");

        // Spot-check a few k values
        assertEquals(Long.valueOf(54L), agg.computeTotalForBundleSize(2), "k=2 should be 54");
        assertEquals(Long.valueOf(15L), agg.computeTotalForBundleSize(5), "k=5 should be 15");
        assertEquals(Long.valueOf(0L), agg.computeTotalForBundleSize(6), "k=6 should be 0");
    }

    @Test
    public void test_activation_toggle_single_supplier_affects_totals_and_list_size() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // Supplier S with all inactive initially
        agg.ingestCatalog(Arrays.asList(
                product("s7", "S", 7, false),
                product("s6", "S", 6, false),
                product("s5", "S", 5, false),
                product("s4", "S", 4, false)
        ));

        // No active items yet
        assertEquals(0, agg.computeTotalsForAllBundleSizes().size(), "No active items -> empty totals list");
        assertEquals(Long.valueOf(0L), agg.computeTotalForBundleSize(1), "k=1 should be 0 with no active items");

        // Activate 7, 6, 5
        agg.updateActivationStatus("s7", true);
        agg.updateActivationStatus("s6", true);
        agg.updateActivationStatus("s5", true);
        assertEquals(Long.valueOf(13L), agg.computeTotalForBundleSize(2), "k=2 should use top two 7+6=13");
        assertEquals(Arrays.asList(18L, 13L, 18L), agg.computeTotalsForAllBundleSizes(),
                "With [7,6,5] active: k=1 sum 18, k=2 sum top 2=13, k=3 sum 18");

        // Activate 4 as well
        agg.updateActivationStatus("s4", true);
        assertEquals(4, agg.computeTotalsForAllBundleSizes().size(), "Now 4 active items -> totals size 4");
        assertEquals(Long.valueOf(22L), agg.computeTotalForBundleSize(2), "k=2 should use 7+6+5+4=22");
        assertEquals(Long.valueOf(18L), agg.computeTotalForBundleSize(3), "k=3 should use 7+6+5=18");
        assertEquals(Long.valueOf(22L), agg.computeTotalForBundleSize(4), "k=4 should use all four=22");

        // Deactivate 5
        agg.updateActivationStatus("s5", false);
        assertEquals(Arrays.asList(17L, 13L, 17L), agg.computeTotalsForAllBundleSizes(),
                "With [7,6,4] active: k=1 sum 17, k=2 sum 13, k=3 sum 17");
    }

    @Test
    public void test_totals_list_matches_per_k_computation_for_each_k() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();

        // A:[4,3], B:[2]
        agg.ingestCatalog(Arrays.asList(
                product("a4", "A", 4, true),
                product("a3", "A", 3, true),
                product("b2", "B", 2, true)
        ));

        List<Long> totals = agg.computeTotalsForAllBundleSizes();
        assertEquals(Arrays.asList(9L, 7L, 0L), totals, "Expected totals for k=1..3 are [9,7,0]");

        // Verify each k matches computeTotalForBundleSize
        for (int k = 1; k <= totals.size(); k++) {
            assertEquals(totals.get(k - 1), agg.computeTotalForBundleSize(k),
                    "Per-k total should match value in totals list for k=" + k);
        }
    }

    @Test
    public void test_k_zero_and_negative_returns_zero_and_totals_unchanged() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();
        agg.ingestCatalog(Arrays.asList(
                product("a5", "A", 5, true),
                product("b4", "B", 4, true),
                product("c3", "C", 3, true)
        ));

        List<Long> before = agg.computeTotalsForAllBundleSizes();
        assertEquals(Long.valueOf(0L), agg.computeTotalForBundleSize(0), "k=0 should yield 0 total");
        assertEquals(Long.valueOf(0L), agg.computeTotalForBundleSize(-3), "negative k should yield 0 total");
        List<Long> after = agg.computeTotalsForAllBundleSizes();
        assertEquals(before, after, "Calling with non-positive k should not change internal state or totals");
    }

    @Test
    public void test_add_inactive_product_then_activate_affects_totals() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();
        agg.ingestCatalog(Collections.singletonList(product("a7", "A", 7, true)));

        assertEquals(Arrays.asList(7L), agg.computeTotalsForAllBundleSizes(), "Initially only one active item");

        // Add an inactive item for the same supplier; totals should remain unchanged
        agg.addProduct(product("a1i", "A", 1, false));
        assertEquals(Arrays.asList(7L), agg.computeTotalsForAllBundleSizes(),
                "Adding inactive product should not change totals");

        // Activate the new product; now k=2 should form one bundle: 7+1=8
        agg.updateActivationStatus("a1i", true);
        assertEquals(Long.valueOf(8L), agg.computeTotalForBundleSize(2),
                "After activation, A should contribute one bundle totaling 8 for k=2");
        assertEquals(Arrays.asList(8L, 8L), agg.computeTotalsForAllBundleSizes(),
                "Totals for k=1..2 should be [8,8] with [7,1] active");
    }

    @Test
    public void test_update_activation_status_unknown_id_does_not_change_totals() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();
        agg.ingestCatalog(Arrays.asList(
                product("a5", "A", 5, true),
                product("b4", "B", 4, false)
        ));

        List<Long> before = agg.computeTotalsForAllBundleSizes();
        agg.updateActivationStatus("unknown-id", true);
        List<Long> after = agg.computeTotalsForAllBundleSizes();

        assertEquals(before, after, "Updating unknown product ID should not affect totals");
        assertEquals(Long.valueOf(5L), agg.computeTotalForBundleSize(1), "k=1 total should remain unchanged at 5");
        assertEquals(Long.valueOf(0L), agg.computeTotalForBundleSize(2), "k=2 total should remain unchanged at 0");
    }

    @Test
    public void test_deactivate_all_results_in_empty_totals_list() {
        SupplierBundleProfitAggregator agg = new SupplierBundleProfitAggregator();
        agg.ingestCatalog(Arrays.asList(
                product("x3", "X", 3, true),
                product("y2", "Y", 2, true)
        ));

        assertEquals(Arrays.asList(5L, 0L), agg.computeTotalsForAllBundleSizes(),
                "Initial totals with two active items");

        agg.updateActivationStatus("x3", false);
        agg.updateActivationStatus("y2", false);

        assertEquals(0, agg.computeTotalsForAllBundleSizes().size(), "All items inactive -> empty totals list");
        assertEquals(Long.valueOf(0L), agg.computeTotalForBundleSize(1), "k=1 total should be 0 when no active items");
    }

    /*// Main method to run tests
    public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(SupplierBundleProfitAggregatorTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}