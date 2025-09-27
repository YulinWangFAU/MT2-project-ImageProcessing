//import ij.*;
//import ij.gui.GenericDialog;
//import ij.plugin.filter.PlugInFilter;
//import ij.process.FloatProcessor;
//import ij.process.ImageProcessor;
//
//public class Task_4_EdgeDetection implements PlugInFilter {
//    private ImagePlus imp;
//
//    @Override
//    public int setup(String arg, ImagePlus imp) {
//        this.imp = imp;
//        return DOES_8G;
//    }
//
//    @Override
//    public void run(ImageProcessor ip) {
//        // 创建弹出对话框
//        String[] filters = {"Sobel", "Scharr", "Prewitt"};
//        GenericDialog gd = new GenericDialog("Select Filter");
//        gd.addChoice("Edge Filter:", filters, filters[0]);
//        gd.showDialog();
//
//        if (gd.wasCanceled()) {
//            return;
//        }
//
//        int choice = gd.getNextChoiceIndex();
//
//        // 获取选中的滤波器核
//        Task_4_Filters helper = new Task_4_Filters();
//        int[][] kernelX, kernelY;
//        switch (choice) {
//            case 0:
//                kernelX = helper.SobelX;
//                kernelY = helper.SobelY;
//                break;
//            case 1:
//                kernelX = helper.ScharrX;
//                kernelY = helper.ScharrY;
//                break;
//            case 2:
//                kernelX = helper.PrewittX;
//                kernelY = helper.PrewittY;
//                break;
//            default:
//                IJ.error("Invalid filter choice.");
//                return;
//        }
//
//        // 转为 FloatProcessor
//        FloatProcessor fip = ip.convertToFloatProcessor();
//
//        // 卷积操作
//        FloatProcessor dx = helper.applyFilter(fip, kernelX);
//        FloatProcessor dy = helper.applyFilter(fip, kernelY);
//
//        // 计算梯度图像
//        FloatProcessor gradient = helper.getGradient(dx, dy);
//
//        // 显示图像
//        new ImagePlus("Edge Detection Result", gradient).show();
//    }
//}
import ij.ImagePlus;
import ij.gui.GenericDialog;
import ij.plugin.filter.PlugInFilter;
import ij.process.FloatProcessor;
import ij.process.ImageProcessor;

public class Task_4_EdgeDetection implements PlugInFilter {

    private ImagePlus imp;

    @Override
    public int setup(String arg, ImagePlus imp) {
        this.imp = imp;
        return DOES_8G;
    }

    @Override
    public void run(ImageProcessor ip) {
        // Step 1: Show filter selection dialog
        String[] filters = {"Sobel", "Scharr", "Prewitt"};
        GenericDialog gd = new GenericDialog("Choose Edge Detection Filter");
        gd.addChoice("Filter", filters, filters[0]);
        gd.showDialog();

        // Step 2: If user cancels, terminate
        if (gd.wasCanceled()) return;

        // Step 3: Get selected filter index
        int choiceIndex = gd.getNextChoiceIndex();

        // Step 4: Get corresponding kernels from Task_4_Filters
        Task_4_Filters kernels = new Task_4_Filters();
        int[][] kernelX = null;
        int[][] kernelY = null;

        if (choiceIndex == 0) {
            kernelX = kernels.SobelX;
            kernelY = kernels.SobelY;
        } else if (choiceIndex == 1) {
            kernelX = kernels.ScharrX;
            kernelY = kernels.ScharrY;
        } else if (choiceIndex == 2) {
            kernelX = kernels.PrewittX;
            kernelY = kernels.PrewittY;
        }

        // Step 5: Convert input image to float processor
        FloatProcessor fp = ip.convertToFloatProcessor();

        // Step 6: Apply kernels in X and Y direction
        FloatProcessor gradX = kernels.applyFilter(fp, kernelX);
        FloatProcessor gradY = kernels.applyFilter(fp, kernelY);

        // Step 7: Compute gradient magnitude
        FloatProcessor gradient = kernels.getGradient(gradX, gradY);

        // Step 8: Show result
        new ImagePlus("Edge Detection Result - " + filters[choiceIndex], gradient).show();
    }
}
