package com.example.ubstestapplication.repository;

import com.example.ubstestapplication.config.GemfireProperties;
import com.example.ubstestapplication.exception.CacheClientException;
import com.example.ubstestapplication.model.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Repository
@Profile({"gemfire", "local"})
public class GemfireUserRepository implements UserRepository {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final GemfireProperties properties;

    public GemfireUserRepository(
            RestTemplate restTemplate,
            ObjectMapper objectMapper,
            GemfireProperties properties
    ) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Override
    public void save(User user) {
        String url = regionUrl() + "/" + user.getUsername();

        try {
            restTemplate.exchange(url, HttpMethod.PUT, new HttpEntity<>(user), Void.class);
        } catch (RestClientException exception) {
            throw new CacheClientException("Failed to persist user into GemFire cache", exception);
        }
    }

    @Override
    public List<User> findAll() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(regionUrl() + "?limit=ALL", String.class);
            return deserializeUsers(response.getBody());
        } catch (RestClientException exception) {
            throw new CacheClientException("Failed to export data from GemFire cache", exception);
        }
    }

    private List<User> deserializeUsers(String responseBody) {
        if (!StringUtils.hasText(responseBody)) {
            return List.of();
        }

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            if (root.isArray()) {
                return objectMapper.readerForListOf(User.class).readValue(root);
            }

            if (root.isObject()) {
                JsonNode regionNode = root.get(properties.getRegion());
                if (regionNode != null && regionNode.isArray()) {
                    return objectMapper.readerForListOf(User.class).readValue(regionNode);
                }

                List<User> users = new ArrayList<>();
                Iterator<JsonNode> elements = root.elements();
                while (elements.hasNext()) {
                    JsonNode next = elements.next();
                    if (next.isArray()) {
                        users.addAll(objectMapper.readerForListOf(User.class).readValue(next));
                    } else if (next.isObject()) {
                        users.add(objectMapper.treeToValue(next, User.class));
                    }
                }
                return users;
            }

            throw new CacheClientException("Unexpected GemFire export response format", null);
        } catch (CacheClientException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new CacheClientException("Unable to parse GemFire export response", exception);
        }
    }

    private String regionUrl() {
        return properties.getBaseUrl() + "/" + properties.getRegion();
    }
}
