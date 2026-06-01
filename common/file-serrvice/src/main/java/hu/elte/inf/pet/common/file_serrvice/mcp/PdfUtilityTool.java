package hu.elte.inf.pet.common.file_serrvice.mcp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import com.personaldatalake.domain.utility.FileUtil;
import hu.elte.inf.pet.common.file_serrvice.service.pdf.PdfUtility;
import hu.elte.inf.pet.common.file_serrvice.service.pdf.PdfUtility.PageRange;

@Service
public class PdfUtilityTool {

    private final PdfUtility pdfUtility;

    public PdfUtilityTool(final PdfUtility pdfUtility) {
        this.pdfUtility = pdfUtility;
    }

    @Tool(description = "Split a PDF document into multiple parts based on specified page ranges. Each range produces a separate output PDF file.")
    public String splitPdf(
            @ToolParam(description = "Absolute path to the source PDF file") String pdfFilePath,
            @ToolParam(description = "Page ranges to extract, comma-separated. Format: '1-3,5-7,10' where single numbers extract one page and ranges extract multiple pages") String pageRanges) {

        if (pdfFilePath == null || pdfFilePath.isEmpty()) {
            return "Error: No PDF file path provided";
        }

        if (pageRanges == null || pageRanges.isEmpty()) {
            return "Error: No page ranges provided";
        }

        String validationError = FileUtil.validateReadableFile(pdfFilePath).orNull();
        if (validationError != null) {
            return "Error: " + validationError;
        }
        Path sourcePath = Path.of(pdfFilePath);

        // Parse page ranges
        List<PageRange> ranges;
        try {
            ranges = parsePageRanges(pageRanges);
        } catch (IllegalArgumentException e) {
            return "Error: Invalid page range format - " + e.getMessage();
        }

        if (ranges.isEmpty()) {
            return "Error: No valid page ranges provided";
        }

        // Read source PDF
        byte[] sourcePdf;
        try {
            sourcePdf = Files.readAllBytes(sourcePath);
        } catch (IOException e) {
            return "Error: Failed to read PDF file - " + e.getMessage();
        }

        // Split PDF
        List<byte[]> splitPdfs = pdfUtility.splitPdf(sourcePdf, ranges);

        if (splitPdfs.isEmpty()) {
            return "Error: Failed to split PDF - no output generated";
        }

        // Determine output directory and base filename
        Path parentDir = sourcePath.getParent();
        if (parentDir == null) {
            parentDir = Path.of(".");
        }
        String originalFilename = sourcePath.getFileName().toString();
        String baseName = originalFilename.endsWith(".pdf")
                ? originalFilename.substring(0, originalFilename.length() - 4)
                : originalFilename;

        // Write output files
        List<String> outputPaths = new ArrayList<>();
        for (int i = 0; i < splitPdfs.size(); i++) {
            PageRange range = ranges.get(i);
            String outputFilename = baseName + "_pages_" + range.startPage() + "-" + range.endPage() + ".pdf";
            Path outputPath = parentDir.resolve(outputFilename);

            try {
                Files.write(outputPath, splitPdfs.get(i));
                outputPaths.add(outputPath.toAbsolutePath().toString());
            } catch (IOException e) {
                return "Error: Failed to write output file - " + e.getMessage();
            }
        }

        return "Successfully split PDF into " + outputPaths.size() + " parts: " + String.join(", ", outputPaths);
    }

