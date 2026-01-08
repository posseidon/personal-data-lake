package hu.elte.inf.pet.common.file_serrvice.mcp;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import hu.elte.inf.pet.common.file_serrvice.service.WebScraperService;

/**
 * MCP Server Tools for HTML/Web Scraping Conversion
 *
 * These tools are automatically registered with the MCP server via Spring AI.
 * The methods are exposed as callable tools for Claude Desktop.
 */
@Service
public class HtmlConversionTools {

	private final WebScraperService webScraperService;

	public HtmlConversionTools(final WebScraperService webScraperService) {
		this.webScraperService = webScraperService;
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
