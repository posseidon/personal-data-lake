package hu.elte.inf.pet.common.file_serrvice.service.img;

/**
 * Enum defining available image preprocessing steps for OCR optimization.
 * The order in this enum reflects the recommended processing order.
 */
public enum ImagePreprocessingStep {
    /**
     * Remove noise using fastNlMeansDenoising or morphological operations.
     * Should be applied early to prevent noise amplification.
     */
    DENOISE,

    /**
     * Correct skewed/rotated images using Hough line detection.
     * Best applied after denoising for accurate line detection.
     */
    DESKEW,

    /**
     * Remove black borders and edges by detecting the main content area.
     * Applied after deskewing to ensure proper contour detection.
     */
    REMOVE_BORDERS,

    /**
     * Enhance contrast using histogram equalization or CLAHE.
     * Applied before binarization to improve threshold selection.
     */
    ENHANCE_CONTRAST,

    /**
     * Convert to binary (black/white) using adaptive thresholding or Otsu's method.
     * Typically the final step as it reduces the image to 2 colors.
     */
    BINARIZE,

    /**
     * Split image into two halves vertically.
     * Useful for processing double-page scans.
     */
    SPLIT_VERTICALLY
}
