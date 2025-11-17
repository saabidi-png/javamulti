package com.example.agent;


import okhttp3.*;
import java.io.IOException;


public class LLMAgent {
    private static final OkHttpClient client = new OkHttpClient();
    private static final String API_KEY = System.getenv("OPENAI_API_KEY");


    protected String systemPrompt;


    protected LLMAgent(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }


    protected String callLLM(String userInput) {
        if (API_KEY == null) {
            return "Error: missing OpenAI API key.";
        }
        String json = "{ \"model\": \"gpt-4o-mini\", " +
                "\"messages\": [" +
                "{\"role\": \"system\", \"content\": \"" + systemPrompt + "\"}," +
                "{\"role\": \"user\", \"content\": \"" + userInput + "\"}" +
                "] }";


        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .addHeader("Authorization", "Bearer " + API_KEY)
                .post(RequestBody.create(json, MediaType.get("application/json")))
                .build();


        try (Response response = client.newCall(request).execute()) {
            if (response.body() != null) {
                return response.body().string();
            } else {
                return "Error: empty response from LLM.";
            }
        } catch (IOException e) {
            return "Error calling LLM: " + e.getMessage();
        }
    }
}
