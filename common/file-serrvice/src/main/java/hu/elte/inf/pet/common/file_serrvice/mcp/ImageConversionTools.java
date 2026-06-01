package hu.elte.inf.pet.common.file_serrvice.mcp;

import static org.bytedeco.opencv.global.opencv_imgcodecs.IMREAD_GRAYSCALE;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imread;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imwrite;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import com.personaldatalake.domain.utility.FileUtil;
import hu.elte.inf.pet.common.file_serrvice.service.ImageMergeService;
import hu.elte.inf.pet.common.file_serrvice.service.img.ImagePreprocessingPipeline;
import hu.elte.inf.pet.common.file_serrvice.service.img.ImagePreprocessingStep;
import hu.elte.inf.pet.common.file_serrvice.service.img.preprocessors.SplitImagePreprocessor;

/**
 * MCP Server Tools for Image Conversion
 *
 * These tools are automatically registered with the MCP server via Spring AI.
 * The methods are exposed as callable tools for Claude Desktop.
 */
@Service
public class ImageConversionTools {

	private static final int STREAM_BUFFER_SIZE = 8192;
	private static final Set<String> IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".bmp", ".tiff", ".tif");

	private final ImageMergeService imageMergeService;
	private final ImagePreprocessingPipeline preprocessingPipeline;
	private final SplitImagePreprocessor splitImagePreprocessor;

	public ImageConversionTools(
			final ImageMergeService imageMergeService,
			final ImagePreprocessingPipeline preprocessingPipeline,
			final SplitImagePreprocessor splitImagePreprocessor) {
		this.imageMergeService = imageMergeService;
		this.preprocessingPipeline = preprocessingPipeline;
		this.splitImagePreprocessor = splitImagePreprocessor;
	}

	/**
	 * Merge multiple base64-encoded image files into a single PDF document.
	 *
	 * @param imagePaths     List of absolute paths to base64-encoded image files
	 * @param outputFilename Desired output PDF filename
	 * @return Result message with status
	 */
	@Tool(description = "Merge multiple base64-encoded image files into a single PDF document")
	public String mergeImagesToPdf(
			@ToolParam(description = "List of absolute paths to base64-encoded image files (.b64)") List<String> imagePaths,
			@ToolParam(description = "Desired output PDF filename") String outputFilename) {
		if (imagePaths == null || imagePaths.isEmpty()) {
			return "Error: No image paths provided";
		}

		int count = imagePaths.size();
		byte[][] imageByteArrays = new byte[count][];
		Base64.Decoder decoder = Base64.getDecoder();

		for (int i = 0; i < count; i++) {
			String imagePath = imagePaths.get(i);
			Path path = Path.of(imagePath);

			String validationError = FileUtil.validateReadablePath(path).orNull();
			if (validationError != null) {
				return "Error: " + validationError;
			}

			try {
				String base64Content = Files.readString(path);
				imageByteArrays[i] = decoder.decode(base64Content);
			} catch (IOException e) {
				return "Error: Failed to read file at index " + i + ": " + e.getMessage();
			} catch (IllegalArgumentException e) {
				return "Error: Invalid base64 content in file at index " + i + ": " + imagePath;
			}
		}

		try {
			byte[] pdfData = imageMergeService.mergeImagesToPdf(imageByteArrays);
			Path outputPath = Path.of(outputFilename);
			Files.write(outputPath, pdfData);
			return "Successfully merged " + count + " images into PDF file '"
					+ outputPath.toAbsolutePath() + "'. PDF size: " + pdfData.length + " bytes.";
		} catch (IOException e) {
			return "Error: " + e.getMessage();
		}
	}

	/**
	 * Convert an image file to base64 and save it to /tmp/.
	 *
	 * @param imagePath Absolute path to the image file
	 * @return Absolute path to the saved base64 file
	 */
	@Tool(description = "Convert an image file to base64 encoding and save it to a file in /tmp/. Returns the absolute path to the base64 file.")
	public String imageToBase64(
			@ToolParam(description = "Absolute path to the image file to convert") String imagePath) {
		if (imagePath == null || imagePath.isEmpty()) {
			return "Error: No image path provided";
		}

		Path sourceImage = Path.of(imagePath);
		String validationError = FileUtil.validateReadablePath(sourceImage).orNull();
		if (validationError != null) {
			return "Error: " + validationError;
		}

		String originalFilename = sourceImage.getFileName().toString();
		int dotIndex = originalFilename.lastIndexOf('.');
		String baseName = dotIndex > 0 ? originalFilename.substring(0, dotIndex) : originalFilename;
		String outputFilename = baseName + "_" + Integer.toHexString(ThreadLocalRandom.current().nextInt()) + ".b64";
		Path outputPath = Path.of("/tmp", outputFilename);

		try (InputStream in = Files.newInputStream(sourceImage);
				OutputStream out = Base64.getEncoder().wrap(Files.newOutputStream(outputPath))) {
			byte[] buffer = new byte[STREAM_BUFFER_SIZE];
			int bytesRead;
			while ((bytesRead = in.read(buffer)) != -1) {
				out.write(buffer, 0, bytesRead);
			}
		} catch (IOException e) {
			return "Error: Failed to process image - " + e.getMessage();
		}

		return outputPath.toAbsolutePath().toString();
	}

	/**
	 * Preprocess all images in a directory using the image preprocessing pipeline.
	 * Applies OCR-optimized preprocessing: denoise, deskew, enhance contrast, and binarize.
	 *
	 * @param directoryPath Absolute path to the directory containing images
	 * @param outputSubdir  Subdirectory name for output files (created inside the input directory)
	 * @return Result message with status and count of processed files
	 */
	@Tool(description = "Preprocess all images in a directory for OCR. Applies denoising, deskewing, contrast enhancement, and binarization. Processed images are saved to a subdirectory.")
	public String preprocessImagesInDirectory(
			@ToolParam(description = "Absolute path to the directory containing images") String directoryPath,
			@ToolParam(description = "Subdirectory name for output files (e.g., 'processed')") String outputSubdir) {

		String validationError = FileUtil.validateDirectory(directoryPath).orNull();
		if (validationError != null) {
			return "Error: " + validationError;
		}
		Path inputDir = Path.of(directoryPath);

		Path outputDir = inputDir.resolve(outputSubdir);
		try {
			Files.createDirectories(outputDir);
		} catch (IOException e) {
			return "Error: Failed to create output directory: " + e.getMessage();
		}

		EnumSet<ImagePreprocessingStep> steps = ImagePreprocessingPipeline.ocrPreset();
		int processedCount = 0;
		int errorCount = 0;

		try (Stream<Path> files = Files.list(inputDir)) {
			List<Path> imageFiles = files
					.filter(Files::isRegularFile)
					.filter(this::isImageFile)
					.toList();

			for (Path imageFile : imageFiles) {
				try {
					Mat input = imread(imageFile.toString(), IMREAD_GRAYSCALE);
					if (input.empty()) {
						errorCount++;
						continue;
					}

					Mat processed = preprocessingPipeline.process(input, steps);

					String outputFilename = imageFile.getFileName().toString();
					Path outputPath = outputDir.resolve(outputFilename);
					imwrite(outputPath.toString(), processed);

					input.close();
					processed.close();
					processedCount++;
				} catch (Exception e) {
					errorCount++;
				}
			}
		} catch (IOException e) {
			return "Error: Failed to list directory contents: " + e.getMessage();
		}

		return "Preprocessing complete. Processed: " + processedCount + " images. Errors: " + errorCount
				+ ". Output directory: " + outputDir.toAbsolutePath();
	}

	/**
	 * Split all images in a directory vertically into two halves.
	 * Useful for scanned documents where two pages were scanned together.
	 *
	 * @param directoryPath Absolute path to the directory containing images
	 * @param outputSubdir  Subdirectory name for output files (created inside the input directory)
	 * @return Result message with status and count of processed files
	 */
	@Tool(description = "Split all images in a directory vertically into left and right halves. Useful for scanned documents with two pages per image.")
	public String splitImagesInDirectory(
			@ToolParam(description = "Absolute path to the directory containing images") String directoryPath,
			@ToolParam(description = "Subdirectory name for output files (e.g., 'split')") String outputSubdir) {

		String validationError = FileUtil.validateDirectory(directoryPath).orNull();
		if (validationError != null) {
			return "Error: " + validationError;
		}
		Path inputDir = Path.of(directoryPath);

		Path outputDir = inputDir.resolve(outputSubdir);
		try {
			Files.createDirectories(outputDir);
		} catch (IOException e) {
			return "Error: Failed to create output directory: " + e.getMessage();
		}

		int processedCount = 0;
		int errorCount = 0;

		try (Stream<Path> files = Files.list(inputDir)) {
			List<Path> imageFiles = files
					.filter(Files::isRegularFile)
					.filter(this::isImageFile)
					.toList();

			for (Path imageFile : imageFiles) {
				try {
					Mat input = imread(imageFile.toString());
					if (input.empty()) {
						errorCount++;
						continue;
					}

					List<Mat> halves = splitImagePreprocessor.split(input);

					String filename = imageFile.getFileName().toString();
					int dotIndex = filename.lastIndexOf('.');
					String baseName = dotIndex > 0 ? filename.substring(0, dotIndex) : filename;
					String extension = dotIndex > 0 ? filename.substring(dotIndex) : ".png";

					imwrite(outputDir.resolve(baseName + "_left" + extension).toString(), halves.get(0));
					imwrite(outputDir.resolve(baseName + "_right" + extension).toString(), halves.get(1));

					input.close();
					halves.get(0).close();
					halves.get(1).close();
					processedCount++;
				} catch (Exception e) {
					errorCount++;
				}
			}
		} catch (IOException e) {
			return "Error: Failed to list directory contents: " + e.getMessage();
		}

		return "Split complete. Processed: " + processedCount + " images (created " + (processedCount * 2)
				+ " output files). Errors: " + errorCount + ". Output directory: " + outputDir.toAbsolutePath();
	}

	private boolean isImageFile(Path path) {
		String filename = path.getFileName().toString().toLowerCase();
		return IMAGE_EXTENSIONS.stream().anyMatch(filename::endsWith);
	}
}
