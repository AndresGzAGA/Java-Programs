import java.util.ArrayList;
import java.util.List;

public class RFIDChannelBalancer {

    public static class AllocationResult {
        private final int shift;
        private final int[] channels;

        public AllocationResult(int shift, int[] channels) {
            this.shift = shift;
            this.channels = channels;
        }

        public int getShift() {
            return shift;
        }

        public int[] getChannels() {
            return channels;
        }
    }

    private AllocationResult tryAllocate(int[] tagCodes, int shift) {
        List<Integer> remainder0 = new ArrayList<>();
        List<Integer> remainder1 = new ArrayList<>();
        List<Integer> remainder2 = new ArrayList<>();

        for (int i = 0; i < tagCodes.length; i++) {
            int remainder = (tagCodes[i] + shift) % 3;
            if (remainder < 0) remainder += 3;

            if (remainder == 0) remainder0.add(i);
            else if (remainder == 1) remainder1.add(i);
            else remainder2.add(i);
        }

        int targetPerChannel = tagCodes.length / 2;

        // At least one of the three groups with equal remainder must be exactly
        // equal to one of the channel's length. Otherwise, impossible to allocate
        // without collision.
        int[] channels;
        if (remainder0.size() == targetPerChannel) {
            channels = allocateDivided(remainder0, remainder1, remainder2);
        } else if (remainder1.size() == targetPerChannel) {
            channels = allocateDivided(remainder1, remainder0, remainder2);
        } else if (remainder2.size() == targetPerChannel) {
            channels = allocateDivided(remainder2, remainder0, remainder1);
        } else {
            return null;
        }

        return new AllocationResult(shift, channels);
    }

    private int[] allocateDivided(List<Integer> remainderA, List<Integer> remainderB1, List<Integer> remainderB2) {
        int[] channels = new int[remainderA.size() + remainderB1.size() + remainderB2.size()];;

        for (int idx : remainderA) {
            channels[idx] = 0;
        }
        for (int idx : remainderB1) {
            channels[idx] = 1;
        }
        for (int idx : remainderB2) {
            channels[idx] = 1;
        }

        return channels;
    }

    public AllocationResult allocateChannels(int[] tagCodes, int[] possibleShifts) {
        if (tagCodes == null || possibleShifts == null) {
            throw new NullPointerException("Input arrays cannot be null");
        }
        if (tagCodes.length == 0) {
            throw new IllegalArgumentException("Shipment cannot be empty");
        }
        if (possibleShifts.length == 0) {
            throw new IllegalArgumentException("At least one shift must be provided");
        }
        if (possibleShifts.length > 3) {
            throw new IllegalArgumentException("There cannot be more than 3 possible shifts");
        }
        if (tagCodes.length % 2 != 0) {
            throw new IllegalArgumentException("Shipment size must be even");
        }

        for (int shift : possibleShifts) {
            AllocationResult result = tryAllocate(tagCodes, shift);
            if (result != null) {
                return result;
            }
        }

        return null;
    }
}