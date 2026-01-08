package hu.elte.inf.pet.common.file_serrvice.service.pdf;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import jakarta.annotation.PostConstruct;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Entities;
import org.jsoup.nodes.TextNode;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Service
public class Html2Pdf {

    private static final byte[] EMPTY_BYTES = new byte[0];
    private static final int INITIAL_BUFFER_SIZE = 64 * 1024; // 64KB initial buffer
    private static final String ELEMENTS_TO_REMOVE = "svg, script, style, noscript, iframe, video, audio, canvas, map, object, embed";

    private File cachedFontFile;

    // Pre-configured output settings for reuse
    private static final Document.OutputSettings XHTML_OUTPUT_SETTINGS = new Document.OutputSettings()
            .syntax(Document.OutputSettings.Syntax.xml)
            .escapeMode(Entities.EscapeMode.xhtml);

    @PostConstruct
    public void init() throws IOException {
        // Load font file once at startup - reuse for all conversions
        ClassPathResource fontResource = new ClassPathResource("fonts/DejaVuSans.ttf");
        cachedFontFile = File.createTempFile("DejaVuSans-html2pdf", ".ttf");
        cachedFontFile.deleteOnExit();
        try (InputStream fontStream = fontResource.getInputStream()) {
            Files.copy(fontStream, cachedFontFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public byte[] convertToPdf(String htmlContent) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream(INITIAL_BUFFER_SIZE)) {

            // Use JSoup to clean and reformat the HTML into valid XHTML
            Document document = Jsoup.parse(htmlContent);

            // Remove elements that don't render well in PDFs
            document.select(ELEMENTS_TO_REMOVE).remove();

            // Remove empty newlines from all text nodes
            for (var element : document.body().getAllElements()) {
                for (TextNode textNode : element.textNodes()) {
                    String text = textNode.getWholeText();
                    if (text.contains("\n")) {
                        textNode.text(text.replaceAll("\\n\\s*\\n+", "\n").trim());
                    }
                }
            }

            // Inject CSS to use DejaVu Sans font for proper Unicode support
            document.head().appendElement("style").text("* { font-family: 'DejaVu Sans', sans-serif !important; }");

            document.outputSettings(XHTML_OUTPUT_SETTINGS);

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFont(cachedFontFile, "DejaVu Sans");
            builder.withHtmlContent(document.html(), null);
            builder.toStream(outputStream);
            builder.run();

            return outputStream.toByteArray();

        } catch (IOException e) {
            System.err.println("Error creating PDF from HTML: " + e.getMessage());
            return EMPTY_BYTES;
        } catch (Exception e) {
            System.err.println("Unexpected error creating PDF from HTML: " + e.getMessage());
            e.printStackTrace();
            return EMPTY_BYTES;
        }
    }
}