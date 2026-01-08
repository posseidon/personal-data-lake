package hu.elte.inf.pet.common.file_serrvice.mcp;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import hu.elte.inf.pet.common.file_serrvice.service.ImageMergeService;
import hu.elte.inf.pet.common.file_serrvice.service.WebScraperService;

/**
 * MCP Server Tools for File Conversion
 *
 * These tools are automatically registered with the MCP server via Spring AI.
 * The methods are exposed as callable tools for Claude Desktop.
 */
@Service
public class FileConversionTools {

	private final ImageMergeService imageMergeService;
	private final WebScraperService webScraperService;

	public FileConversionTools(
			final ImageMergeService imageMergeService,
			final WebScraperService webScraperService) {
		this.imageMergeService = imageMergeService;
		this.webScraperService = webScraperService;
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

			if (!Files.exists(path)) {
				return "Error: Image file does not exist: " + imagePath;
			}
			if (!Files.isReadable(path)) {
				return "Error: Cannot read image file: " + imagePath;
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

	private static final int STREAM_BUFFER_SIZE = 8192;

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
		if (!Files.exists(sourceImage)) {
			return "Error: Image file does not exist: " + imagePath;
		}

		if (!Files.isReadable(sourceImage)) {
			return "Error: Cannot read image file: " + imagePath;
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
	 * Scrape text content from a URL and convert it to PDF.
	 *
	 * @param url            URL to scrape text from
	 * @param outputFilename Desired output PDF filename
	 * @return Result message with status
	 */
	@Tool(description = "Scrape text content from a URL and convert it to a PDF document")
	public String scrapeTextToPdf(
			@ToolParam(description = "URL to scrape text content from") String url,
			@ToolParam(description = "Desired output PDF filename") String outputFilename) {
		if (url == null || url.isEmpty()) {
			return "Error: No URL provided";
		}

		try {
			byte[] pdfData = webScraperService.scrapeText(url).get();

			if (pdfData.length == 0) {
				return "Error: Failed to scrape text content from URL: " + url;
			}

			Path outputPath = Path.of(outputFilename);
			Files.write(outputPath, pdfData);
			return "Successfully scraped text from URL '" + url + "' and saved to PDF file '"
					+ outputPath.toAbsolutePath() + "'. PDF size: " + pdfData.length + " bytes.";
		} catch (Exception e) {
			return "Error: " + e.getMessage();
		}
	}

	/**
	 * Scrape HTML content from a URL and convert it to PDF.
	 *
	 * @param url            URL to scrape HTML from
	 * @param outputFilename Desired output PDF filename
	 * @return Result message with status
	 */
	@Tool(description = "Scrape HTML content from a URL and convert it to a PDF document")
	public String scrapeHtmlToPdf(
			@ToolParam(description = "URL to scrape HTML content from") String url,
			@ToolParam(description = "Desired output PDF filename") String outputFilename) {
		if (url == null || url.isEmpty()) {
			return "Error: No URL provided";
		}

		try {
			byte[] pdfData = webScraperService.scrapeHtml(url).get();

			if (pdfData.length == 0) {
				return "Error: Failed to scrape HTML content from URL: " + url;
			}

			Path outputPath = Path.of(outputFilename);
			Files.write(outputPath, pdfData);
			return "Successfully scraped HTML from URL '" + url + "' and saved to PDF file '"
					+ outputPath.toAbsolutePath() + "'. PDF size: " + pdfData.length + " bytes.";
		} catch (Exception e) {
			return "Error: " + e.getMessage();
		}
	}
}
