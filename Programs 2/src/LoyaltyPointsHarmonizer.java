import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class LoyaltyPointsHarmonizer {

    public static int applyDigitBoost(int balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        int lastDigit = balance % 10;
        return balance + lastDigit;
    }

    public static boolean canHarmonizeBatch(List<Integer> balances) {
        if (balances == null) {
            throw new IllegalArgumentException("Batch cannot be null");
        }
        if (balances.isEmpty()) {
            return true;
        }

        // Get the minimum balance in the batch
        int minBalance = Collections.min(balances);

        // Try to make all balances equal to the minimum balance
        for (int balance : balances) {
            if (balance < 0) {
                throw new IllegalArgumentException("Balance cannot be negative");
            }
            if (!canReachTarget(balance, minBalance)) {
                // If we can't reach the minimum, try to see if we can reach a common target
                int target = findCommonTarget(balance, minBalance);
                if (target == -1) {
                    return false;
                }
                if (!canReachTarget(minBalance, target)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static List<Boolean> canHarmonizeBatches(List<List<Integer>> batches) {
        if (batches == null) {
            throw new IllegalArgumentException("Batches cannot be null");
        }

        List<Boolean> results = new ArrayList<>();
        for (List<Integer> batch : batches) {
            try {
                results.add(canHarmonizeBatch(batch));
            } catch (IllegalArgumentException e) {
                results.add(false);
            }
        }
        return results;
    }

    private static boolean canReachTarget(int current, int target) {
        while (current > target) {
            int newBalance = applyDigitBoost(current);
            if (newBalance == current) {
                // If applying the boost doesn't change the balance, we can't reach the target
                return false;
            }
            current = newBalance;
        }
        return current == target;
    }

    private static int findCommonTarget(int balance1, int balance2) {
        // Find a common target that both balances can reach
        while (balance1 != balance2) {
            if (balance1 < balance2) {
                int newBalance2 = applyDigitBoost(balance2);
                if (newBalance2 == balance2) {
                    return -1;
                }
                balance2 = newBalance2;
            } else {
                int newBalance1 = applyDigitBoost(balance1);
                if (newBalance1 == balance1) {
                    return -1;
                }
                balance1 = newBalance1;
            }
        }
        return balance1;
    }
}

