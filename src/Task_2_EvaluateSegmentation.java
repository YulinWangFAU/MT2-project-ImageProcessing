import ij.IJ;
import ij.ImagePlus;
import ij.plugin.filter.PlugInFilter;
import ij.process.ImageProcessor;

public class Task_2_EvaluateSegmentation implements PlugInFilter {
    @Override
    public int setup(String s, ImagePlus imagePlus) {
        return DOES_8G;
    }

    @Override
    public void run(ImageProcessor imageProcessor) {
        // 1. 打开参考图像
        ImagePlus referenceImage = IJ.openImage();
        if (referenceImage == null) {
            IJ.showMessage("Error", "No reference image selected.");
            return;
        }

        ImageProcessor referenceProcessor = referenceImage.getProcessor();
        // 2. 评估分割质量
        EvaluationResult result = evaluateSegmentation(imageProcessor, referenceProcessor);
        if (result == null) {
            IJ.showMessage("Error", "Image dimensions do not match.");
            return;
        }

        // 3. 显示结果
        IJ.showMessage("Segmentation Evaluation",
                "Sensitivity: " + String.format("%.4f", result.getSensitivity()) +
                        "\nSpecificity: " + String.format("%.4f", result.getSpecificity()));
    }

    private EvaluationResult evaluateSegmentation(ImageProcessor seg, ImageProcessor ref) {
        if (seg.getWidth() != ref.getWidth() || seg.getHeight() != ref.getHeight()) {
            return null;
        }

        int TP = 0, TN = 0, FP = 0, FN = 0;

        for (int y = 0; y < seg.getHeight(); y++) {
            for (int x = 0; x < seg.getWidth(); x++) {
                boolean segIsForeground = seg.getPixel(x, y) > 0;
                boolean refIsForeground = ref.getPixel(x, y) > 0;

                if (segIsForeground && refIsForeground) TP++;
                else if (!segIsForeground && !refIsForeground) TN++;
                else if (segIsForeground && !refIsForeground) FP++;
                else if (!segIsForeground && refIsForeground) FN++;
            }
        }

        double sensitivity = (TP + FN) == 0 ? 1.0 : (double) TP / (TP + FN);
        double specificity = (TN + FP) == 0 ? 1.0 : (double) TN / (TN + FP);

        return new EvaluationResult(specificity, sensitivity);

    }
}


class EvaluationResult {
    private double specificity;
    private double sensitivity;

    public EvaluationResult(double specificity, double sensitivity) {
        this.specificity = specificity;
        this.sensitivity = sensitivity;
    }

    public double getSpecificity() {
        return specificity;
    }

    public double getSensitivity() {
        return sensitivity;
    }
}