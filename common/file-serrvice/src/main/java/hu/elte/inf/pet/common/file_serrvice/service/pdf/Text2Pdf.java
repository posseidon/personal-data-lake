package hu.elte.inf.pet.common.file_serrvice.service.pdf;

import jakarta.annotation.PostConstruct;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class Text2Pdf {

    private static final int MARGIN = 50;
    private static final int FONT_SIZE = 12;
    private static final int LINE_HEIGHT = 14;
    private static final int INITIAL_BUFFER_SIZE = 32 * 1024; // 32KB initial buffer
    private static final byte[] EMPTY_BYTES = new byte[0];
    private static final String[] EMPTY_LINE = { "" };
    private static final int ESTIMATED_LINES_PER_WRAP = 4;

    private File cachedFontFile;

    @PostConstruct
    public void init() throws IOException {
        // Load font file once at startup - reuse for all conversions
        ClassPathResource fontResource = new ClassPathResource("fonts/DejaVuSans.ttf");
        cachedFontFile = File.createTempFile("DejaVuSans", ".ttf");
        cachedFontFile.deleteOnExit();
        try (InputStream fontStream = fontResource.getInputStream()) {
            Files.copy(fontStream, cachedFontFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public byte[] convertToPdf(String text) {
        try (PDDocument document = new PDDocument();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream(INITIAL_BUFFER_SIZE)) {

            PDPage page = new PDPage();
            document.addPage(page);

            PDType0Font font = PDType0Font.load(document, cachedFontFile);

            PDPageContentStream contentStream = new PDPageContentStream(document, page);
            try {
                contentStream.beginText();
                contentStream.setFont(font, FONT_SIZE);
                contentStream.newLineAtOffset(MARGIN, page.getMediaBox().getHeight() - MARGIN);

                float pageWidth = page.getMediaBox().getWidth() - 2 * MARGIN;
                float currentY = page.getMediaBox().getHeight() - MARGIN;

                int start = 0;
                int length = text.length();

                // Process text line by line without creating intermediate array
                while (start < length) {
                    int end = text.indexOf('\n', start);
                    if (end == -1) end = length;

                    String line = text.substring(start, end);
                    String[] wrappedLines = wrapText(line, font, pageWidth);

                    for (int i = 0; i < wrappedLines.length; i++) {
                        if (currentY < MARGIN) {
                            contentStream.endText();
                            contentStream.close();

                            page = new PDPage();
                            document.addPage(page);
                            contentStream = new PDPageContentStream(document, page);
                            contentStream.beginText();
                            contentStream.setFont(font, FONT_SIZE);
                            contentStream.newLineAtOffset(MARGIN, page.getMediaBox().getHeight() - MARGIN);
                            currentY = page.getMediaBox().getHeight() - MARGIN;
                        }

                        contentStream.showText(wrappedLines[i]);
                        contentStream.newLineAtOffset(0, -LINE_HEIGHT);
                        currentY -= LINE_HEIGHT;
                    }

                    start = end + 1;
                }

                contentStream.endText();
            } finally {
                contentStream.close();
            }

            document.save(outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            System.err.println("Error creating PDF: " + e.getMessage());
            return EMPTY_BYTES;
        }
    }

    private String[] wrapText(String text, PDType0Font font, float maxWidth) {
        if (text.isEmpty()) {
            return EMPTY_LINE;
        }

        try {
            float textWidth = font.getStringWidth(text) / 1000 * FONT_SIZE;
            if (textWidth <= maxWidth) {
                return new String[] { text };
            }

            List<String> lines = new ArrayList<>(ESTIMATED_LINES_PER_WRAP);
            StringBuilder currentLine = new StringBuilder(128);

            int start = 0;
            int length = text.length();

            while (start < length) {
                int spaceIndex = text.indexOf(' ', start);
                int end = (spaceIndex == -1) ? length : spaceIndex;
                String word = text.substring(start, end);

                if (currentLine.isEmpty()) {
                    currentLine.append(word);
                } else {
                    String testLine = currentLine + " " + word;
                    float testWidth = font.getStringWidth(testLine) / 1000 * FONT_SIZE;

                    if (testWidth <= maxWidth) {
                        currentLine.append(' ').append(word);
                    } else {
                        lines.add(currentLine.toString());
                        currentLine.setLength(0);
                        currentLine.append(word);
                    }
                }

                start = end + 1;
            }

            if (!currentLine.isEmpty()) {
                lines.add(currentLine.toString());
            }

            return lines.toArray(new String[0]);

        } catch (IOException e) {
            return new String[] { text };
        }
    }
}