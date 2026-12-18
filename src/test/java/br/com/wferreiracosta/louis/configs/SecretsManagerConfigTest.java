package br.com.wferreiracosta.louis.configs;

import br.com.wferreiracosta.louis.configs.properties.AwsProperties;
import br.com.wferreiracosta.louis.configs.properties.SecretsManagerProperties;
import br.com.wferreiracosta.louis.exceptions.ConfigurationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.env.MockEnvironment;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import org.springframework.test.context.ActiveProfiles;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClientBuilder;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@JsonTest
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class SecretsManagerConfigTest {

    @Autowired
    private ObjectMapper objectMapper;

    @ParameterizedTest
    @ValueSource(strings = {"5432", "\"5432\""})
    void mapsAllFieldsAndIgnoresAdditionalProperties(String port) {
        final var json = """
                {"username":"test-user","password":"test-password","engine":"postgresql",
                 "host":"localhost","port":%s,"dbInstanceIdentifier":"test-instance",
                 "driverClassName":"org.postgresql.Driver","database":"test-db",
                 "additionalProperty":"ignored"}
                """.formatted(port);

        assertThat(load(json)).isEqualTo(new SecretsManagerProperties(
                "test-user", "test-password", "postgresql", "localhost", 5432,
                "test-instance", "org.postgresql.Driver", "test-db"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"username\":null,\"port\":null}"})
    void preservesMissingAndNullFields(String json) {
        assertThat(load(json)).isEqualTo(new SecretsManagerProperties(
                null, null, null, null, null, null, null, null));
    }

    @Test
    void wrapsMalformedJsonWithoutLoggingSecret(CapturedOutput output) {
        assertConfigurationFailure("{\"password\":\"SENSITIVE_SENTINEL\",broken}");
        assertThat(output.getAll()).contains("Failed to parse Secrets Manager response")
                .doesNotContain("SENSITIVE_SENTINEL");
    }

    @Test
    void wrapsInvalidPortWithoutLoggingSecret(CapturedOutput output) {
        assertConfigurationFailure("{\"port\":\"SENSITIVE_SENTINEL\"}");
        assertThat(output.getAll()).contains("Failed to parse Secrets Manager response")
                .doesNotContain("SENSITIVE_SENTINEL");
    }

    @Test
    void rejectsMissingSecretString(CapturedOutput output) {
        assertConfigurationFailure(null);
        assertThat(output.getAll()).contains("Error in obtaining information from Secrets Manager");
    }

    private void assertConfigurationFailure(String json) {
        assertThatThrownBy(() -> load(json)).isInstanceOf(ConfigurationException.class)
                .hasMessage("Failed to obtain database secret");
    }

    private MockEnvironment environment(String profile) {
        var env = new MockEnvironment();
        env.setActiveProfiles(profile);
        return env;
    }

    @ParameterizedTest
    @ValueSource(strings = {"prd", "qa"})
    void remoteUsesConfiguredRegionAndSanitizesDenial(String profile, CapturedOutput output) {
        var client = mock(SecretsManagerClient.class);
        var builder = mock(SecretsManagerClientBuilder.class, RETURNS_SELF);
        when(builder.build()).thenReturn(client);
        when(client.getSecretValue(any(GetSecretValueRequest.class)))
                .thenThrow(new RuntimeException("Access denied SENSITIVE_SENTINEL"));
        var properties = new AwsProperties("eu-west-1", "remote", null, null, null);
        try (var factory = mockStatic(SecretsManagerClient.class)) {
            factory.when(SecretsManagerClient::builder).thenReturn(builder);
            assertThatThrownBy(new SecretsManagerConfig(properties, environment(profile), objectMapper)::secretsManager)
                    .isInstanceOf(ConfigurationException.class).hasNoCause()
                    .hasMessage("Failed to obtain database secret");
            verify(builder).region(Region.EU_WEST_1);
            verify(builder).credentialsProvider(any(DefaultCredentialsProvider.class));
            verify(builder, never()).endpointOverride(any());
            verify(client).getSecretValue(GetSecretValueRequest.builder().secretId("remote").build());
            assertThat(output.getAll()).doesNotContain("SENSITIVE_SENTINEL");
        }
    }

    @Test
    void missingRemoteSettingsFailBeforeClientCreation() {
        for (var properties : new AwsProperties[]{
                new AwsProperties(null, "remote", null, null, null),
                new AwsProperties("eu-west-1", " ", null, null, null)}) {
            assertThatThrownBy(new SecretsManagerConfig(properties, environment("prd"), objectMapper)::secretsManager)
                    .hasMessage("AWS_REGION and AWS_SECRETS_MANAGER_NAME are required");
        }
    }

    private SecretsManagerProperties load(String json) {
        final var client = mock(SecretsManagerClient.class);
        final var builder = mock(SecretsManagerClientBuilder.class, RETURNS_SELF);
        when(builder.build()).thenReturn(client);
        when(client.getSecretValue(any(GetSecretValueRequest.class)))
                .thenReturn(GetSecretValueResponse.builder().secretString(json).build());
        final var properties = new AwsProperties("us-east-1", "test-secret",
                "http://localhost:9090", "test-key", "test-key");

        try (final var factory = mockStatic(SecretsManagerClient.class)) {
            factory.when(SecretsManagerClient::builder).thenReturn(builder);
            try {
                return new SecretsManagerConfig(properties, environment("lcl"), objectMapper).secretsManager();
            } finally {
                verify(builder).endpointOverride(java.net.URI.create(properties.url()));
                verify(client).getSecretValue(GetSecretValueRequest.builder().secretId("test-secret").build());
                verify(client).close();
            }
        }
    }
}
