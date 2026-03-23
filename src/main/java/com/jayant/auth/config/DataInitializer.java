package com.jayant.auth.config;

import com.jayant.auth.model.OAuthClient;
import com.jayant.auth.repository.OAuthClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final OAuthClientRepository repository;
    private final PasswordEncoder encoder;

    public DataInitializer(OAuthClientRepository repository,
                           PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {

        if (repository.findByClientId("react-client").isPresent()) return;

        OAuthClient client = OAuthClient.builder()
                .clientId("react-client")
                .clientSecret(encoder.encode("secret"))
                .redirectUris(List.of("http://localhost:3000/callback"))
                .scopes(List.of("openid", "profile"))
                .grantTypes(List.of("authorization_code", "refresh_token"))
                .authMethods(List.of("client_secret_basic"))
                .accessTokenTtl("PT1H")
                .refreshTokenTtl("PT24H")
                .build();

        repository.save(client);
    }
}
