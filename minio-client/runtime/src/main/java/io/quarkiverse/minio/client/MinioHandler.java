package io.quarkiverse.minio.client;

import java.util.Optional;
import java.util.function.Function;

import org.jboss.logging.Logger;

import io.minio.MinioAsyncClient;
import io.minio.MinioClient;
import io.quarkus.arc.runtime.BeanContainer;
import io.quarkus.runtime.configuration.ConfigurationException;

/**
 * Runtime side of the minio client services registered through the Quarkus {@code ServiceRegistrar}
 * in the deployment processor. Each service exposes its client as a synthetic bean.
 * <p>
 * A client whose runtime configuration is missing (for example no {@code quarkus.minio.host}) is not created,
 * so the application can still start. Injecting it then fails.
 */
public final class MinioHandler {

    private static final Logger LOG = Logger.getLogger(MinioHandler.class);

    private MinioHandler() {
    }

    public static Optional<MinioClient> minioClient(BeanContainer beanContainer, String minioClientName) {
        return create(beanContainer, minioClientName, clients -> clients.getMinioClient(minioClientName));
    }

    public static Optional<MinioAsyncClient> minioAsyncClient(BeanContainer beanContainer, String minioClientName) {
        return create(beanContainer, minioClientName, clients -> clients.getMinioAsyncClient(minioClientName));
    }

    private static <T> Optional<T> create(BeanContainer beanContainer, String minioClientName,
            Function<MinioClients, T> factory) {
        try {
            return Optional.of(factory.apply(beanContainer.beanInstance(MinioClients.class)));
        } catch (ConfigurationException e) {
            LOG.warnf("Minio client '%s' not created, injecting it will fail: %s"
                    + " Set `quarkus.minio%s.enabled=false` if this client is not used.", minioClientName, e.getMessage(),
                    MiniosBuildTimeConfiguration.isDefault(minioClientName) ? "" : "." + minioClientName);
            return Optional.empty();
        }
    }
}
