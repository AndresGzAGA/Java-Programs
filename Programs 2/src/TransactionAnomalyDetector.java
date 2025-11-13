import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class TransactionAnomalyDetector {

    public int countAnomalies(List<Integer> transfers) {
        inputValidation(transfers);

        int anomalyCount = 0;

        for (int i = 2; i < transfers.size(); i++) {
            int currentTransfer = transfers.get(i);
            int sum = 0;
            int j = i - 1;
            int consecutiveCount = 0;

            while (j >= 0 && sum < currentTransfer) {
                sum += transfers.get(j);
                j--;
                consecutiveCount++;
            }

            if (sum == currentTransfer && consecutiveCount >= 2) {
                anomalyCount++;
            }
        }

        return anomalyCount;
    }

    public List<Integer> countAnomaliesPerLog(List<List<Integer>> dailyLogs) {
        if (dailyLogs == null) {
            throw new NullPointerException("Daily logs cannot be null.");
        }

        List<Integer> anomaliesPerLog = new ArrayList<>();

        for (List<Integer> dailyTransfer : dailyLogs) {
            anomaliesPerLog.add(countAnomalies(dailyTransfer));
        }

        return anomaliesPerLog;
    }

    private void inputValidation(List<Integer> transfers) {
        if (transfers == null) {
            throw new NullPointerException("The transfers log cannot be null.");
        }
        for (Integer element : transfers) {
            if (element == null) {
                throw new IllegalArgumentException("The transfers log cannot contain null elements.");
            }
            if (element <= 0) {
                throw new IllegalArgumentException("The transfers log must only contain positive elements.");
            }
        }

        // Validate that the input is an ordered list
        List<Integer> orderedTransfers = new ArrayList<>(transfers);
        Collections.sort(orderedTransfers);
        if (!orderedTransfers.equals(transfers)){
            throw new IllegalArgumentException("The transfers log has to be ordered.");
        }
    }
}
