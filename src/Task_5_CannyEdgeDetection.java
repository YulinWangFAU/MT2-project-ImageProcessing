import ij.ImagePlus;
import ij.plugin.filter.PlugInFilter;
import ij.process.ByteProcessor;
import ij.process.ImageProcessor;
import ij.gui.GenericDialog;
import ij.process.FloatProcessor;

public class Task_5_CannyEdgeDetection implements PlugInFilter {

    @Override
    public void run(ImageProcessor imageProcessor) {
        int[][] SobelX = {{1,0,-1},{2,0,-2},{1,0,-1}};
        int[][] SobelY = {{1,2,1},{0,0,0},{-1,-2,-1}};

        GenericDialog gd = new GenericDialog("Canny Edge Detection");
        gd.addNumericField("Upper Threshold (%)", 20, 0);
        gd.addNumericField("Lower Threshold (%)", 10, 0);
        gd.showDialog();
        if (gd.wasCanceled()) return;

        int upper = (int) gd.getNextNumber();
        int lower = (int) gd.getNextNumber();

        FloatProcessor blurred = (FloatProcessor) imageProcessor.convertToFloat();
        blurred.blurGaussian(2);

        FloatProcessor gx = applyKernel(blurred, SobelX);
        FloatProcessor gy = applyKernel(blurred, SobelY);

        FloatProcessor magnitude = new FloatProcessor(imageProcessor.getWidth(), imageProcessor.getHeight());
        for (int y = 0; y < imageProcessor.getHeight(); y++) {
            for (int x = 0; x < imageProcessor.getWidth(); x++) {
                float dx = gx.getf(x, y);
                float dy = gy.getf(x, y);
                magnitude.setf(x, y, (float) Math.hypot(dx, dy));
            }
        }

        ByteProcessor dir = getDir(gx, gy);
        FloatProcessor suppressed = nonMaxSuppress(magnitude, dir);
        ByteProcessor edges = hysteresisThreshold(suppressed, upper, lower);

        new ImagePlus("Canny Edges", edges).show();
    }

    public FloatProcessor applyKernel(FloatProcessor ip, int[][] kernel) {
        FloatProcessor result = new FloatProcessor(ip.getWidth(), ip.getHeight());
        for (int y = 1; y < ip.getHeight() - 1; y++) {
            for (int x = 1; x < ip.getWidth() - 1; x++) {
                float sum = 0;
                for (int j = -1; j <= 1; j++) {
                    for (int i = -1; i <= 1; i++) {
                        sum += ip.getf(x + i, y + j) * kernel[j + 1][i + 1];
                    }
                }
                result.setf(x, y, sum);
            }
        }
        return result;
    }

    public ByteProcessor getDir(FloatProcessor gx, FloatProcessor gy) {
        ByteProcessor dir = new ByteProcessor(gx.getWidth(), gx.getHeight());
        for (int y = 0; y < gx.getHeight(); y++) {
            for (int x = 0; x < gx.getWidth(); x++) {
                float dx = gx.getf(x, y);
                float dy = gy.getf(x, y);
                double theta = Math.toDegrees(Math.atan2(-dy, dx));
                if (theta < 0) theta += 180;
                int angle;
                if ((theta >= 0 && theta < 22.5) || (theta >= 157.5 && theta <= 180)) angle = 0;
                else if (theta >= 22.5 && theta < 67.5) angle = 45;
                else if (theta >= 67.5 && theta < 112.5) angle = 90;
                else angle = 135;
                dir.set(x, y, angle);
            }
        }
        return dir;
    }

    public FloatProcessor nonMaxSuppress(FloatProcessor mag, ByteProcessor dir) {
        FloatProcessor result = new FloatProcessor(mag.getWidth(), mag.getHeight());
        for (int y = 1; y < mag.getHeight() - 1; y++) {
            for (int x = 1; x < mag.getWidth() - 1; x++) {
                float current = mag.getf(x, y);
                int angle = dir.get(x, y);
                float n1 = 0, n2 = 0;
                switch (angle) {
                    case 0:
                        n1 = mag.getf(x - 1, y);
                        n2 = mag.getf(x + 1, y);
                        break;
                    case 45:
                        n1 = mag.getf(x - 1, y + 1);
                        n2 = mag.getf(x + 1, y - 1);
                        break;
                    case 90:
                        n1 = mag.getf(x, y - 1);
                        n2 = mag.getf(x, y + 1);
                        break;
                    case 135:
                        n1 = mag.getf(x - 1, y - 1);
                        n2 = mag.getf(x + 1, y + 1);
                        break;
                }
                if (current >= n1 && current >= n2) result.setf(x, y, current);
                else result.setf(x, y, 0);
            }
        }
        return result;
    }


    public ByteProcessor hysteresisThreshold(FloatProcessor in, int upper, int lower) {
        double maxVal = in.getMax();
        float tHigh = (float)(maxVal * upper / 100.0);
        float tLow  = (float)(maxVal * lower / 100.0);
        ByteProcessor out = new ByteProcessor(in.getWidth(), in.getHeight());

        for (int y = 0; y < in.getHeight(); y++) {
            for (int x = 0; x < in.getWidth(); x++) {
                float value = in.getf(x, y);
                if (value >= tHigh) out.set(x, y, 255);
                else if (value >= tLow) out.set(x, y, 128);
            }
        }

        boolean changed;
        do {
            changed = false;
            for (int y = 1; y < in.getHeight() - 1; y++) {
                for (int x = 1; x < in.getWidth() - 1; x++) {
                    if (out.get(x, y) == 128 && hasNeighbours(out, x, y)) {
                        out.set(x, y, 255);
                        changed = true;
                    }
                }
            }
        } while (changed);

        for (int y = 0; y < in.getHeight(); y++) {
            for (int x = 0; x < in.getWidth(); x++) {
                if (out.get(x, y) == 128) out.set(x, y, 0);
            }
        }

        return out;
    }


    public boolean hasNeighbours(ByteProcessor BP, int x, int y ){
        int count = (BP.getPixel(x+1,y)+BP.getPixel(x-1,y)+BP.getPixel(x,y+1)+BP.getPixel(x,y-1)+BP.getPixel(x+1,y+1)+
                BP.getPixel(x-1,y-1)+BP.getPixel(x-1,y+1)+BP.getPixel(x+1,y-1));
        count/=255;
        return (count>0) ;
    }


    @Override
    public int setup(String s, ImagePlus imagePlus) {
        return DOES_8G;
    }
}
