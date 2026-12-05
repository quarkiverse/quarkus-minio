package io.quarkiverse.minio.client.deployment;

import java.util.Map;
import java.util.Optional;

import jakarta.inject.Singleton;

import io.minio.MinioAsyncClient;
import io.minio.MinioClient;
import io.quarkiverse.minio.client.MetricsHttpClientCustomizer;
import io.quarkiverse.minio.client.MinioBuildTimeConfiguration;
import io.quarkiverse.minio.client.MinioClients;
import io.quarkiverse.minio.client.MinioHandler;
import io.quarkiverse.minio.client.MinioHttpClientProducer;
import io.quarkiverse.minio.client.MinioQualifier;
import io.quarkiverse.minio.client.MiniosBuildTimeConfiguration;
import io.quarkiverse.minio.client.TelemetryHttpClientCustomizer;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.deployment.SyntheticBeanBuildItem;
import io.quarkus.arc.processor.DotNames;
import io.quarkus.arc.runtime.BeanContainer;
import io.quarkus.core.deployment.service.ServiceRegistrar;
import io.quarkus.deployment.Capabilities;
import io.quarkus.deployment.Capability;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.metrics.MetricsCapabilityBuildItem;
import io.quarkus.runtime.metrics.MetricsFactory;

public class MinioClientProcessor {

    public static final String FEATURE = "minio-client";

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    void produce(MiniosBuildTimeConfiguration miniosBuildTimeConfiguration,
            ServiceRegistrar reg,
            BuildProducer<SyntheticBeanBuildItem> syntheticBeanBuildItemBuildProducer,
            BuildProducer<AdditionalBeanBuildItem> additionalBeans,
            Optional<MetricsCapabilityBuildItem> metricsCapability,
            Capabilities capabilities) {
        if (miniosBuildTimeConfiguration.getMinioClients().isEmpty()) {
            //No minio client needed
            return;
        }
        additionalBeans.produce(AdditionalBeanBuildItem.builder()
                .addBeanClass(MinioQualifier.class).build());
        additionalBeans.produce(AdditionalBeanBuildItem.builder()
                .addBeanClasses(MinioClients.class)
                .setUnremovable()
                .setDefaultScope(DotNames.SINGLETON).build());
        for (Map.Entry<String, MinioBuildTimeConfiguration> entry : miniosBuildTimeConfiguration.getMinioClients().entrySet()) {
            var minioClientName = entry.getKey();
            registerServices(reg, minioClientName);
            syntheticBeanBuildItemBuildProducer.produce(createMinioBeanBuildItem(minioClientName, MinioClient.class));
            syntheticBeanBuildItemBuildProducer.produce(createMinioBeanBuildItem(minioClientName, MinioAsyncClient.class));
        }

        additionalBeans.produce(AdditionalBeanBuildItem.unremovableOf(MinioHttpClientProducer.class));
        if (metricsCapability.map(m -> m.metricsSupported(MetricsFactory.MICROMETER)).orElse(false)) {
            additionalBeans.produce(AdditionalBeanBuildItem.unremovableOf(MetricsHttpClientCustomizer.class));
        }
        if (capabilities.isPresent(Capability.OPENTELEMETRY_TRACER)) {
            additionalBeans.produce(AdditionalBeanBuildItem.unremovableOf(TelemetryHttpClientCustomizer.class));
        }
    }

    /**
     * Registers the runtime services creating the clients, exposed as synthetic beans via {@code serviceValue}.
     * They run before the runtime-init synthetic beans are created, so {@link MinioHttpClientProducer} customizers
     * must resolve such beans (e.g. {@code OpenTelemetry}) lazily. The lambdas only capture the client name.
     */
    private static void registerServices(ServiceRegistrar reg, String minioClientName) {
        reg.forService(MinioClient.class, minioClientName)
                .require(BeanContainer.class)
                .optional()
                .onStart((ctx, beanContainer) -> MinioHandler.minioClient(beanContainer, minioClientName));
        reg.forService(MinioAsyncClient.class, minioClientName)
                .require(BeanContainer.class)
                .optional()
                .onStart((ctx, beanContainer) -> MinioHandler.minioAsyncClient(beanContainer, minioClientName));
    }

    private static SyntheticBeanBuildItem createMinioBeanBuildItem(String minioClientName, Class<?> clientClass) {
        SyntheticBeanBuildItem.ExtendedBeanConfigurator configurator = SyntheticBeanBuildItem
                .configure(clientClass)
                .scope(Singleton.class)
                .setRuntimeInit()
                .serviceValue(clientClass, minioClientName);

        if (MiniosBuildTimeConfiguration.isDefault(minioClientName)) {
            configurator.addQualifier(DotNames.DEFAULT);
        } else {
            configurator.addQualifier().annotation(DotNames.NAMED).addValue("value", minioClientName).done();
            configurator.addQualifier().annotation(MinioQualifier.class)
                    .addValue("value", minioClientName).done();
        }

        return configurator.done();
    }
}
