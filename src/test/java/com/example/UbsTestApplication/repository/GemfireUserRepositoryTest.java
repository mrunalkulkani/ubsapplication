package com.example.ubstestapplication.repository;

import com.example.ubstestapplication.config.GemfireProperties;
import com.example.ubstestapplication.model.Address;
import com.example.ubstestapplication.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GemfireUserRepositoryTest {

    private final RestTemplate restTemplate = new RestTemplate();
    private MockRestServiceServer server;
    private GemfireUserRepository repository;

    @BeforeEach
    void setUp() {
        server = MockRestServiceServer.createServer(restTemplate);

        GemfireProperties properties = new GemfireProperties();
        properties.setBaseUrl("http://localhost:7070/gemfire-api");
        properties.setRegion("users");

        repository = new GemfireUserRepository(restTemplate, new ObjectMapper(), properties);
    }

    @Test
    void shouldSaveUsingUsernameAsCacheKey() {
        User user = new User("ahello123", "hello@abc.com",
                new Address("123 Hello Street", "Baroda", "India"));

        server.expect(once(), requestTo("http://localhost:7070/gemfire-api/users/ahello123"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess());

        repository.save(user);

        server.verify();
    }

    @Test
    void shouldExportUsersAsList() {
        server.expect(once(), requestTo("http://localhost:7070/gemfire-api/users?limit=ALL"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [
                          {
                            "username": "ahello123",
                            "email": "hello@abc.com",
                            "address": {
                              "street": "123 Hello Street",
                              "city": "Baroda",
                              "country": "India"
                            }
                          }
                        ]
                        """, MediaType.APPLICATION_JSON));

        List<User> users = repository.findAll();

        assertThat(users).hasSize(1);
        assertThat(users.getFirst().getAddress().getCity()).isEqualTo("Baroda");
    }

    @Test
    void shouldExportUsersFromGeodeWrappedResponse() {
        server.expect(once(), requestTo("http://localhost:7070/gemfire-api/users?limit=ALL"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "users": [
                            {
                              "username": "ahello123",
                              "email": "hello@abc.com",
                              "address": {
                                "street": "123 Hello Street",
                                "city": "Baroda",
                                "country": "India"
                              }
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<User> users = repository.findAll();

        assertThat(users).hasSize(1);
        assertThat(users.getFirst().getUsername()).isEqualTo("ahello123");
    }
}
