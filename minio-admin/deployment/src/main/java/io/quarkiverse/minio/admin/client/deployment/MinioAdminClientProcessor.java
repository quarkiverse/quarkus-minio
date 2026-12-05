package io.quarkiverse.minio.admin.client.deployment;

import java.util.Map;

import jakarta.inject.Singleton;

import io.minio.admin.MinioAdminClient;
import io.quarkiverse.minio.admin.runtime.MinioAdminClients;
import io.quarkiverse.minio.admin.runtime.MinioHandler;
import io.quarkiverse.minio.client.*;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.deployment.SyntheticBeanBuildItem;
import io.quarkus.arc.processor.DotNames;
import io.quarkus.arc.runtime.BeanContainer;
import io.quarkus.core.deployment.service.ServiceRegistrar;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.FeatureBuildItem;

public class MinioAdminClientProcessor {
    private static final String FEATURE = "minio-admin-client";

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    void produce(MiniosBuildTimeConfiguration miniosBuildTimeConfiguration,
            ServiceRegistrar reg,
            BuildProducer<SyntheticBeanBuildItem> syntheticBeanBuildItemBuildProducer,
            BuildProducer<AdditionalBeanBuildItem> additionalBeans) {
        if (miniosBuildTimeConfiguration.getMinioClients().isEmpty()) {
            //No minio Admin client needed
            return;
        }
        additionalBeans.produce(AdditionalBeanBuildItem.builder()
                .addBeanClasses(MinioAdminClients.class)
                .setUnremovable()
                .setDefaultScope(DotNames.SINGLETON).build());
        for (Map.Entry<String, MinioBuildTimeConfiguration> entry : miniosBuildTimeConfiguration.getMinioClients().entrySet()) {
            var minioAdminClientName = entry.getKey();
            registerService(reg, minioAdminClientName);
            syntheticBeanBuildItemBuildProducer.produce(createMinioBeanBuildItem(minioAdminClientName));
        }
    }

    /**
     * Registers the runtime service creating the admin client, exposed as a synthetic bean via {@code serviceValue}.
     * It runs before the runtime-init synthetic beans are created. The lambda only captures the client name.
     */
    private static void registerService(ServiceRegistrar reg, String minioAdminClientName) {
        reg.forService(MinioAdminClient.class, minioAdminClientName)
                .require(BeanContainer.class)
                .optional()
                .onStart((ctx, beanContainer) -> MinioHandler.minioAdminClient(beanContainer, minioAdminClientName));
    }

    private static SyntheticBeanBuildItem createMinioBeanBuildItem(String minioAdminClientName) {
        SyntheticBeanBuildItem.ExtendedBeanConfigurator configurator = SyntheticBeanBuildItem
                .configure(MinioAdminClient.class)
                .scope(Singleton.class)
                .setRuntimeInit()
                .serviceValue(MinioAdminClient.class, minioAdminClientName);

        if (MiniosBuildTimeConfiguration.isDefault(minioAdminClientName)) {
            configurator.addQualifier(DotNames.DEFAULT);
        } else {
            configurator.addQualifier().annotation(DotNames.NAMED).addValue("value", minioAdminClientName).done();
            configurator.addQualifier().annotation(MinioQualifier.class)
                    .addValue("value", minioAdminClientName).done();
        }

        return configurator.done();
    }
}
