package hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors;

import static org.bytedeco.opencv.global.opencv_imgproc.createCLAHE;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Size;
import org.bytedeco.opencv.opencv_imgproc.CLAHE;
import org.springframework.stereotype.Component;

import hu.elte.inf.pet.common.file_serrvice.service.img.ImagePreprocessor;

/**
 * Contrast enhancement preprocessor using CLAHE (Contrast Limited Adaptive Histogram Equalization).
 * Improves local contrast while limiting noise amplification.
 */
@Component
public class EnhanceContrastPreprocessor implements ImagePreprocessor {

    private static final double CLIP_LIMIT = 2.0;
    private static final int TILE_SIZE = 8;

    @Override
    public Mat process(Mat input) {
        Mat result = new Mat();

        try (CLAHE clahe = createCLAHE(CLIP_LIMIT, new Size(TILE_SIZE, TILE_SIZE))) {
            clahe.apply(input, result);
        }

        return result;
    }
}
