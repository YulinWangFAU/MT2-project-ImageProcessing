import ij.ImagePlus;
import ij.plugin.filter.PlugInFilter;
import ij.process.ImageProcessor;
import ij.process.FloatProcessor;

public class Task_4_Filters implements PlugInFilter {

    protected int[][] SobelX = {{1,0,-1},{2,0,-2},{1,0,-1}};
    protected int[][] SobelY = {{1,2,1},{0,0,0},{-1,-2,-1}};

    protected int[][] ScharrX = {{47,0,-47},{162,0,-162},{47,0,-47}};
    protected int[][] ScharrY = {{47,162,47},{0,0,0},{-47,-162,-47}};

    protected int[][] PrewittX = {{1,0,-1},{1,0,-1},{1,0,-1}};
    protected int[][] PrewittY = {{1,1,1},{0,0,0},{-1,-1,-1}};

    @Override
    public int setup(String s, ImagePlus imagePlus) {
        return DOES_8G;
    }

    @Override
    public void run(ImageProcessor imageProcessor) {

    }
    // Apply convolution filter using the given kernel
    public FloatProcessor applyFilter(FloatProcessor input, int[][] kernel) {
        int width = input.getWidth();
        int height = input.getHeight();

        FloatProcessor result = new FloatProcessor(width, height);

        // Ignore outermost 1-pixel border to avoid boundary issues
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                float sum = 0;
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        float pixel = input.getf(x + kx, y + ky);
                        sum += kernel[ky + 1][kx + 1] * pixel;
                    }
                }
                result.setf(x, y, sum);
            }
        }
        return result;
    }

    // Compute gradient magnitude from X and Y derivative images
    public FloatProcessor getGradient(FloatProcessor dx, FloatProcessor dy) {
        int width = dx.getWidth();
        int height = dx.getHeight();

        // Check dimensions
        if (dx.getWidth() != dy.getWidth() || dx.getHeight() != dy.getHeight()) {
            throw new IllegalArgumentException("Image sizes do not match.");
        }

        FloatProcessor gradient = new FloatProcessor(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float gx = dx.getf(x, y);
                float gy = dy.getf(x, y);
                float magnitude = (float) Math.sqrt(gx * gx + gy * gy);
                gradient.setf(x, y, magnitude);
            }
        }

        return gradient;
    }
}
