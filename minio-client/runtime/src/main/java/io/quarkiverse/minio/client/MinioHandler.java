package io.quarkiverse.minio.client;

import io.minio.MinioAsyncClient;
import io.minio.MinioClient;
import io.quarkus.arc.runtime.BeanContainer;

/**
 * Runtime side of the minio client services registered through the Quarkus {@code ServiceRegistrar}
 * in the deployment processor. Each service exposes its client as a synthetic bean.
 * <p>
 * Clients are created at startup: a client whose runtime configuration is missing (for example no
 * {@code quarkus.minio.host}) prevents the application from starting.
 */
public final class MinioHandler {

    private MinioHandler() {
    }

    public static MinioClient minioClient(BeanContainer beanContainer, String minioClientName) {
        return beanContainer.beanInstance(MinioClients.class).getMinioClient(minioClientName);
    }

    public static MinioAsyncClient minioAsyncClient(BeanContainer beanContainer, String minioClientName) {
        return beanContainer.beanInstance(MinioClients.class).getMinioAsyncClient(minioClientName);
    }
}
