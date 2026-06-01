package hu.elte.inf.pet.common.file_serrvice;

import hu.elte.inf.pet.common.file_serrvice.mcp.HtmlConversionTools;
import hu.elte.inf.pet.common.file_serrvice.mcp.ImageConversionTools;
import hu.elte.inf.pet.common.file_serrvice.mcp.PdfUtilityTool;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableAsync
public class FileServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileServiceApplication.class, args);
    }

    @Bean
    public List<ToolCallback> toolCallbacks(
            ImageConversionTools imageConversionTools,
            HtmlConversionTools htmlConversionTools,
            PdfUtilityTool pdfUtilityTool) {
        List<ToolCallback> callbacks = new ArrayList<>();
        callbacks.addAll(List.of(ToolCallbacks.from(imageConversionTools)));
        callbacks.addAll(List.of(ToolCallbacks.from(htmlConversionTools)));
        callbacks.addAll(List.of(ToolCallbacks.from(pdfUtilityTool)));
        return callbacks;
    }
}
