package hu.elte.inf.pet.common.file_serrvice.service.img;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.stereotype.Service;

import hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors.BinarizePreprocessor;
import hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors.DenoisePreprocessor;
import hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors.DeskewPreprocessor;
import hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors.EnhanceContrastPreprocessor;
import hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors.RemoveBordersPreprocessor;

/**
 * Pipeline service that chains image preprocessing steps based on
 * configuration.
 * Uses the Pipeline pattern to apply a sequence of transformations.
 */
@Service
public class ImagePreprocessingPipeline {

    /**
     * Optimal processing order for OCR preprocessing.
     * Order matters: denoise first to prevent noise amplification,
     * binarize last as it reduces to 2 colors.
     */
    private static final List<ImagePreprocessingStep> PROCESSING_ORDER = List.of(
            ImagePreprocessingStep.DENOISE,
            ImagePreprocessingStep.DESKEW,
            ImagePreprocessingStep.REMOVE_BORDERS,
            ImagePreprocessingStep.ENHANCE_CONTRAST,
            ImagePreprocessingStep.BINARIZE);

    private final Map<ImagePreprocessingStep, ImagePreprocessor> processors;

    public ImagePreprocessingPipeline(
            DenoisePreprocessor denoisePreprocessor,
            DeskewPreprocessor deskewPreprocessor,
            RemoveBordersPreprocessor removeBordersPreprocessor,
            EnhanceContrastPreprocessor enhanceContrastPreprocessor,
            BinarizePreprocessor binarizePreprocessor) {

        this.processors = new EnumMap<>(ImagePreprocessingStep.class);
        this.processors.put(ImagePreprocessingStep.DENOISE, denoisePreprocessor);
        this.processors.put(ImagePreprocessingStep.DESKEW, deskewPreprocessor);
        this.processors.put(ImagePreprocessingStep.REMOVE_BORDERS, removeBordersPreprocessor);
        this.processors.put(ImagePreprocessingStep.ENHANCE_CONTRAST, enhanceContrastPreprocessor);
        this.processors.put(ImagePreprocessingStep.BINARIZE, binarizePreprocessor);
    }

    /**
     * Process an image through the pipeline with the specified preprocessing steps.
     *
     * @param input the input image matrix (grayscale)
     * @param steps the set of preprocessing steps to apply
     * @return the processed image matrix
     */
    public Mat process(Mat input, EnumSet<ImagePreprocessingStep> steps) {
        if (steps.isEmpty()) {
            return input.clone();
        }

        Mat current = input;
        Mat previous = null;

        for (ImagePreprocessingStep step : PROCESSING_ORDER) {
            if (steps.contains(step)) {
                ImagePreprocessor processor = processors.get(step);
                Mat processed = processor.process(current);

                // Release intermediate results to prevent memory leaks
                if (previous != null) {
                    previous.close();
                }
                previous = current;
                current = processed;
            }
        }

        // Don't close the input if it was never processed
        if (previous != null && previous != input) {
            previous.close();
        }

        return current;
    }

    /**
     * Process an image with all available preprocessing steps.
     *
     * @param input the input image matrix (grayscale)
     * @return the processed image matrix
     */
    public Mat processAll(Mat input) {
        return process(input, EnumSet.allOf(ImagePreprocessingStep.class));
    }

    /**
     * Create a standard preprocessing configuration for OCR.
     * Includes: denoise, deskew, enhance contrast, and binarize.
     *
     * @return EnumSet with standard OCR preprocessing steps
     */
    public static EnumSet<ImagePreprocessingStep> ocrPreset() {
        return EnumSet.of(
                // ImagePreprocessingStep.BINARIZE,
                // ImagePreprocessingStep.DESKEW,
                ImagePreprocessingStep.DENOISE,
                ImagePreprocessingStep.REMOVE_BORDERS,
                ImagePreprocessingStep.ENHANCE_CONTRAST);
    }

    /**
     * Create a minimal preprocessing configuration.
     * Includes: enhance contrast and binarize only.
     *
     * @return EnumSet with minimal preprocessing steps
     */
    public static EnumSet<ImagePreprocessingStep> minimalPreset() {
        return EnumSet.of(
                ImagePreprocessingStep.ENHANCE_CONTRAST,
                ImagePreprocessingStep.BINARIZE);
    }
}
