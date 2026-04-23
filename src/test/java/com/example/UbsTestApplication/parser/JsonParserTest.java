package com.example.ubstestapplication.parser;

import com.example.ubstestapplication.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JsonParserTest {

    private final JsonParser parser = new JsonParser(new ObjectMapper());

    @Test
    void shouldParseJsonPayload() {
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

        User user = parser.parse(payload);

        assertThat(user.getUsername()).isEqualTo("ahello123");
        assertThat(user.getAddress().getCity()).isEqualTo("Baroda");
    }
}
