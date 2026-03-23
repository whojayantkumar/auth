package com.jayant.auth.config.client;

import com.jayant.auth.model.OAuthClient;
import com.jayant.auth.repository.OAuthClientRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;

@Service
public class MongoRegisteredClientRepository implements RegisteredClientRepository {

    private final OAuthClientRepository repository;

    public MongoRegisteredClientRepository(OAuthClientRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(RegisteredClient registeredClient) {
        OAuthClient client = OAuthClient.builder()
                .id(registeredClient.getId())
                .clientId(registeredClient.getClientId())
                .clientSecret(registeredClient.getClientSecret())
                .redirectUris(new ArrayList<>(registeredClient.getRedirectUris()))
                .scopes(new ArrayList<>(registeredClient.getScopes()))
                .grantTypes(registeredClient.getAuthorizationGrantTypes()
                        .stream().map(AuthorizationGrantType::getValue).toList())
                .authMethods(registeredClient.getClientAuthenticationMethods()
                        .stream().map(ClientAuthenticationMethod::getValue).toList())
                .accessTokenTtl(registeredClient.getTokenSettings()
                        .getAccessTokenTimeToLive().toString())
                .refreshTokenTtl(registeredClient.getTokenSettings()
                        .getRefreshTokenTimeToLive().toString())
                .build();

        repository.save(client);
    }

    @Override
    public RegisteredClient findById(String id) {
        return repository.findById(id)
                .map(this::mapToRegisteredClient)
                .orElse(null);
    }

    @Override
    public RegisteredClient findByClientId(String clientId) {
        return repository.findByClientId(clientId)
                .map(this::mapToRegisteredClient)
                .orElse(null);
    }

    private RegisteredClient mapToRegisteredClient(OAuthClient client) {

        var builder = RegisteredClient.withId(client.getId())
                .clientId(client.getClientId())
                .clientSecret(client.getClientSecret());

        client.getRedirectUris().forEach(builder::redirectUri);
        client.getScopes().forEach(builder::scope);

        client.getGrantTypes().forEach(gt ->
                builder.authorizationGrantType(new AuthorizationGrantType(gt)));

        client.getAuthMethods().forEach(am ->
                builder.clientAuthenticationMethod(new ClientAuthenticationMethod(am)));

        builder.tokenSettings(TokenSettings.builder()
                .accessTokenTimeToLive(Duration.parse(client.getAccessTokenTtl()))
                .refreshTokenTimeToLive(Duration.parse(client.getRefreshTokenTtl()))
                .build());

        return builder.build();
    }
}