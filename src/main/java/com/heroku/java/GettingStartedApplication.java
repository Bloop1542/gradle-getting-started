package com.heroku.java;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

@SpringBootApplication
@Controller
public class GettingStartedApplication {
    private final DataSource dataSource;

    @Autowired
    public GettingStartedApplication(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/database")
    String database(Map<String, Object> model) {
        // REQUIRED: Print statement for Section 10 - Replace "Alec Conn" with your name
        System.out.println("Alec Conn: Database endpoint accessed - inserting new record");

        try (Connection connection = dataSource.getConnection()) {
            final var statement = connection.createStatement();

            // Create table with timestamp and random string columns
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string (tick timestamp, random_string varchar(50))");

            // Insert current timestamp and random string
            String randomString = getRandomString();
            statement.executeUpdate("INSERT INTO table_timestamp_and_random_string VALUES (now(), '" + randomString + "')");

            // Retrieve all records
            final var resultSet = statement.executeQuery("SELECT tick, random_string FROM table_timestamp_and_random_string ORDER BY tick DESC");

            final var output = new ArrayList<>();
            while (resultSet.next()) {
                output.add("Timestamp: " + resultSet.getTimestamp("tick") +
                        " | Random String: " + resultSet.getString("random_string"));
            }

            model.put("records", output);
            return "database";

        } catch (Throwable t) {
            model.put("message", t.getMessage());
            return "error";
        }
    }

    // REQUIRED: Method to generate random string (Section 9)
    private String getRandomString() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(10);
        Random random = new Random();

        for (int i = 0; i < 10; i++) {
            int index = random.nextInt(characters.length());
            sb.append(characters.charAt(index));
        }
        return sb.toString();
    }

    // EXTRA CREDIT: HTML input form endpoint (Section 11)
    @GetMapping("/dbinput")
    public String dbInputForm() {
        return "dbinput";
    }

    // EXTRA CREDIT: Handle form submission
    @PostMapping("/dbinput")
    public String handleDbInput(@RequestParam("userInput") String userInput, Map<String, Object> model) {
        System.out.println("Alec Conn: User submitted input: " + userInput);

        try (Connection connection = dataSource.getConnection()) {
            final var statement = connection.createStatement();

            // Ensure table exists
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string (tick timestamp, random_string varchar(50))");

            // Insert user input with timestamp
            statement.executeUpdate("INSERT INTO table_timestamp_and_random_string VALUES (now(), '" + userInput + "')");

            model.put("message", "Successfully added your input to the database!");
            return "dbinput_success";

        } catch (Throwable t) {
            model.put("error", "Failed to add input: " + t.getMessage());
            return "dbinput";
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(GettingStartedApplication.class, args);
    }
}