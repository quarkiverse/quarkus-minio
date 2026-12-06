package io.quarkiverse.minio.admin.runtime;

import io.minio.admin.MinioAdminClient;
import io.quarkus.arc.runtime.BeanContainer;

/**
 * Runtime side of the minio admin client services registered through the Quarkus {@code ServiceRegistrar}
 * in the deployment processor. Each service exposes its client as a synthetic bean.
 * <p>
 * Clients are created at startup: a client whose runtime configuration is missing (for example no
 * {@code quarkus.minio.host}) prevents the application from starting.
 */
public final class MinioHandler {

    private MinioHandler() {
    }

    public static MinioAdminClient minioAdminClient(BeanContainer beanContainer, String minioAdminClientName) {
        return beanContainer.beanInstance(MinioAdminClients.class).getMinioAdminClient(minioAdminClientName);
    }
}
