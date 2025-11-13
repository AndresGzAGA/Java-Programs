import java.util.Arrays;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
/*import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class RFIDChannelBalancerTest {

    // ------------------------------------------------------------------
    // Helper Methods
    // ------------------------------------------------------------------
    private void validateAllocation(int[] tagCodes, int[] possibleShifts, RFIDChannelBalancer.AllocationResult result) {
        assertNotNull(result, "AllocationResult must not be null for a valid shipment.");

        // Validate chosen shift
        int chosenShift = result.getShift();
        assertTrue(Arrays.stream(possibleShifts).anyMatch(s -> s == chosenShift),
                "Chosen shift " + chosenShift + " was not among the provided possible shifts.");

        // Validate channels array
        int[] channels = result.getChannels();
        assertEquals(tagCodes.length, channels.length,
                "Channels array length must equal tagCodes length.");

        // Exactly half on each channel
        long zeros = Arrays.stream(channels).filter(c -> c == 0).count();
        long ones  = Arrays.stream(channels).filter(c -> c == 1).count();
        assertEquals(tagCodes.length / 2L, zeros,
                "Exactly half of the tags should be assigned to channel 0.");
        assertEquals(tagCodes.length / 2L, ones,
                "Exactly half of the tags should be assigned to channel 1.");

        // Channels must only contain valid values
        for (int ch : channels) {
            assertTrue(ch == 0 || ch == 1,
                    "Invalid channel value detected: " + ch + " (allowed: 0 or 1)");
        }

        // tagCodes cannot collide across different channels
        boolean collided = false;
        int tagCode1 = 0;
        int tagCode2 = 0;
        for (int i = 0; i < tagCodes.length; i++) {
            for (int j = i+1; j < tagCodes.length; j++) {
                if (channels[i] != channels[j]) {
                    tagCode1 = tagCodes[i];
                    tagCode2 = tagCodes[j];
                    if (detectCollision(tagCode1, tagCode2, chosenShift)) {
                        collided = true;
                        break;
                    }
                }
            }
            if (collided) {
                break;
            }
        }
        assertFalse(collided,
                "Collision across the two channels detected for tagCodes " +tagCode1+" and "+tagCode2+" with shift "+chosenShift);
    }

    private boolean detectCollision(int tagCode1, int tagCode2, int shift) {
        int remainder1 = (tagCode1 + shift) % 3;
        if (remainder1 < 0) remainder1 += 3;

        int remainder2 = (tagCode2 + shift) % 3;
        if (remainder2 < 0) remainder2 += 3;

        return (remainder1 == remainder2);
    }

    // ------------------------------------------------------------------
    // Basic Allocation Tests
    // ------------------------------------------------------------------

    @Test
    public void testSmallShipmentAllocation_basicValidity() {
        int[] tagCodes = {41, 99};
        int[] possibleShifts = {0, 1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testLargerShipment_singlePossibleShift() {
        int[] tagCodes = {5, 8, 13, 21, 34, 55};
        int[] possibleShifts = {7};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNotNull(result, "AllocationResult should not be null for a valid larger shipment.");
        assertEquals(possibleShifts[0], result.getShift(),
                "With a single possible shift, the allocator must return that shift.");
        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testDuplicateTagCodesAndNegativeShiftValues() {
        int[] tagCodes = {10, 10, 20, 30};
        int[] possibleShifts = {-2, 0, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testNegativeAndLargeTagCodes() {
        int[] tagCodes = {-100, -50, Integer.MAX_VALUE - 1, Integer.MAX_VALUE};
        int[] possibleShifts = {1, 2, 3};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testMinimumValidShipmentSize() {
        int[] tagCodes = {1, 2};
        int[] possibleShifts = {0};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNotNull(result, "Allocator must handle the minimum valid shipment size.");
        assertEquals(possibleShifts[0], result.getShift(),
                "With only one possible shift provided, that shift must be returned.");
        validateAllocation(tagCodes, possibleShifts, result);
    }

    // ------------------------------------------------------------------
    // Additional Edge Case Tests
    // ------------------------------------------------------------------

    @Test
    public void testVeryLargeShipmentIncrementalDistribution() {
        int[] tagCodes = IntStream.range(0, 200).toArray(); // 200 tags
        int[] possibleShifts = {0, 1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNull(result, "Result should be null for an impossible incremental distribution that cannot be divided in 2 channels");
    }

    @Test
    public void testShiftArrayContainingDuplicates() {
        int[] tagCodes = {3, 7, 9, 14};
        int[] possibleShifts = {4, 4, 4}; // all duplicates

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testAllTagCodesIdenticalImpossible() {
        int[] tagCodes = {7, 7, 7, 7, 7, 7};
        int[] possibleShifts = {-3, 0, 5};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNull(result, "Impossible to divide in two channels without collision when all tags are equal.");
    }

    @Test
    public void testIntegerBoundaryTagCodes() {
        int[] tagCodes = {Integer.MIN_VALUE, -1, 1, Integer.MAX_VALUE};
        int[] possibleShifts = {0, 1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testTagCodesContainingZero() {
        int[] tagCodes = {0, 124, 0, 457};
        int[] possibleShifts = {0, 1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    // ------------------------------------------------------------------
    // Invalid Input Tests
    // ------------------------------------------------------------------

    @Test
    public void testOddShipmentSizeShouldThrowException() {
        int[] tagCodes = {1, 2, 3}; // odd number of tags
        int[] possibleShifts = {0, 1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        assertThrows(IllegalArgumentException.class,
                () -> balancer.allocateChannels(tagCodes, possibleShifts),
                "Allocator should throw IllegalArgumentException when shipment size is odd.");
    }

    @Test
    public void testEmptyShipmentShouldThrowException() {
        int[] tagCodes = {};
        int[] possibleShifts = {0, 1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        assertThrows(IllegalArgumentException.class,
                () -> balancer.allocateChannels(tagCodes, possibleShifts),
                "Allocator should throw IllegalArgumentException for empty shipment.");
    }

    @Test
    public void testNullTagCodesShouldThrowException() {
        int[] possibleShifts = {0, 1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        assertThrows(NullPointerException.class,
                () -> balancer.allocateChannels(null, possibleShifts),
                "Allocator should throw NullPointerException when tagCodes array is null.");
    }

    @Test
    public void testNullPossibleShiftsShouldThrowException() {
        int[] tagCodes = {1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        assertThrows(NullPointerException.class,
                () -> balancer.allocateChannels(tagCodes, null),
                "Allocator should throw NullPointerException when possibleShifts array is null.");
    }

    @Test
    public void testEmptyPossibleShiftsShouldThrowException() {
        int[] tagCodes = {1, 2};
        int[] possibleShifts = {};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        assertThrows(IllegalArgumentException.class,
                () -> balancer.allocateChannels(tagCodes, possibleShifts),
                "Allocator should throw IllegalArgumentException when no possible shifts are provided.");
    }

    @Test
    public void testShiftsLengthGreaterThan3ShouldThrowException() {
        int[] tagCodes = {1, 2};
        int[] possibleShifts = {1, 2, 3, 4};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        assertThrows(IllegalArgumentException.class,
                () -> balancer.allocateChannels(tagCodes, possibleShifts),
                "Allocator should throw IllegalArgumentException when there are more than 3 possible shifts provided.");
    }

    // ------------------------------------------------------------------
    // Impossible Allocation Scenarios (Should Return Null)
    // ------------------------------------------------------------------

    @Test
    public void testImpossibleAllocationShouldReturnNull() {
        // Create a scenario where all tags have remainder 0 for all shifts,
        // making it impossible to distribute evenly across channels
        int[] tagCodes = new int[100]; // 100 tags, need 50 on each channel
        for (int i = 0; i < 100; i++) {
            tagCodes[i] = i * 3; // All multiples of 3, so remainder is always 0
        }
        int[] possibleShifts = {0, 3, 6}; // All shifts that keep remainder 0

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        // Should return null because all tags would collide if on different channels
        assertNull(result, "Algorithm should return null when all elements have an equal remainder");
    }

    @Test
    public void testImpossibleAllocationWithTooManyRemainder0Tags() {
        // Create a case with more remainder-0 tags than can fit on one channel
        int[] tagCodes = new int[4];
        tagCodes[0] = 0; tagCodes[1] = 3; tagCodes[2] = 6; // All remainder 0 for shift 0
        tagCodes[3] = 1; // remainder 1 for shift 0
        // Need 2 on each channel, but 3 tags have remainder 0 and would collide on different channels
        int[] possibleShifts = {0};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNull(result, "Algorithm should return null for an impossible allocation scenario.");
    }

    // ------------------------------------------------------------------
    // Arithmetic Overflow and Boundary Edge Cases
    // ------------------------------------------------------------------

    @Test
    public void testArithmeticOverflowWithIntegerMaxShift() {
        int[] tagCodes = {Integer.MAX_VALUE, Integer.MAX_VALUE - 1};
        int[] possibleShifts = {Integer.MAX_VALUE, 1, -1};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNotNull(result, "Algorithm should handle integer overflow correctly in modulo arithmetic");
        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testArithmeticUnderflowWithIntegerMinShift() {
        int[] tagCodes = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1};
        int[] possibleShifts = {Integer.MIN_VALUE, -1, 1};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNotNull(result, "Algorithm should handle integer underflow correctly in modulo arithmetic");
        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testExtremeNegativeModuloValues() {
        int[] tagCodes = {-1000000, -999999};
        int[] possibleShifts = {-500000, 0, 500000};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNotNull(result, "Algorithm should handle large negative values correctly");
        validateAllocation(tagCodes, possibleShifts, result);
    }

    // ------------------------------------------------------------------
    // Off-by-One and Boundary Distribution Edge Cases  
    // ------------------------------------------------------------------

    @Test
    public void testExactly50PercentDistributionBoundary() {
        // Test with shipment size that requires exact 50-50 split with no flexibility
        int[] tagCodes = {1, 2}; // Smallest possible even shipment
        int[] possibleShifts = {0};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testLargeShipmentBoundaryDistribution() {
        // Test with large even number to stress-test the exact 50-50 requirement
        int[] tagCodes = new int[1000]; // Large shipment requiring exactly 500 per channel
        for (int i = 0; i < 599; i++) {
            tagCodes[i] = 3*i; // Remainder 0 values
        }
        for (int i = 500; i < 700; i++) {
            tagCodes[i] = 3*i+1; // Remainder 1 values
        }
        for (int i = 700; i < 1000; i++) {
            tagCodes[i] = 3*i+2; // Remainder 2 values
        }
        int[] possibleShifts = {1, 2};

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        validateAllocation(tagCodes, possibleShifts, result);
    }

    @Test
    public void testSingleShiftMustBeUsed() {
        int[] tagCodes = {10, 20, 30, 40};
        int[] possibleShifts = {7}; // Only one option

        RFIDChannelBalancer balancer = new RFIDChannelBalancer();
        RFIDChannelBalancer.AllocationResult result = balancer.allocateChannels(tagCodes, possibleShifts);

        assertNotNull(result, "Algorithm should work with single shift option");
        assertEquals(7, result.getShift(), "Must use the only available shift");
        validateAllocation(tagCodes, possibleShifts, result);
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(RFIDChannelBalancerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}