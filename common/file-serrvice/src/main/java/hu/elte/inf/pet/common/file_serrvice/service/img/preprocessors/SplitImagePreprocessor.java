package hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors;

import java.util.ArrayList;
import java.util.List;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Rect;
import org.springframework.stereotype.Component;

/**
 * Splits an image vertically into two halves (left and right).
 * Useful when a scanned image contains two pages of content side by side.
 */
@Component
public class SplitImagePreprocessor {

    private static final double ASPECT_RATIO_THRESHOLD = 1.4;

    /**
     * Splits the image vertically into two halves.
     *
     * @param input The input image
     * @return List containing left half and right half of the image
     */
    public List<Mat> split(Mat input) {
        List<Mat> result = new ArrayList<>(2);

        int width = input.cols();
        int height = input.rows();
        int halfWidth = width / 2;

        // Left half
        Rect leftRect = new Rect(0, 0, halfWidth, height);
        Mat leftHalf = new Mat(input, leftRect).clone();

        // Right half
        Rect rightRect = new Rect(halfWidth, 0, width - halfWidth, height);
        Mat rightHalf = new Mat(input, rightRect).clone();

        leftRect.close();
        rightRect.close();

        result.add(leftHalf);
        result.add(rightHalf);

        return result;
    }

    /**
     * Checks if the image should likely be split based on aspect ratio.
     * Images with width/height ratio >= threshold are considered to contain two pages.
     *
     * @param input The input image
     * @return true if the aspect ratio suggests two pages side by side
     */
    public boolean shouldSplit(Mat input) {
        double aspectRatio = (double) input.cols() / input.rows();
        return aspectRatio >= ASPECT_RATIO_THRESHOLD;
    }

    /**
     * Conditionally splits the image if it appears to contain two pages.
     * If the image doesn't need splitting, returns a list with just the original image (cloned).
     *
     * @param input The input image
     * @return List of images (either 1 or 2 depending on whether split was needed)
     */
    public List<Mat> splitIfNeeded(Mat input) {
        if (shouldSplit(input)) {
            return split(input);
        }
        List<Mat> result = new ArrayList<>(1);
        result.add(input.clone());
        return result;
    }
}
