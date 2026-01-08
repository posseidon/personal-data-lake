package hu.elte.inf.pet.common.file_serrvice.service.pdf;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import hu.elte.inf.pet.common.file_serrvice.service.pdf.PdfUtility.PageRange;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class PdfUtilityTest {

    @Autowired
    private PdfUtility pdfUtility;

    @Test
    void testSplitPdf() throws IOException {

        // Load the test PDF from resources using PDFBox
        ClassPathResource resource = new ClassPathResource("files/test.pdf");
        byte[] pdfData = resource.getInputStream().readAllBytes();
        try (PDDocument doc = Loader.loadPDF(pdfData)) {
            byte[] pdfBytes = pdfData;

            List<PageRange> ranges = List.of(new PageRange(1, 1), new PageRange(2, 3));

            List<byte[]> result = pdfUtility.splitPdf(pdfBytes, ranges);

            assertEquals(2, result.size());

            // Verify first split has 1 page
            try (PDDocument splitDoc = Loader.loadPDF(result.get(0))) {
                assertEquals(1, splitDoc.getNumberOfPages());
            }

            // Verify second split has 2 pages
            try (PDDocument splitDoc = Loader.loadPDF(result.get(1))) {
                assertEquals(2, splitDoc.getNumberOfPages());
            }
        }
    }
}