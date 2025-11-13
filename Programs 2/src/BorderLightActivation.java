public class BorderLightActivation {
    public static boolean canActivateBorders(int h, int w, int U, int R, int D, int L) {
        // Check if the required number of cells is within the possible range
        if (U < 0 || R < 0 || D < 0 || L < 0 || U > w || R > h || D > w || L > h ) {
            return false;
        }

        // Calculate the number of corners that each side needs.
        // If negative, then the corresponding side could or could not have a corner.
        int topCornersNeeded = U-(w-2);
        int rightCornersNeeded = R-(h-2);
        int downCornersNeeded = D-(w-2);
        int leftCornersNeeded = L-(h-2);

        // We test whether the corners can be accommodated on either or both sides.
        if (topCornersNeeded == 2) {
            if (R == 0 || L == 0) {
                return false;
            }
            if (downCornersNeeded > 0 && (R == 1 || L == 1)) {
                return false;
            }
        }
        if (topCornersNeeded == 1 && (R == 0 && L == 0)) {
            return false;
        }
        if (rightCornersNeeded == 2) {
            if (U == 0 || D == 0) {
                return false;
            }
            if (leftCornersNeeded > 0 && (U == 1 || D == 1)) {
                return false;
            }
        }
        if (rightCornersNeeded == 1 && (U == 0 && D == 0)) {
            return false;
        }
        if (downCornersNeeded == 2) {
            if (R == 0 || L == 0) {
                return false;
            }
            if (topCornersNeeded > 0 && (R == 1 || L == 1)) {
                return false;
            }
        }
        if (downCornersNeeded == 1 && (R == 0 && L == 0)) {
            return false;
        }
        if (leftCornersNeeded == 2) {
            if (U == 0 || D == 0) {
                return false;
            }
            if (rightCornersNeeded > 0 && (U == 1 || D == 1)) {
                return false;
            }
        }
        if (leftCornersNeeded == 1 && (U == 0 && D == 0)) {
            return false;
        }

        // Otherwise, return true because the target can be directly obtained (all lengths match).
        return true;
    }
}
