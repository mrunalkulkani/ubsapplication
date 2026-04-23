package com.example.ubstestapplication.parser;

import com.example.ubstestapplication.exception.InvalidInputException;
import com.example.ubstestapplication.model.Address;
import com.example.ubstestapplication.model.User;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringReader;
import java.util.Locale;

@Component
public class CsvParser implements ParserStrategy {

    @Override
    public String supportedType() {
        return "csv";
    }

    @Override
    public User parse(String input) {
        try (CSVReader reader = new CSVReader(new StringReader(input))) {
            String[] firstRow = reader.readNext();
            String[] dataRow = reader.readNext();

            if (firstRow == null) {
                throw new InvalidInputException("CSV payload is empty");
            }

            String[] values;
            if (isHeaderRow(firstRow)) {
                if (dataRow == null) {
                    throw new InvalidInputException("CSV payload must contain a data row");
                }
                values = dataRow;
            } else {
                values = firstRow;
            }

            if (values.length < 5) {
                throw new InvalidInputException(
                        "CSV payload must contain username,email,street,city,country"
                );
            }

            Address address = new Address(values[2].trim(), values[3].trim(), values[4].trim());
            return new User(values[0].trim(), values[1].trim(), address);
        } catch (IOException | CsvValidationException exception) {
            throw new InvalidInputException("Invalid CSV payload", exception);
        }
    }

    private boolean isHeaderRow(String[] row) {
        if (row.length < 5) {
            return false;
        }

        return "username".equals(normalize(row[0]))
                && "email".equals(normalize(row[1]))
                && "street".equals(normalize(row[2]))
                && "city".equals(normalize(row[3]))
                && "country".equals(normalize(row[4]));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
