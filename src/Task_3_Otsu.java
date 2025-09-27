import ij.ImagePlus;
import ij.plugin.filter.PlugInFilter;
import ij.process.ByteProcessor;
import ij.process.ImageProcessor;

import java.awt.*;

public class Task_3_Otsu implements PlugInFilter {

    @Override
    public int setup(String s, ImagePlus imagePlus) {
        return DOES_8G;
    }

    @Override
    public void run(ImageProcessor imageProcessor) {
        ByteProcessor result = otsuSegmentation(imageProcessor);
        new ImagePlus("Otsu Segmentation", result).show();
    }


    //normalized histogram of the input image
    public double[] getHistogram(ImageProcessor in) {
        double[] hist = new double[256];
        int width = in.getWidth();
        int height = in.getHeight();
        int total = width * height;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int value = in.getPixel(x, y);
                hist[value]++;
            }
        }

        for (int i = 0; i < hist.length; i++) {
            hist[i] /= total; // Normalize
        }
        return hist;
    }
    //Compute P1(theta)
    public double[] getP1(double[] histogram) {
        double[] P1 = new double[256];
        double sum = 0;
        for (int t = 0; t < 256; t++) {
            sum += histogram[t];
            P1[t] = sum;
        }
        return P1;
    }
    //Compute P2(theta)
    public double[] getP2(double[] P1) {
        double[] P2 = new double[256];
        for (int t = 0; t < 256; t++) {
            P2[t] = 1.0 - P1[t];
        }
        return P2;
    }
    //mean intensity of the background
    public double[] getMu1(double[] histogram, double[] P1) {
        double[] mu1 = new double[256];
        double sum = 0;
        for (int t = 0; t < 256; t++) {
            sum += t * histogram[t];
            if (P1[t] > 1e-10) {
                mu1[t] = sum / P1[t];
            } else {
                mu1[t] = 0;
            }
        }
        return mu1;
    }
    //mean intensity of the foreground
    public double[] getMu2(double[] histogram, double[] P2) {
        double[] mu2 = new double[256];
        double sum = 0;
        for (int t = 255; t >= 0; t--) {
            sum += t * histogram[t];
            if (P2[t] > 1e-10) {
                mu2[t] = sum / P2[t];
            } else {
                mu2[t] = 0;
            }
        }
        return mu2;
    }
    //Compute sigma_B^2(theta)
    public double[] getSigmas(double[] P1, double[] P2, double[] mu1, double[] mu2) {
        double[] sigma = new double[256];
        for (int t = 0; t < 256; t++) {
            sigma[t] = P1[t] * P2[t] * Math.pow(mu1[t] - mu2[t], 2);
        }
        return sigma;
    }
    //find max sigma_B^2
    public int getMaximum(double[] sigmas) {
        int maxIndex = 0;
        double maxValue = sigmas[0];
        for (int t = 1; t < sigmas.length; t++) {
            if (sigmas[t] > maxValue) {
                maxValue = sigmas[t];
                maxIndex = t;
            }
        }
        return maxIndex;
    }
    //return  the binary image
    public ByteProcessor otsuSegmentation(ImageProcessor ip) {
        Task_1_Threshold Threshold = new Task_1_Threshold();
        ImageProcessor corrected = Threshold.correctIllumination(ip);

        double[] hist = getHistogram(corrected);
        double[] P1 = getP1(hist);
        double[] P2 = getP2(P1);
        double[] mu1 = getMu1(hist, P1);
        double[] mu2 = getMu2(hist, P2);
        double[] sigma = getSigmas(P1, P2, mu1, mu2);
        int threshold = getMaximum(sigma);

        System.out.println("Otsu Threshold: " + threshold);

        ByteProcessor result = new ByteProcessor(ip.getWidth(), ip.getHeight());
        for (int y = 0; y < ip.getHeight(); y++) {
            for (int x = 0; x < ip.getWidth(); x++) {
                int value = corrected.getPixel(x, y);
                result.set(x, y, value > threshold ? 255 : 0);
            }
        }
        return result;
    }



}
