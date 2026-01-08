package hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors;

import static org.bytedeco.opencv.global.opencv_imgproc.CHAIN_APPROX_SIMPLE;
import static org.bytedeco.opencv.global.opencv_imgproc.RETR_EXTERNAL;
import static org.bytedeco.opencv.global.opencv_imgproc.THRESH_BINARY_INV;
import static org.bytedeco.opencv.global.opencv_imgproc.THRESH_OTSU;
import static org.bytedeco.opencv.global.opencv_imgproc.boundingRect;
import static org.bytedeco.opencv.global.opencv_imgproc.contourArea;
import static org.bytedeco.opencv.global.opencv_imgproc.findContours;
import static org.bytedeco.opencv.global.opencv_imgproc.threshold;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.MatVector;
import org.bytedeco.opencv.opencv_core.Rect;
import org.springframework.stereotype.Component;

import hu.elte.inf.pet.common.file_serrvice.service.img.ImagePreprocessor;

/**
 * Border removal preprocessor using contour detection.
 * Finds the largest contour (main content area) and crops to its bounding rectangle.
 */
@Component
public class RemoveBordersPreprocessor implements ImagePreprocessor {

    private static final int MARGIN = 5;
    private static final double MIN_AREA_RATIO = 0.1;

    @Override
    public Mat process(Mat input) {
        // Apply threshold to create binary image for contour detection
        Mat binary = new Mat();
        threshold(input, binary, 0, 255, THRESH_BINARY_INV | THRESH_OTSU);

        // Find contours
        MatVector contours = new MatVector();
        Mat hierarchy = new Mat();
        findContours(binary, contours, hierarchy, RETR_EXTERNAL, CHAIN_APPROX_SIMPLE);

        if (contours.empty()) {
            binary.close();
            hierarchy.close();
            contours.close();
            return input.clone();
        }

        // Find the bounding rectangle that encompasses all significant contours
        Rect boundingRect = findContentBoundingRect(contours, input.cols(), input.rows());

        binary.close();
        hierarchy.close();
        contours.close();

        if (boundingRect == null) {
            return input.clone();
        }

        // Add margin and ensure bounds
        int x = Math.max(0, boundingRect.x() - MARGIN);
        int y = Math.max(0, boundingRect.y() - MARGIN);
        int width = Math.min(input.cols() - x, boundingRect.width() + 2 * MARGIN);
        int height = Math.min(input.rows() - y, boundingRect.height() + 2 * MARGIN);

        Rect cropRect = new Rect(x, y, width, height);
        Mat result = new Mat(input, cropRect);
        Mat cloned = result.clone();

        boundingRect.close();
        cropRect.close();

        return cloned;
    }

    private Rect findContentBoundingRect(MatVector contours, int imageWidth, int imageHeight) {
        double imageArea = imageWidth * imageHeight;
        double minArea = imageArea * MIN_AREA_RATIO;

        int minX = imageWidth;
        int minY = imageHeight;
        int maxX = 0;
        int maxY = 0;
        boolean found = false;

        for (long i = 0; i < contours.size(); i++) {
            Mat contour = contours.get(i);
            double area = contourArea(contour);

            if (area >= minArea) {
                Rect rect = boundingRect(contour);
                minX = Math.min(minX, rect.x());
                minY = Math.min(minY, rect.y());
                maxX = Math.max(maxX, rect.x() + rect.width());
                maxY = Math.max(maxY, rect.y() + rect.height());
                found = true;
                rect.close();
            }
        }

        if (!found) {
            return null;
        }

        return new Rect(minX, minY, maxX - minX, maxY - minY);
    }
}
