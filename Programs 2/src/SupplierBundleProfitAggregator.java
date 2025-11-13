import java.util.*;
import java.util.stream.Collectors;

public class SupplierBundleProfitAggregator {
    private final Map<String, List<Product>> supplierProducts = new HashMap<>();
    private final Map<String, Product> productMap = new HashMap<>();

    public static final class Product {
        private final String productId;
        private final String supplierId;
        private final int profit;
        private boolean active;

        public Product(String productId, String supplierId, int profit, boolean active) {
            this.productId = productId;
            this.supplierId = supplierId;
            this.profit = profit;
            this.active = active;
        }

        public String getProductId() {
            return productId;
        }

        public String getSupplierId() {
            return supplierId;
        }

        public int getProfit() {
            return profit;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    public SupplierBundleProfitAggregator() {
        // Constructor
    }

    public void ingestCatalog(Collection<Product> products) {
        for (Product product : products) {
            addProduct(product);
        }
    }

    public void addProduct(Product product) {
        productMap.put(product.getProductId(), product);
        supplierProducts.computeIfAbsent(product.getSupplierId(), k -> new ArrayList<>()).add(product);
    }

    public void updateActivationStatus(String productId, boolean active) {
        Product product = productMap.get(productId);
        if (product != null) {
            product.setActive(active);
        }
    }

    public Long computeTotalForBundleSize(int k) {
        if (k <= 0) return 0L;

        long totalProfit = 0;
        for (List<Product> products : supplierProducts.values()) {
            List<Integer> activeProfits = products.stream()
                    .filter(Product::isActive)
                    .map(Product::getProfit)
                    .sorted(Collections.reverseOrder())
                    .collect(Collectors.toList());

            int bundles = activeProfits.size() / k;
            if (bundles > 0) {
                totalProfit += activeProfits.subList(0, bundles * k)
                        .stream()
                        .mapToLong(Integer::longValue)
                        .sum();
            }
        }
        return totalProfit;
    }

    public List<Long> computeTotalsForAllBundleSizes() {
        int maxK = productMap.values().stream()
                .filter(Product::isActive)
                .mapToInt(p -> 1)
                .sum();

        List<Long> totals = new ArrayList<>();
        for (int k = 1; k <= maxK; k++) {
            totals.add(computeTotalForBundleSize(k));
        }
        return totals;
    }
}
