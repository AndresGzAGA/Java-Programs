
import java.util.*;

public class DayTradingMarginSimulator {
    public static class Trade {
        public final double winProbability;
        public final boolean creditsImmediately;
        public final int creditUnits;

        public Trade(double winProbability, boolean creditsImmediately, int creditUnits) {
            if (winProbability < 0) {
                throw new IllegalArgumentException("Winning probability cannot be negative");
            } else if (winProbability > 1) {
                throw new IllegalArgumentException("Winning probability cannot be greater than 1");
            }
            this.winProbability = winProbability;
            this.creditsImmediately = creditsImmediately;
            this.creditUnits = creditUnits;
        }
    }

    public double estimateProbability(int startingMargin, List<Trade> trades, int targetWins) {
        if (trades == null){
            throw new NullPointerException("Trades list cannot be null");
        }
        for (Trade t : trades ) {
            if (t == null) {
                throw new NullPointerException("A trade cannot be null");
            }
        }

        if (startingMargin == 0 && !trades.isEmpty()) {
            return 0; // No trades can be placed
        }

        List<Trade> creditTrades = new ArrayList<>();
        List<Trade> openTrades = new ArrayList<>();

        for (Trade trade : trades) {
            if (trade.creditsImmediately) {
                creditTrades.add(trade);
            }
            else {
                openTrades.add(trade);
            }
        }

        int reducedMargin = startingMargin-openTrades.size();
        if (reducedMargin+creditTrades.size() < 0 || targetWins > trades.size()) {
            return 0; // Impossible to fulfill
        }

        double probability = 0;
        double probabilityK;
        // Loop through all possibilities
        if (reducedMargin < 0) {
            for (int k = Math.abs(reducedMargin); k <= creditTrades.size(); k++) {
                probabilityK = tradesListProbabilityExactlyK(creditTrades, k); // From the credit trades, we need to fulfill the reduced margin
                if (targetWins-k > 0) {
                    probabilityK *= tradesListProbabilityAtLeastK(openTrades,targetWins-k); // For each case, we also need to fulfill the target wins condition with remaining open trades
                }
                probability += probabilityK;
            }
        } else {
            // Reduced margin automatically fulfilled. Just need to fulfill winning condition
            probability = tradesListProbabilityAtLeastK(trades, targetWins);
        }

        return probability;
    }

    private double tradesListProbabilityAtLeastK(List<Trade> trades, int k) {
        double probability = 0;
        int n = trades.size();

        if (k == 0) {
            return 1;
        }

        for (int i = k; i <= n; i++) {
            probability += tradesListProbabilityExactlyK(trades, i);
        }

        return probability;
    }

    private double tradesListProbabilityExactlyK(List<Trade> trades, int k) {
        // From a list of trades with different probabilities,
        // compute probability that exactly k of them are successful
        double probability = 0;
        int n = trades.size();

        if (k > n || k < 0) {
            return probability;
        }

        Integer combinations = binomial(n,k);
        List<Integer> tradeComb = new ArrayList<>();

        // Initial combination
        for (int i = 0; i < n; i++) {
            if (i < k) {
                tradeComb.add(1);
            }
            else {
                tradeComb.add(0);
            }
        }

        // Loop through all combinations
        for (int i = 0; i < combinations; i++) {
            double combinationProbability = 1;
            for (int j = 0; j < tradeComb.size(); j++) {
                if (tradeComb.get(j) == 1) {
                    combinationProbability *= trades.get(j).winProbability;
                } else {
                    combinationProbability *= (1-trades.get(j).winProbability);
                }
            }
            probability += combinationProbability;
            tradeComb = nextCombination(tradeComb);
        }

        return probability;
    }

    private static List<Integer> nextCombination(List<Integer> oldCombination) {
        int n = oldCombination.size();
        List<Integer> newCombination = new ArrayList<>(oldCombination);

        int o = 0; // First "1" in combination
        boolean firstOneFound = false;
        int z = 0; // First "0" after the first "1" in combination
        boolean firstZeroAfterOneFound = false;
        int numb = 0; // Number of previous 1's before z-1.
        for (int i = 0; i < n; i++) {
            if (!firstOneFound) {
                if (oldCombination.get(i) == 1) {
                    o = i;
                    numb++;
                    firstOneFound = true;
                }
            } else {
                if (oldCombination.get(i) == 1) {
                    numb++;
                } else {
                    z = i;
                    numb--;
                    firstZeroAfterOneFound = true;
                    break;
                }
            }
        }

        if (firstZeroAfterOneFound) {
            newCombination.set(z, 1);
            newCombination.set(z-1, 0);
            for (int i = 0; i < numb; i++) {
                newCombination.set(i,1);
            }
        }

        return newCombination;
    }

    private static Integer binomial(int n, int k) {
        if (k>n-k)
            k=n-k;

        Integer b=1;
        for (int i=1, m=n; i<=k; i++, m--)
            b=b*m/i;
        return b;
    }
}