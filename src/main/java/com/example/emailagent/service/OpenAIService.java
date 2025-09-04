package com.example.emailagent.service;

import java.io.IOException;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class OpenAIService {
    @Value("${openai.api.key}")
    private String openaiApiKey;

    public String generateEmailBody(String prompt) throws IOException {
        String endpoint = "https://api.openai.com/v1/chat/completions";
        String model = "gpt-3.5-turbo";
        String requestBody = "{" +
                "\"model\": \"" + model + "\"," +
                "\"messages\": [{\"role\": \"user\", \"content\": " + new ObjectMapper().writeValueAsString(prompt) + "}]" +
                "}";

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(endpoint);
            post.setHeader("Authorization", "Bearer " + openaiApiKey);
            post.setHeader("Content-Type", "application/json");
            post.setEntity(new StringEntity(requestBody, ContentType.APPLICATION_JSON));
            String response = client.execute(post, httpResponse -> new String(httpResponse.getEntity().getContent().readAllBytes()));
            JsonNode jsonNode = new ObjectMapper().readTree(response);
            return jsonNode.get("choices").get(0).get("message").get("content").asText();
        }
    }
}
