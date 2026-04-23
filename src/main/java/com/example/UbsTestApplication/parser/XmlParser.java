package com.example.ubstestapplication.parser;

import com.example.ubstestapplication.exception.InvalidInputException;
import com.example.ubstestapplication.model.User;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import org.springframework.stereotype.Component;

import java.io.StringReader;

@Component
public class XmlParser implements ParserStrategy {

    @Override
    public String supportedType() {
        return "xml";
    }

    @Override
    public User parse(String input) {
        try {
            JAXBContext context = JAXBContext.newInstance(User.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            return (User) unmarshaller.unmarshal(new StringReader(input));
        } catch (Exception exception) {
            throw new InvalidInputException("Invalid XML payload", exception);
        }
    }
}
