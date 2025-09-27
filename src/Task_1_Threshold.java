import ij.ImagePlus;
import ij.gui.GenericDialog;
import ij.plugin.filter.PlugInFilter;
import ij.process.Blitter;
import ij.process.ByteProcessor;
import ij.process.FloatProcessor;
import ij.process.ImageProcessor;

public class Task_1_Threshold implements PlugInFilter {
    @Override
    public int setup(String s, ImagePlus imagePlus) {
        return DOES_8G;
    }

    @Override
    public void run(ImageProcessor ip) {


       GenericDialog gd = new GenericDialog("Thresholding");
        gd.addNumericField("Threshold value:", 128, 0);
        gd.addCheckbox("Correct uneven illumination", false);
        gd.showDialog();

        //check if the dialog was canceled
        if (gd.wasCanceled())
            return;

        //get user choices
        int threshold = (int) gd.getNextNumber();
        boolean correct = gd.getNextBoolean();

        //correct illumination if selected
        ImageProcessor ipCopy;
        if (correct) {
            ipCopy = correctIllumination(ip);
        } else {
            ipCopy = ip;
        }
        // threshold the image
        ByteProcessor thresholdedIp = threshold(ipCopy, threshold);
        ImagePlus thresholdedImage = new ImagePlus("Thresholded Image", thresholdedIp);
        thresholdedImage.show();


    }
    //Threshold value processing: set to 255 for more than the threshold, set to 0 for less than 0
    public ByteProcessor threshold(ImageProcessor ip, int threshold) {
        int width = ip.getWidth();
        int height = ip.getHeight();
        ByteProcessor result = new ByteProcessor(width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int value = ip.getPixel(x, y);
                if (value > threshold) {
                    result.putPixel(x, y, 255);  // White（前景）
                } else {
                    result.putPixel(x, y, 0);    // Black（背景）
                }
            }
        }

        return result;
    }

    public ImageProcessor correctIllumination(ImageProcessor ip) {
        // 复制图像并转换为 float 类型，便于处理
        FloatProcessor fp = ip.convertToFloatProcessor();

        // 克隆一份图像用于背景建模
        FloatProcessor background = (FloatProcessor) fp.duplicate();

        // 使用大尺寸的高斯模糊来模拟背景亮度变化
        background.blurGaussian(50);

        // 从原图中减去背景（注意是减法）
        fp.copyBits(background, 0, 0, Blitter.SUBTRACT);

        // 将亮度范围拉伸到 [0, 255]，增强可视性
        fp.resetMinAndMax();

        return fp.convertToByte(true); // 返回 8-bit 的结果
    }

}
