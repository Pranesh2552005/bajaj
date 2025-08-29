package com.example.bajaj_challenge;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Component
public class ChallengeRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        System.out.println("--- Starting Bajaj Finserv Health Challenge ---");

        RestTemplate restTemplate = new RestTemplate();
        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        // Replace these values with your own details
        String registrationDetails = "{\"name\": \"P Pranesh kumar\", \"regNo\": \"22BEE0105\", \"email\": \"praneshkumar.p2022@vitstudent.ac.in\"}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<String> generateRequest = new HttpEntity<>(registrationDetails, headers);

        String accessToken = "";

        // === Step 1: Generate Webhook and Get Access Token ===
        try {
            System.out.println("Sending request to generate webhook...");
            ResponseEntity<String> generateResponse = restTemplate.postForEntity(generateWebhookUrl, generateRequest, String.class);
            System.out.println("Webhook Generation Response: " + generateResponse.getBody());

            // Parse the response to get accessToken
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(generateResponse.getBody());
            accessToken = rootNode.path("accessToken").asText();

            if (accessToken.isEmpty()) {
                throw new IllegalStateException("accessToken not found in response.");
            }
            System.out.println("Successfully retrieved accessToken: " + accessToken);

        } catch (Exception e) {
            System.err.println("Error during webhook generation: " + e.getMessage());
            return; // Stop execution if we can't get the token
        }

        // === Step 2: Prepare and Submit the SQL Query ===
        String submissionUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

        // Final SQL Query (single line to avoid JSON breaking issues)
        String finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, "
                + "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME "
                + "FROM PAYMENTS p "
                + "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID "
                + "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID "
                + "WHERE DAY(p.PAYMENT_TIME) <> 1 "
                + "ORDER BY p.AMOUNT DESC "
                + "LIMIT 1;";

        try {
            // Use ObjectMapper to safely escape JSON
            ObjectMapper mapper = new ObjectMapper();
            String submissionBody = mapper.writeValueAsString(Collections.singletonMap("finalQuery", finalQuery));

            HttpHeaders submissionHeaders = new HttpHeaders();
            submissionHeaders.setContentType(MediaType.APPLICATION_JSON);
            submissionHeaders.set("Authorization", accessToken);

            HttpEntity<String> submissionRequest = new HttpEntity<>(submissionBody, submissionHeaders);

            System.out.println("Submitting the final SQL query...");
            ResponseEntity<String> submissionResponse = restTemplate.postForEntity(submissionUrl, submissionRequest, String.class);
            System.out.println("Submission Response: " + submissionResponse.getBody());
            System.out.println("--- Challenge Completed Successfully ---");

        } catch (Exception e) {
            System.err.println("Error during query submission: " + e.getMessage());
        }
    }
}
