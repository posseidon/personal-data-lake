package com.personaldatalake.domain.utility;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

public final class MachineIdentity {
    public static UUID loadOrCreate() throws IOException {
        Path uuidPath = Paths.get(System.getProperty("user.home"), ".personal-data-lake", "uuid");

        if (Files.exists(uuidPath)) {
            return UUID.fromString(Files.readString(uuidPath).trim());
        }

        UUID id = UUID.randomUUID();
        Files.createDirectories(uuidPath.getParent());
        Files.writeString(uuidPath, id.toString(), StandardOpenOption.CREATE_NEW);
        return id;
    }
}
