package io.quarkiverse.minio.client;

import okhttp3.OkHttpClient;

/**
 * Customizes the {@link OkHttpClient} used by the minio clients produced by the extension.
 * <p>
 * All enabled customizers are applied to a single {@link OkHttpClient.Builder} per minio client, so that features
 * such as metrics and telemetry can be combined.
 * <p>
 * Customizers are invoked at application startup, before runtime-initialized synthetic beans (such as
 * {@code OpenTelemetry}) are available: inject those through {@code Instance} and resolve them lazily.
 */
public interface MinioHttpClientCustomizer {

    /**
     * @return {@code true} if this customizer should be applied
     */
    default boolean isEnabled() {
        return true;
    }

    void customize(String minioClientName, OkHttpClient.Builder builder);
}
