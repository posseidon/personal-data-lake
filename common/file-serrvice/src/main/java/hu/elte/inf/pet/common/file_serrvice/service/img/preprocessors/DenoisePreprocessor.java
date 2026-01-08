package hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors;

import static org.bytedeco.opencv.global.opencv_photo.fastNlMeansDenoising;

import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.stereotype.Component;

import hu.elte.inf.pet.common.file_serrvice.service.img.ImagePreprocessor;

/**
 * Denoising preprocessor using OpenCV's fastNlMeansDenoising.
 * Removes noise while preserving edges.
 */
@Component
public class DenoisePreprocessor implements ImagePreprocessor {

    private static final float FILTER_STRENGTH = 10.0f;
    private static final int TEMPLATE_WINDOW_SIZE = 7;
    private static final int SEARCH_WINDOW_SIZE = 21;

    @Override
    public Mat process(Mat input) {
        Mat result = new Mat();
        fastNlMeansDenoising(input, result, FILTER_STRENGTH, TEMPLATE_WINDOW_SIZE, SEARCH_WINDOW_SIZE);
        return result;
    }
}
