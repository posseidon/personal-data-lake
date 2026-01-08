package hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors;

import static org.bytedeco.opencv.global.opencv_core.BORDER_REPLICATE;
import static org.bytedeco.opencv.global.opencv_imgproc.Canny;
import static org.bytedeco.opencv.global.opencv_imgproc.HoughLinesP;
import static org.bytedeco.opencv.global.opencv_imgproc.INTER_LINEAR;
import static org.bytedeco.opencv.global.opencv_imgproc.getRotationMatrix2D;
import static org.bytedeco.opencv.global.opencv_imgproc.warpAffine;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Point2f;
import org.bytedeco.opencv.opencv_core.Scalar;
import org.bytedeco.opencv.opencv_core.Size;
import org.bytedeco.opencv.opencv_imgproc.Vec4iVector;
import org.springframework.stereotype.Component;

import hu.elte.inf.pet.common.file_serrvice.service.img.ImagePreprocessor;

/**
 * Deskewing preprocessor using Hough Line detection.
 * Detects the dominant angle of lines and rotates to correct skew.
 */
@Component
public class DeskewPreprocessor implements ImagePreprocessor {

    private static final double MAX_SKEW_ANGLE = 45.0;

    @Override
    public Mat process(Mat input) {
        // Detect edges for line detection
        Mat edges = new Mat();
        Canny(input, edges, 50, 150, 3, false);

        // Detect lines using probabilistic Hough transform
        Vec4iVector lines = new Vec4iVector();
        HoughLinesP(edges, lines, 1, Math.PI / 180, 100, 100, 10);

        if (lines.empty() || lines.size() == 0) {
            edges.close();
            lines.close();
            return input.clone();
        }

        // Calculate the dominant angle from detected lines
        double angle = calculateDominantAngle(lines);

        edges.close();
        lines.close();

        // Skip rotation if angle is negligible or too extreme
        if (Math.abs(angle) < 0.1 || Math.abs(angle) > MAX_SKEW_ANGLE) {
            return input.clone();
        }

        return rotateImage(input, angle);
    }

    private double calculateDominantAngle(Vec4iVector lines) {
        double totalAngle = 0;
        int count = 0;

        for (long i = 0; i < lines.size(); i++) {
            // Get pointer to line data (4 consecutive ints: x1, y1, x2, y2)
            var linePtr = lines.get(i);
            int x1 = linePtr.get(0);
            int y1 = linePtr.get(1);
            int x2 = linePtr.get(2);
            int y2 = linePtr.get(3);

            double angle = Math.toDegrees(Math.atan2(y2 - y1, x2 - x1));

            // Normalize angle to [-45, 45] range for text lines
            if (angle < -45) {
                angle += 90;
            } else if (angle > 45) {
                angle -= 90;
            }

            totalAngle += angle;
            count++;
        }

        return count > 0 ? totalAngle / count : 0;
    }

    private Mat rotateImage(Mat input, double angle) {
        Point2f center = new Point2f(input.cols() / 2.0f, input.rows() / 2.0f);
        Mat rotationMatrix = getRotationMatrix2D(center, angle, 1.0);

        Mat result = new Mat();
        warpAffine(input, result, rotationMatrix,
                new Size(input.cols(), input.rows()),
                INTER_LINEAR,
                BORDER_REPLICATE,
                new Scalar(255, 255, 255, 0));

        rotationMatrix.close();
        center.close();
        return result;
    }
}