    @Tool(description = "Extract all pages from a PDF document as PNG images. Each page is saved as a separate image file.")
    public String extractPdfToImages(
            @ToolParam(description = "Absolute path to the source PDF file") String pdfFilePath,
            @ToolParam(description = "DPI (dots per inch) for the output images. Higher values produce better quality but larger files. Recommended: 150 for screen, 300 for print") int dpi) {

        if (pdfFilePath == null || pdfFilePath.isEmpty()) {
            return "Error: No PDF file path provided";
        }

        if (dpi <= 0) {
            return "Error: DPI must be a positive number";
        }

        String validationError = FileUtil.validateReadableFile(pdfFilePath).orNull();
        if (validationError != null) {
            return "Error: " + validationError;
        }
        Path sourcePath = Path.of(pdfFilePath);

        // Read source PDF
        byte[] sourcePdf;
        try {
            sourcePdf = Files.readAllBytes(sourcePath);
        } catch (IOException e) {
            return "Error: Failed to read PDF file - " + e.getMessage();
        }

        // Extract pages to images
        List<byte[]> images;
        try {
            images = pdfUtility.extractPdfToImage(sourcePdf, dpi);
        } catch (RuntimeException e) {
            return "Error: Failed to extract PDF pages - " + e.getMessage();
        }

        if (images.isEmpty()) {
            return "Error: No pages found in PDF";
        }

        // Determine output directory and base filename
        Path parentDir = sourcePath.getParent();
        if (parentDir == null) {
            parentDir = Path.of(".");
        }
        String originalFilename = sourcePath.getFileName().toString();
        String baseName = originalFilename.endsWith(".pdf")
                ? originalFilename.substring(0, originalFilename.length() - 4)
                : originalFilename;

        // Write output files
        List<String> outputPaths = new ArrayList<>();
        for (int i = 0; i < images.size(); i++) {
            String outputFilename = baseName + "_page_" + (i + 1) + ".png";
            Path outputPath = parentDir.resolve(outputFilename);

            try {
                Files.write(outputPath, images.get(i));
                outputPaths.add(outputPath.toAbsolutePath().toString());
            } catch (IOException e) {
                return "Error: Failed to write output file - " + e.getMessage();
            }
        }

        return "Successfully extracted " + outputPaths.size() + " pages as PNG images: " + String.join(", ", outputPaths);
    }

    @Tool(description = "Extract the text content of a PDF file and save it as a Markdown (.md) file next to the source PDF.")
    public String extractPdfToMarkdown(
            @ToolParam(description = "Absolute path to the source PDF file") String pdfFilePath) {

        if (pdfFilePath == null || pdfFilePath.isEmpty()) {
            return "Error: No PDF file path provided";
        }

        String validationError = FileUtil.validateReadableFile(pdfFilePath).orNull();
        if (validationError != null) {
            return "Error: " + validationError;
        }
        Path sourcePath = Path.of(pdfFilePath);

        byte[] sourcePdf;
        try {
            sourcePdf = Files.readAllBytes(sourcePath);
        } catch (IOException e) {
            return "Error: Failed to read PDF file - " + e.getMessage();
        }

        String markdown;
        try {
            markdown = pdfUtility.extractPdfToMarkdown(sourcePdf);
        } catch (RuntimeException e) {
            return "Error: Failed to extract PDF content - " + e.getMessage();
        }

        Path parentDir = sourcePath.getParent();
        if (parentDir == null) {
            parentDir = Path.of(".");
        }
        String originalFilename = sourcePath.getFileName().toString();
        String baseName = originalFilename.endsWith(".pdf")
                ? originalFilename.substring(0, originalFilename.length() - 4)
                : originalFilename;

        Path outputPath = parentDir.resolve(baseName + ".md");
        try {
            Files.writeString(outputPath, markdown);
        } catch (IOException e) {
            return "Error: Failed to write Markdown file - " + e.getMessage();
        }

        return "Successfully extracted PDF content to Markdown: " + outputPath.toAbsolutePath();
    }

    private List<PageRange> parsePageRanges(String pageRanges) {
        List<PageRange> ranges = new ArrayList<>();
        String[] parts = pageRanges.split(",");

        for (String part : parts) {
            part = part.trim();
            if (part.isEmpty()) {
                continue;
            }

            if (part.contains("-")) {
                String[] rangeParts = part.split("-");
                if (rangeParts.length != 2) {
                    throw new IllegalArgumentException("Invalid range format: " + part);
                }
                int start = Integer.parseInt(rangeParts[0].trim());
                int end = Integer.parseInt(rangeParts[1].trim());
                ranges.add(new PageRange(start, end));
            } else {
                // Single page - create range with same start and end
                int page = Integer.parseInt(part);
                ranges.add(new PageRange(page, page));
            }
        }

        return ranges;
    }
}
