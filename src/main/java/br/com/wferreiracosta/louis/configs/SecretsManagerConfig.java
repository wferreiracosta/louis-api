package br.com.wferreiracosta.louis.configs;

import br.com.wferreiracosta.louis.configs.properties.AwsProperties;
import br.com.wferreiracosta.louis.configs.properties.SecretsManagerProperties;
import br.com.wferreiracosta.louis.exceptions.ConfigurationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import java.net.URI;

import static software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create;
import static software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create;

@Slf4j
@Profile("!test")
@Configuration
@RequiredArgsConstructor
public class SecretsManagerConfig {

    private final AwsProperties awsProperties;
    private final Environment environment;
    private final ObjectMapper objectMapper;

    @Bean
    public SecretsManagerProperties secretsManager() {
        final var profiles = environment.getActiveProfiles().length == 0
                ? environment.getDefaultProfiles() : environment.getActiveProfiles();
        final boolean local = environment.matchesProfiles("lcl");
        if (local && profiles.length != 1) {
            throw new ConfigurationException("The lcl profile must be used alone");
        }
        if (!StringUtils.hasText(awsProperties.region()) || !StringUtils.hasText(awsProperties.secretsManagerName())) {
            throw new ConfigurationException("AWS_REGION and AWS_SECRETS_MANAGER_NAME are required");
        }
        final var client = SecretsManagerClient.builder()
                .region(Region.of(awsProperties.region()));

        if (local) {
            client.endpointOverride(URI.create(awsProperties.url()))
                    .credentialsProvider(create(
                            create(awsProperties.accessKeyid(), awsProperties.secretAccessKeyid())));
        } else {
            client.credentialsProvider(DefaultCredentialsProvider.create());
        }

        final var request = GetSecretValueRequest.builder()
                .secretId(awsProperties.secretsManagerName())
                .build();

        try (final var clientBuild = client.build()) {
            final var response = clientBuild.getSecretValue(request);
            return map(response);
        } catch (Exception e) {
            throw new ConfigurationException("Failed to obtain database secret");
        }
    }

    private SecretsManagerProperties map(final GetSecretValueResponse response) {
        final var value = response.getValueForField("SecretString", String.class);

        if (value.isEmpty()) {
            final var message = "Error in obtaining information from Secrets Manager";
            log.error(message);
            throw new ConfigurationException(message);
        }

        try {
            return objectMapper.readValue(value.get(), SecretsManagerProperties.class);
        } catch (JsonProcessingException e) {
            final var message = "Failed to parse Secrets Manager response";
            log.error(message);
            throw new ConfigurationException(message);
        }
    }

}
