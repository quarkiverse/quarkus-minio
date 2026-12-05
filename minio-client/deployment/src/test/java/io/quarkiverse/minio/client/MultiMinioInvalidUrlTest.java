package io.quarkiverse.minio.client;

import java.util.List;
import java.util.logging.Level;

import jakarta.enterprise.inject.CreationException;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.minio.MinioClient;
import io.quarkus.test.QuarkusExtensionTest;

class MultiMinioInvalidUrlTest {

    @Inject
    Instance<MinioClient> minioClient;

    @Inject
    @Named("another")
    Instance<MinioClient> anotherValidMinioClient;

    @RegisterExtension
    static final QuarkusExtensionTest config = new QuarkusExtensionTest()
            .withConfigurationResource("application-one-invalid-url-the-other-valid.properties")
            .setLogRecordPredicate(r -> r.getLevel().equals(Level.WARNING)
                    && r.getLoggerName().equals(MinioHandler.class.getName()))
            .assertLogRecords(records -> Assertions.assertThat(records)
                    .anySatisfy(r -> Assertions.assertThat(List.of(r.getParameters()))
                            .contains("<default>", "\"quarkus.minio.host\" is mandatory.")));

    @Test
    public void oneInvalidUrlTheOtherValidThrowsException() {
        // The client could not be created at startup (see the warning logged by MinioHandler)
        Assertions.assertThatThrownBy(() -> minioClient.get())
                .isInstanceOf(CreationException.class)
                .hasRootCauseInstanceOf(IllegalStateException.class)
                .hasMessageContaining("has not been initialized");
        Assertions.assertThatCode(() -> anotherValidMinioClient.toString()).doesNotThrowAnyException();
    }
}
