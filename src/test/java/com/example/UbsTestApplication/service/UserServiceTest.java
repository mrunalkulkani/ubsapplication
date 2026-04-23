package com.example.ubstestapplication.service;

import com.example.ubstestapplication.factory.ParserFactory;
import com.example.ubstestapplication.model.Address;
import com.example.ubstestapplication.model.User;
import com.example.ubstestapplication.parser.CsvParser;
import com.example.ubstestapplication.parser.JsonParser;
import com.example.ubstestapplication.parser.XmlParser;
import com.example.ubstestapplication.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UserServiceTest {

    private final InMemoryUserRepository userRepository = new InMemoryUserRepository();
    private final UserService userService;

    UserServiceTest() {
        ParserFactory parserFactory = new ParserFactory(List.of(
                new JsonParser(new ObjectMapper()),
                new CsvParser(),
                new XmlParser()
        ));
        this.userService = new UserService(parserFactory, userRepository);
    }

    @Test
    void shouldParseAndPersistUser() {
        String payload = """
                {
                  "username": "ahello123",
                  "email": "hello@abc.com",
                  "address": {
                    "street": "123 Hello Street",
                    "city": "Baroda",
                    "country": "India"
                  }
                }
                """;

        userService.process("json", payload);

        assertThat(userRepository.findAll()).hasSize(1);
        assertThat(userRepository.findAll().getFirst().getUsername()).isEqualTo("ahello123");
    }

    @Test
    void shouldExportUsersFromClient() {
        userRepository.save(new User("ahello123", "hello@abc.com",
                new Address("123 Hello Street", "Baroda", "India")));

        List<User> users = userService.exportAll();

        assertThat(users).hasSize(1);
        assertThat(users.getFirst().getEmail()).isEqualTo("hello@abc.com");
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
