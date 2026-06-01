package hu.elte.inf.pet.common.file_serrvice.service.pdf;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class Pdf2Markdown {

    public String convert(byte[] pdfBytes) {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            MarkdownExtractor extractor = new MarkdownExtractor();
            extractor.setSortByPosition(true);
            extractor.getText(document);
            return extractor.getMarkdown();
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert PDF to Markdown", e);
        }
    }

    private static class MarkdownExtractor extends PDFTextStripper {

        private static final Pattern BULLET_LIST  = Pattern.compile("^[•\\-*\u2022\u2023\u25e6]\\s+(.*)");
        private static final Pattern ORDERED_LIST = Pattern.compile("^(\\d+)[.)\\s]\\s*(.*)");

        private record Fragment(String text, float fontSize) {}

        private final List<Fragment>        pendingFragments = new ArrayList<>();
        private final List<List<Fragment>>  pageLines        = new ArrayList<>();
        private final StringBuilder         markdown         = new StringBuilder();

        MarkdownExtractor() throws IOException {}

        @Override
        protected void writeString(String text, List<TextPosition> positions) throws IOException {
            if (positions.isEmpty()) return;
            float maxSize = 0f;
            for (TextPosition pos : positions) {
                maxSize = Math.max(maxSize, pos.getFontSizeInPt());
            }
            pendingFragments.add(new Fragment(text, maxSize));
        }

        @Override
        protected void writeLineSeparator() throws IOException {
            flushPendingLine();
        }

        @Override
        protected void endPage(PDPage page) throws IOException {
            flushPendingLine();
            processPageLines();
            pageLines.clear();
        }

        private void flushPendingLine() {
            if (!pendingFragments.isEmpty()) {
                pageLines.add(new ArrayList<>(pendingFragments));
                pendingFragments.clear();
            }
        }

        private void processPageLines() {
            float bodyFontSize = detectBodyFontSize();

            for (List<Fragment> lineFragments : pageLines) {
                if (lineFragments.isEmpty()) continue;

                StringBuilder lineText = new StringBuilder();
                float maxFontSize = 0f;
                for (Fragment fragment : lineFragments) {
                    lineText.append(fragment.text());
                    maxFontSize = Math.max(maxFontSize, fragment.fontSize());
                }

                String text = lineText.toString().trim();
                if (text.isEmpty()) {
                    markdown.append("\n");
                    continue;
                }

                appendLine(text, maxFontSize, bodyFontSize);
            }

            markdown.append("\n");
        }

        private float detectBodyFontSize() {
            Map<Float, Integer> freq = new HashMap<>();
            for (List<Fragment> line : pageLines) {
                for (Fragment f : line) {
                    // Round to nearest 0.5pt to group near-identical sizes
                    float rounded = Math.round(f.fontSize() * 2) / 2.0f;
                    freq.merge(rounded, 1, Integer::sum);
                }
            }
            return freq.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(12f);
        }

        private void appendLine(String text, float fontSize, float bodyFontSize) {
            float diff = fontSize - bodyFontSize;

            if (diff > 4f) {
                markdown.append("# ").append(text).append("\n\n");
                return;
            }
            if (diff > 2f) {
                markdown.append("## ").append(text).append("\n\n");
                return;
            }
            if (diff > 0.5f) {
                markdown.append("### ").append(text).append("\n\n");
                return;
            }

            Matcher bullet = BULLET_LIST.matcher(text);
            if (bullet.matches()) {
                markdown.append("- ").append(bullet.group(1)).append("\n");
                return;
            }

            Matcher ordered = ORDERED_LIST.matcher(text);
            if (ordered.matches()) {
                markdown.append(ordered.group(1)).append(". ").append(ordered.group(2)).append("\n");
                return;
            }

            markdown.append(text).append("\n");
        }

        String getMarkdown() {
            // Collapse runs of 3+ blank lines down to a single blank line
            return markdown.toString().replaceAll("\n{3,}", "\n\n").trim();
        }
    }
}
