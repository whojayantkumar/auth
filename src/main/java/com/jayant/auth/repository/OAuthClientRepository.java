package com.jayant.auth.repository;

import com.jayant.auth.model.OAuthClient;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OAuthClientRepository extends MongoRepository<OAuthClient, String> {

    Optional<OAuthClient> findByClientId(String clientId);
}
