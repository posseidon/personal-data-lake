package hu.elte.inf.pet.common.file_serrvice.service.img;

import org.bytedeco.opencv.opencv_core.Mat;

/**
 * Functional interface for image preprocessing operations.
 * Each implementation represents a single preprocessing step in the pipeline.
 */
@FunctionalInterface
public interface ImagePreprocessor {

    /**
     * Process the input image and return the result.
     * Implementations should not modify the input Mat directly.
     *
     * @param input the input image matrix
     * @return the processed image matrix
     */
    Mat process(Mat input);
}
