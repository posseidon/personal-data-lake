package hu.elte.inf.pet.common.file_serrvice.service;

import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;

import hu.elte.inf.pet.common.file_serrvice.service.pdf.Html2Pdf;
import hu.elte.inf.pet.common.file_serrvice.service.pdf.Text2Pdf;
import hu.elte.inf.pet.common.file_serrvice.service.web.WebScraper;

@Service
public class WebScraperService {

    private static final byte[] EMPTY_BYTES = new byte[0];

    private final WebScraper webScraper;
    private final Text2Pdf text2Pdf;
    private final Html2Pdf html2Pdf;

    public WebScraperService(WebScraper webScraper, Text2Pdf text2Pdf, Html2Pdf html2Pdf) {
        this.webScraper = webScraper;
        this.text2Pdf = text2Pdf;
        this.html2Pdf = html2Pdf;
    }

    public CompletableFuture<byte[]> scrapeText(String url) {
        return webScraper.scrapeTextAsync(url)
                .thenApply(content -> content.isEmpty() ? EMPTY_BYTES : text2Pdf.convertToPdf(content));
    }

    public CompletableFuture<byte[]> scrapeHtml(String url) {
        return webScraper.scrapeDocumentAsync(url)
                .thenApply(document -> document == null ? EMPTY_BYTES : html2Pdf.convertToPdf(document.html()));
    }
}