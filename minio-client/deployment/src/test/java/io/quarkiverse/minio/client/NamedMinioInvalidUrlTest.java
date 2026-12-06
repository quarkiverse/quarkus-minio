package io.quarkiverse.minio.client;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.runtime.configuration.ConfigurationException;
import io.quarkus.test.QuarkusExtensionTest;

class NamedMinioInvalidUrlTest {

    @RegisterExtension
    static final QuarkusExtensionTest config = new QuarkusExtensionTest()
            .withConfigurationResource("application-named-invalid-url.properties")
            .assertException(e -> Assertions.assertThat(e)
                    .isInstanceOf(ConfigurationException.class)
                    .hasMessageContaining("\"quarkus.minio.acme.host\" is mandatory"));

    @Test
    public void invalidUrlPreventsStartup() {
        // The application must not start: the assertion is in assertException
    }
}
