package hu.elte.inf.pet.fileorchestrator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableCaching
@EnableAsync
@EntityScan(basePackages = "com.personaldatalake.domain.entity")
@EnableJpaRepositories(basePackages = "hu.elte.inf.pet.fileorchestrator.repository")
public class FileOrchestratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileOrchestratorApplication.class, args);
    }

}
