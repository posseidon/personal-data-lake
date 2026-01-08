package hu.elte.inf.pet.common.file_serrvice.mcp;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Integration tests for ImageConversionTools.
 */
@SpringBootTest
class ImageConversionToolsTest {

	@Autowired
	private ImageConversionTools imageConversionTools;

	private Path testOutputDir;
	private Path testImageFile;
	private Path pdfOutput;

	@BeforeEach
	void setUp() throws IOException {
		// Create a temporary directory for test outputs
		testOutputDir = Files.createTempDirectory("image-conversion-test-");
		testImageFile = testOutputDir.resolve("test-image.png");
		pdfOutput = testOutputDir.resolve("merged.pdf");

		// Create a minimal valid PNG image (1x1 red pixel)
		byte[] minimalPng = createMinimalPng();
		Files.write(testImageFile, minimalPng);
	}

	@AfterEach
	void tearDown() throws IOException {
		// Clean up test files
		Files.deleteIfExists(pdfOutput);
		Files.deleteIfExists(testImageFile);
		// Clean up any .b64 files in /tmp that we created
		Files.list(Path.of("/tmp"))
				.filter(p -> p.getFileName().toString().startsWith("test-image"))
				.filter(p -> p.getFileName().toString().endsWith(".b64"))
				.forEach(p -> {
					try {
						Files.deleteIfExists(p);
					} catch (IOException e) {
						// Ignore cleanup errors
					}
				});
		Files.deleteIfExists(testOutputDir);
	}

	/**
	 * Creates a minimal valid 1x1 PNG image.
	 */
	private byte[] createMinimalPng() {
		// Minimal valid 1x1 red PNG
		return new byte[] {
				(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, // PNG signature
				0x00, 0x00, 0x00, 0x0D, // IHDR length
				0x49, 0x48, 0x44, 0x52, // IHDR
				0x00, 0x00, 0x00, 0x01, // width = 1
				0x00, 0x00, 0x00, 0x01, // height = 1
				0x08, 0x02, // bit depth = 8, color type = RGB
				0x00, 0x00, 0x00, // compression, filter, interlace
				(byte) 0x90, 0x77, 0x53, (byte) 0xDE, // CRC
				0x00, 0x00, 0x00, 0x0C, // IDAT length
				0x49, 0x44, 0x41, 0x54, // IDAT
				0x08, (byte) 0xD7, 0x63, (byte) 0xF8, (byte) 0xCF, (byte) 0xC0, 0x00, 0x00, // compressed data
				0x00, 0x03, 0x00, 0x01, // CRC part
				(byte) 0x00, 0x05, (byte) 0xDC, (byte) 0xD2, // CRC part (fixed)
				0x00, 0x00, 0x00, 0x00, // IEND length
				0x49, 0x45, 0x4E, 0x44, // IEND
				(byte) 0xAE, 0x42, 0x60, (byte) 0x82 // CRC
		};
	}

	@Test
	void testImageToBase64() throws IOException {
		// Given a valid image file
		String imagePath = testImageFile.toString();

		// When converting to base64
		String result = imageConversionTools.imageToBase64(imagePath);

		// Then the operation should succeed and return a path
		assertFalse(result.startsWith("Error:"), "Expected successful result but got: " + result);
		assertTrue(result.startsWith("/tmp/"), "Result should be a path in /tmp: " + result);
		assertTrue(result.endsWith(".b64"), "Result should end with .b64: " + result);

		// And the file should exist and contain valid base64
		Path base64Path = Path.of(result);
		assertTrue(Files.exists(base64Path), "Base64 file should exist at: " + result);
		assertTrue(Files.size(base64Path) > 0, "Base64 file should not be empty");

		// Verify it's valid base64 by decoding it
		String base64Content = Files.readString(base64Path);
		byte[] decoded = Base64.getDecoder().decode(base64Content);
		assertTrue(decoded.length > 0, "Decoded content should not be empty");
	}

	@Test
	void testImageToBase64_WithNullPath() {
		// Given a null path
		String imagePath = null;

		// When converting to base64
		String result = imageConversionTools.imageToBase64(imagePath);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for null path");
		assertTrue(result.contains("No image path provided"), "Error message should mention missing path");
	}

	@Test
	void testImageToBase64_WithEmptyPath() {
		// Given an empty path
		String imagePath = "";

		// When converting to base64
		String result = imageConversionTools.imageToBase64(imagePath);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for empty path");
		assertTrue(result.contains("No image path provided"), "Error message should mention missing path");
	}

	@Test
	void testImageToBase64_WithNonExistentFile() {
		// Given a path to a non-existent file
		String imagePath = "/tmp/non-existent-image-12345.png";

		// When converting to base64
		String result = imageConversionTools.imageToBase64(imagePath);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for non-existent file");
		assertTrue(result.contains("does not exist"), "Error message should mention file doesn't exist");
	}

	@Test
	void testMergeImagesToPdf_WithNullList() {
		// Given a null list
		List<String> imagePaths = null;
		String outputFilename = pdfOutput.toString();

		// When merging images
		String result = imageConversionTools.mergeImagesToPdf(imagePaths, outputFilename);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for null list");
		assertTrue(result.contains("No image paths provided"), "Error message should mention missing paths");
	}

	@Test
	void testMergeImagesToPdf_WithEmptyList() {
		// Given an empty list
		List<String> imagePaths = List.of();
		String outputFilename = pdfOutput.toString();

		// When merging images
		String result = imageConversionTools.mergeImagesToPdf(imagePaths, outputFilename);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for empty list");
		assertTrue(result.contains("No image paths provided"), "Error message should mention missing paths");
	}

	@Test
	void testMergeImagesToPdf_WithNonExistentFile() {
		// Given a list with a non-existent file
		List<String> imagePaths = List.of("/tmp/non-existent-image-12345.b64");
		String outputFilename = pdfOutput.toString();

		// When merging images
		String result = imageConversionTools.mergeImagesToPdf(imagePaths, outputFilename);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for non-existent file");
		assertTrue(result.contains("does not exist"), "Error message should mention file doesn't exist");
	}

	@Test
	void testMergeImagesToPdf_WithInvalidBase64Format() throws IOException {
		// Given a file with invalid base64 format (not valid base64)
		Path invalidBase64File = testOutputDir.resolve("invalid.b64");
		Files.writeString(invalidBase64File, "!!!not-valid-base64!!!");

		// When merging with invalid base64 format
		List<String> imagePaths = List.of(invalidBase64File.toString());
		String outputFilename = pdfOutput.toString();
		String result = imageConversionTools.mergeImagesToPdf(imagePaths, outputFilename);

		// Then an error should be returned (invalid base64)
		assertTrue(result.startsWith("Error:"), "Expected error for invalid base64 format");
		assertTrue(result.contains("Invalid base64"), "Error message should mention invalid base64");

		// Cleanup
		Files.deleteIfExists(invalidBase64File);
	}
}
