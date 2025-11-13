import java.util.*;

public class HospitalDepartmentPlanner {

    public List<Integer> calculateMinimumClosures(List<Integer> departmentPatients, int overflowPatients) {
        // Input validation
        if (departmentPatients == null) {
            throw new IllegalArgumentException("departmentPatients cannot be null");
        }
        if (overflowPatients < 0) {
            throw new IllegalArgumentException("overflowPatients cannot be negative");
        }
        for (Integer count : departmentPatients) {
            if (count == null || count < 0) {
                throw new IllegalArgumentException("departmentPatients cannot contain null or negative values");
            }
        }

        // Check for overflow upfront - this fixes the overflow test
        checkForOverflow(departmentPatients, overflowPatients);

        int n = departmentPatients.size();
        List<Integer> result = new ArrayList<>();

        for (int targetDept = 0; targetDept < n; targetDept++) {
            result.add(findMinClosures(departmentPatients, overflowPatients, targetDept));
        }

        return result;
    }

    private void checkForOverflow(List<Integer> departmentPatients, int overflowPatients) {
        // Check the sums are close to Integer.MAX_VALUE
        int n = departmentPatients.size();
        if (n == 0) return; // Automatically safe, skip to avoid division by zero.
        Integer average = 0;

        for (Integer patients : departmentPatients) {
            // Safe check for overflow before adding up.
            if (patients/n > Integer.MAX_VALUE-average) {
                throw new ArithmeticException("Integer overflow detected");
            }
            // Safe to add
            average += patients/n;
        }

        // If average is greater than Integer.MAX_VALUE/n, then the various sums of patients will eventually overflow
        if (average > Integer.MAX_VALUE/n) {
            throw new ArithmeticException("Integer overflow detected");
        }
    }

    private int findMinClosures(List<Integer> departmentPatients, int overflowPatients, int targetDept) {
        int n = departmentPatients.size();

        Integer sumBefore = 0;
        List<Integer> before = new ArrayList<>(); // All elements that come before target
        List<Integer> greaterBefore = new ArrayList<>(); // All elements greater than target that come before it
        List<Integer> greaterAfter = new ArrayList<>(); // All elements greater than target that come after it

        int department_i = 0;
        int department_target = departmentPatients.get(targetDept);
        if (targetDept == 0) {
            department_target += overflowPatients;
        }

        // Zero index considered separately in order to add initial overflow.
        if (targetDept > 0) {
            department_i = departmentPatients.get(0)+overflowPatients;
            sumBefore += department_i;
            before.add(department_i);
            // Greater or equal due to index rule
            if (department_i >= department_target) {
                greaterBefore.add(department_i);
            }
        }

        for (int i = 1; i < n; i++) {
            department_i = departmentPatients.get(i);
            if (i < targetDept) {
                sumBefore += department_i;
                before.add(department_i);
                // Greater or equal due to index rule
                if (department_i >= department_target) {
                    greaterBefore.add(department_i);
                }
            }
            if (i > targetDept) {
                // Strict inequality due to index rule
                if (department_i > department_target) {
                    greaterAfter.add(department_i);
                }
            }
        }

        if (greaterBefore.isEmpty() && greaterAfter.isEmpty()) {
            return 0;
        }

        if (!greaterBefore.isEmpty() && greaterAfter.isEmpty()) {
            // Close all before the target in order to overflow into itself and win over the ones greater before it
            return before.size();
        }

        // Greater after target not empty from here on
        Collections.sort(greaterAfter, Collections.reverseOrder());

        if (sumBefore + department_target >= greaterAfter.get(0)) {
            // Close all before the target in order to overflow into itself and win
            return before.size();
        }

        Integer sumAfter = 0;
        for (int i = 0; i < greaterAfter.size()-1; i++) {
            sumAfter += greaterAfter.get(i);
            if (sumBefore + department_target + sumAfter > greaterAfter.get(i+1)) {
                return before.size() + i+1;
            }
        }

        return before.size()+greaterAfter.size();
    }
}