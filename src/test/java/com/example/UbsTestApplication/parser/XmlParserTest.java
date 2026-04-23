package com.example.ubstestapplication.parser;

import com.example.ubstestapplication.model.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class XmlParserTest {

    private final XmlParser parser = new XmlParser();

    @Test
    void shouldParseXmlPayload() {
        String payload = """
                <user>
                    <username>ahello123</username>
                    <email>hello@abc.com</email>
                    <address>
                        <street>123 Hello Street</street>
                        <city>Baroda</city>
                        <country>India</country>
                    </address>
                </user>
                """;

        User user = parser.parse(payload);

        assertThat(user.getUsername()).isEqualTo("ahello123");
        assertThat(user.getAddress().getCountry()).isEqualTo("India");
    }
}
