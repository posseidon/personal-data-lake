package hu.elte.inf.pet.fileorchestrator.watcher;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.nio.file.Path;

/**
 * Spring ApplicationEvent representing a file system event detected by the File Watcher.
 * Used to carry event information through Spring's event publishing mechanism.
 */
@Getter
public class FileEvent extends ApplicationEvent {

    /**
     * The path to the file that triggered the event
     */
    private final Path filePath;

    /**
     * The type of event (CREATE, MODIFY, DELETE)
     */
    private final String eventType;

    /**
     * The watch folder configuration that triggered this event
     */
    private final WatchFolderConfig config;

    /**
     * Creates a new FileEvent.
     *
     * @param source the object that published this event
     * @param filePath the path to the file that triggered the event
     * @param eventType the type of event (CREATE, MODIFY, DELETE)
     * @param config the watch folder configuration
     */
    public FileEvent(Object source, Path filePath, String eventType, WatchFolderConfig config) {
        super(source);
        this.filePath = filePath;
        this.eventType = eventType;
        this.config = config;
    }
}
