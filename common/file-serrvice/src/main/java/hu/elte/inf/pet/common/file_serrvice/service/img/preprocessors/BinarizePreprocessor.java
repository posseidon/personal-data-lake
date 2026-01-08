package hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors;

import static org.bytedeco.opencv.global.opencv_imgproc.ADAPTIVE_THRESH_GAUSSIAN_C;
import static org.bytedeco.opencv.global.opencv_imgproc.THRESH_BINARY;
import static org.bytedeco.opencv.global.opencv_imgproc.adaptiveThreshold;

import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.stereotype.Component;

import hu.elte.inf.pet.common.file_serrvice.service.img.ImagePreprocessor;

/**
 * Binarization preprocessor using adaptive thresholding.
 * Converts grayscale image to binary (black and white) for OCR.
 */
@Component
public class BinarizePreprocessor implements ImagePreprocessor {

    private static final int BLOCK_SIZE = 11;
    private static final double C = 2;

    @Override
    public Mat process(Mat input) {
        Mat result = new Mat();
        adaptiveThreshold(input, result, 255, ADAPTIVE_THRESH_GAUSSIAN_C, THRESH_BINARY, BLOCK_SIZE, C);
        return result;
    }
}
