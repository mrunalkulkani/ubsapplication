package com.example.ubstestapplication.parser;

import com.example.ubstestapplication.model.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CsvParserTest {

    private final CsvParser parser = new CsvParser();

    @Test
    void shouldParseCsvPayloadWithHeader() {
        String payload = """
                username,email,street,city,country
                ahello123,hello@abc.com,123 Hello Street,Baroda,India
                """;

        User user = parser.parse(payload);

        assertThat(user.getUsername()).isEqualTo("ahello123");
        assertThat(user.getEmail()).isEqualTo("hello@abc.com");
        assertThat(user.getAddress().getStreet()).isEqualTo("123 Hello Street");
    }
}
