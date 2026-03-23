package com.jayant.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "oauth_clients")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthClient {

    @Id
    private String id;

    private String clientId;
    private String clientSecret;

    private List<String> redirectUris;
    private List<String> scopes;

    private List<String> grantTypes;
    private List<String> authMethods;

    private String accessTokenTtl;   // store as ISO duration (PT1H)
    private String refreshTokenTtl;  // PT24H
}
