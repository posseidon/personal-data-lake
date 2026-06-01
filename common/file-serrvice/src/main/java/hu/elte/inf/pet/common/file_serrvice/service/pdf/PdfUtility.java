package hu.elte.inf.pet.common.file_serrvice.service.pdf;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfUtility {

    private final Pdf2Markdown pdf2Markdown;

    public PdfUtility(Pdf2Markdown pdf2Markdown) {
        this.pdf2Markdown = pdf2Markdown;
    }

    public record PageRange(int startPage, int endPage) {
        public PageRange {
            if (startPage < 0) {
                throw new IllegalArgumentException("startPage must be greater than 0");
            }
            if (startPage > endPage) {
                throw new IllegalArgumentException("startPage must be less than endPage");
            }
        }
    }

    public List<byte[]> splitPdf(byte[] sourcePdf, List<PageRange> ranges) {
        List<byte[]> splitFiles = new ArrayList<>();

        try (PDDocument sourceDoc = Loader.loadPDF(sourcePdf)) {
            for (PageRange range : ranges) {
                try (PDDocument newDoc = new PDDocument()) {
                    // PDFBox pages are 0-indexed in the getPage() method
                    for (int i = range.startPage() - 1; i < range.endPage(); i++) {
                        if (i < sourceDoc.getNumberOfPages()) {
                            newDoc.addPage(sourceDoc.getPage(i));
                        }
                    }

                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                    newDoc.save(out);
                    splitFiles.add(out.toByteArray());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return splitFiles;
    }

    public List<byte[]> extractPdfToImage(byte[] sourcePdf, int dpi) {
        List<byte[]> images = new ArrayList<>();

        try (PDDocument sourceDoc = Loader.loadPDF(sourcePdf)) {
            PDFRenderer renderer = new PDFRenderer(sourceDoc);
            int pageCount = sourceDoc.getNumberOfPages();

            for (int i = 0; i < pageCount; i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, dpi);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(image, "PNG", out);
                images.add(out.toByteArray());
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to extract PDF pages to images", e);
        }

        return images;
    }

    public String extractPdfToMarkdown(byte[] sourcePdf) {
        return pdf2Markdown.convert(sourcePdf);
    }

}
