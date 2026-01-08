package hu.elte.inf.pet.common.file_serrvice.service.web;

import jakarta.annotation.PreDestroy;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class WebScraper {

    private static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final int TIMEOUT_MS = 10000;

    private final ExecutorService executorService;

    public WebScraper() {
        // Use virtual threads (Java 21) for better scalability with I/O-bound tasks
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
    }

    public String scrapeText(String url) {
        try {
            Connection.Response response = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MS)
                    .execute();
            response.charset("UTF-8");
            Document document = response.parse();
            return document.text();
        } catch (Exception e) {
            System.err.println("Error scraping URL: " + url + " - " + e.getMessage());
            return "";
        }
    }

    public Document scrapeDocument(String url) {
        try {
            Connection.Response response = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MS)
                    .execute();
            response.charset("UTF-8");
            Document document = response.parse();

            // Remove all images
            document.select("img, picture, source, figure").remove();

            // Remove header, navigation, comments, and WordPress flair elements
            document.select("header, footer, " +
                    "div[class*=navigation], div[id*=navigation], div[class*=sharedaddy], " +
                    "div[class*=comment], div[id*=comment], div[class*=nav-links], " +
                    "div[class*=marketing-bar], div[id*=marketingbar], " +
                    "div#jp-post-flair").remove();

            // Remove all links but keep their text content
            for (Element link : document.select("a")) {
                link.unwrap();
            }

            return document;
        } catch (Exception e) {
            System.err.println("Error scraping URL: " + url + " - " + e.getMessage());
            return null;
        }
    }

    public CompletableFuture<String> scrapeTextAsync(String url) {
        return CompletableFuture.supplyAsync(() -> scrapeText(url), executorService);
    }

    public CompletableFuture<Document> scrapeDocumentAsync(String url) {
        return CompletableFuture.supplyAsync(() -> scrapeDocument(url), executorService);
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
    }
}