package io.quarkiverse.minio.client;

import java.util.List;
import java.util.logging.Level;

import jakarta.enterprise.inject.CreationException;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.minio.MinioClient;
import io.quarkus.test.QuarkusExtensionTest;

class NamedMinioInvalidUrlTest {

    @Inject
    @MinioQualifier("acme")
    Instance<MinioClient> minioClient;

    @RegisterExtension
    static final QuarkusExtensionTest config = new QuarkusExtensionTest()
            .withConfigurationResource("application-named-invalid-url.properties")
            .setLogRecordPredicate(r -> r.getLevel().equals(Level.WARNING)
                    && r.getLoggerName().equals(MinioHandler.class.getName()))
            .assertLogRecords(records -> Assertions.assertThat(records)
                    .anySatisfy(r -> Assertions.assertThat(List.of(r.getParameters()))
                            .contains("acme", "\"quarkus.minio.acme.host\" is mandatory.")));

    @Test
    public void invalidUrlThrowsException() {
        // The client could not be created at startup (see the warning logged by MinioHandler)
        Assertions.assertThatThrownBy(() -> minioClient.get())
                .isInstanceOf(CreationException.class)
                .hasRootCauseInstanceOf(IllegalStateException.class)
                .hasMessageContaining("has not been initialized");
    }
}
