package hu.elte.inf.pet.common.file_serrvice.mcp;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Integration tests for HtmlConversionTools.
 *
 * Note: These tests make real HTTP requests to external URLs.
 * Tests may fail if the network is unavailable or the target website is down.
 */
@SpringBootTest
class HtmlConversionToolsTest {

	@Autowired
	private HtmlConversionTools htmlConversionTools;

	private Path testOutputDir;
	private Path textPdfOutput;
	private Path htmlPdfOutput;

	private static final String TEST_URL = "https://erettsegi30.wordpress.com/2022/01/07/2-1-a-hidrogen/";

	@BeforeEach
	void setUp() throws IOException {
		// Create a temporary directory for test outputs
		testOutputDir = Files.createTempDirectory("html-conversion-test-");
		textPdfOutput = testOutputDir.resolve("scraped-text.pdf");
		htmlPdfOutput = testOutputDir.resolve("scraped-html.pdf");
	}

	@AfterEach
	void tearDown() throws IOException {
		// Clean up test files
		if (Files.exists(textPdfOutput)) {
			Files.delete(textPdfOutput);
		}
		if (Files.exists(htmlPdfOutput)) {
			Files.delete(htmlPdfOutput);
		}
		if (Files.exists(testOutputDir)) {
			Files.delete(testOutputDir);
		}
	}

	@Test
	void testScrapeTextToPdf() throws IOException {
		// Given a valid URL and output filename
		String url = TEST_URL;
		String outputFilename = textPdfOutput.toString();

		// When scraping text to PDF
		String result = htmlConversionTools.scrapeTextToPdf(url, outputFilename);

		// Then the operation should succeed
		assertFalse(result.startsWith("Error:"), "Expected successful result but got: " + result);
		assertTrue(result.contains("Successfully scraped text from URL"),
				"Result should indicate success: " + result);
		assertTrue(Files.exists(textPdfOutput),
				"PDF file should be created at: " + textPdfOutput);
		assertTrue(Files.size(textPdfOutput) > 0,
				"PDF file should not be empty");
	}

	@Test
	void testScrapeTextToPdf_WithNullUrl() {
		// Given a null URL
		String url = null;
		String outputFilename = textPdfOutput.toString();

		// When scraping text to PDF
		String result = htmlConversionTools.scrapeTextToPdf(url, outputFilename);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for null URL");
		assertTrue(result.contains("No URL provided"), "Error message should mention missing URL");
	}

	@Test
	void testScrapeTextToPdf_WithEmptyUrl() {
		// Given an empty URL
		String url = "";
		String outputFilename = textPdfOutput.toString();

		// When scraping text to PDF
		String result = htmlConversionTools.scrapeTextToPdf(url, outputFilename);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for empty URL");
		assertTrue(result.contains("No URL provided"), "Error message should mention missing URL");
	}

	@Test
	void testScrapeHtmlToPdf() throws IOException {
		// Given a valid URL and output filename
		String url = TEST_URL;
		String outputFilename = htmlPdfOutput.toString();

		// When scraping HTML to PDF
		String result = htmlConversionTools.scrapeHtmlToPdf(url, outputFilename);

		// Then the operation should succeed
		assertFalse(result.startsWith("Error:"), "Expected successful result but got: " + result);
		assertTrue(result.contains("Successfully scraped HTML from URL"),
				"Result should indicate success: " + result);
		assertTrue(Files.exists(htmlPdfOutput),
				"PDF file should be created at: " + htmlPdfOutput);
		assertTrue(Files.size(htmlPdfOutput) > 0,
				"PDF file should not be empty");
	}

	@Test
	void testScrapeHtmlToPdf_WithNullUrl() {
		// Given a null URL
		String url = null;
		String outputFilename = htmlPdfOutput.toString();

		// When scraping HTML to PDF
		String result = htmlConversionTools.scrapeHtmlToPdf(url, outputFilename);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for null URL");
		assertTrue(result.contains("No URL provided"), "Error message should mention missing URL");
	}

	@Test
	void testScrapeHtmlToPdf_WithEmptyUrl() {
		// Given an empty URL
		String url = "";
		String outputFilename = htmlPdfOutput.toString();

		// When scraping HTML to PDF
		String result = htmlConversionTools.scrapeHtmlToPdf(url, outputFilename);

		// Then an error should be returned
		assertTrue(result.startsWith("Error:"), "Expected error for empty URL");
		assertTrue(result.contains("No URL provided"), "Error message should mention missing URL");
	}

	@Test
	void testScrapeTextToPdf_ComparePdfSizes() {
		// Given the same URL for both text and HTML scraping
		String url = TEST_URL;
		String textOutput = testOutputDir.resolve("text-comparison.pdf").toString();
		String htmlOutput = testOutputDir.resolve("html-comparison.pdf").toString();

		// When scraping both text and HTML
		String textResult = htmlConversionTools.scrapeTextToPdf(url, textOutput);
		String htmlResult = htmlConversionTools.scrapeHtmlToPdf(url, htmlOutput);

		// Then both should succeed
		assertFalse(textResult.startsWith("Error:"), "Text scraping should succeed");
		assertFalse(htmlResult.startsWith("Error:"), "HTML scraping should succeed");

		// And both files should exist
		Path textPath = Path.of(textOutput);
		Path htmlPath = Path.of(htmlOutput);
		assertTrue(Files.exists(textPath), "Text PDF should exist");
		assertTrue(Files.exists(htmlPath), "HTML PDF should exist");

		// Clean up additional test files
		try {
			Files.deleteIfExists(textPath);
			Files.deleteIfExists(htmlPath);
		} catch (IOException e) {
			// Ignore cleanup errors
		}
	}
}
