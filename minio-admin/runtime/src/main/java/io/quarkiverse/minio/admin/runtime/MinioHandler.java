package io.quarkiverse.minio.admin.runtime;

import java.util.Optional;

import org.jboss.logging.Logger;

import io.minio.admin.MinioAdminClient;
import io.quarkus.arc.runtime.BeanContainer;
import io.quarkus.runtime.configuration.ConfigurationException;

/**
 * Runtime side of the minio admin client services registered through the Quarkus {@code ServiceRegistrar}
 * in the deployment processor. Each service exposes its client as a synthetic bean.
 * <p>
 * A client whose runtime configuration is missing (for example no {@code quarkus.minio.host}) is not created,
 * so the application can still start. Injecting it then fails.
 */
public final class MinioHandler {

    private static final Logger LOG = Logger.getLogger(MinioHandler.class);

    private MinioHandler() {
    }

    public static Optional<MinioAdminClient> minioAdminClient(BeanContainer beanContainer, String minioAdminClientName) {
        try {
            return Optional.of(beanContainer.beanInstance(MinioAdminClients.class).getMinioAdminClient(minioAdminClientName));
        } catch (ConfigurationException e) {
            LOG.warnf("Minio admin client '%s' not created, injecting it will fail: %s", minioAdminClientName,
                    e.getMessage());
            return Optional.empty();
        }
    }
}
