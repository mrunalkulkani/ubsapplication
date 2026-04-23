package com.example.ubstestapplication.controller;

import com.example.ubstestapplication.exception.GlobalExceptionHandler;
import com.example.ubstestapplication.factory.ParserFactory;
import com.example.ubstestapplication.model.Address;
import com.example.ubstestapplication.model.User;
import com.example.ubstestapplication.parser.CsvParser;
import com.example.ubstestapplication.parser.JsonParser;
import com.example.ubstestapplication.parser.XmlParser;
import com.example.ubstestapplication.repository.UserRepository;
import com.example.ubstestapplication.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {

    private MockMvc mockMvc;
    private InMemoryUserRepository userRepository;

    @BeforeEach
    void setUp() {
        ParserFactory parserFactory = new ParserFactory(List.of(
                new JsonParser(new ObjectMapper()),
                new CsvParser(),
                new XmlParser()
        ));
        userRepository = new InMemoryUserRepository();
        UserService userService = new UserService(parserFactory, userRepository);

        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setMessageConverters(new MappingJackson2HttpMessageConverter(new ObjectMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldImportUser() throws Exception {
        mockMvc.perform(post("/api/users/import/json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "ahello123",
                                  "email": "hello@abc.com",
                                  "address": {
                                    "street": "123 Hello Street",
                                    "city": "Baroda",
                                    "country": "India"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("ahello123"))
                .andExpect(jsonPath("$.address.country").value("India"));
    }

    @Test
    void shouldExportUsersAsJson() throws Exception {
        userRepository.save(
                new User("ahello123", "hello@abc.com",
                        new Address("123 Hello Street", "Baroda", "India"))
        );

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("hello@abc.com"))
                .andExpect(jsonPath("$[0].address.street").value("123 Hello Street"));
    }

    private static class InMemoryUserRepository implements UserRepository {

        private final List<User> users = new ArrayList<>();

        @Override
        public void save(User user) {
            users.removeIf(existing -> existing.getUsername().equals(user.getUsername()));
            users.add(user);
        }

        @Override
        public List<User> findAll() {
            return List.copyOf(users);
        }
    }
}
