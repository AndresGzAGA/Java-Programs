public class ImageTileHarmonizer {
    public static long[] harmonize(long width, long height) {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("Dimensions must be non-negative");
        }

        if (width == 0 || height == 0) {
            return new long[]{Math.max(width, height), 0};
        }

        long steps = 0;
        while (width != height) {
            if (width > height) {
                width = width - height;
            } else {
                height = height - width;
            }
            steps++;
        }

        return new long[]{width, steps};
    }
}

