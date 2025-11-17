package com.example.agent;


import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.Behaviors;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;


import java.io.IOException;
import java.util.concurrent.CompletableFuture;


public class SummaryAgent {


    public static class SummaryRequest {
        public final String searchResults;
        public SummaryRequest(String searchResults) { this.searchResults = searchResults; }
    }


    private static final OkHttpClient client = new OkHttpClient.Builder()
            .callTimeout(java.time.Duration.ofSeconds(60))
            .build();


    // replace with your key


    public static Behavior<SummaryRequest> create() {
        return Behaviors.receive(SummaryRequest.class)
                .onMessage(SummaryRequest.class, msg -> {


                    System.out.println("===== RAW SEARCH RESULTS =====");
                    System.out.println(msg.searchResults);


                    // async call to OpenAI
                    CompletableFuture.supplyAsync(() -> callOpenAI(msg.searchResults))
                            .thenAccept(summary -> {
                                System.out.println("===== AI SUMMARY =====");
                                System.out.println(summary);
                                System.out.println("=============================");
                            });


                    return Behaviors.same();
                })
                .build();
    }


    private static String callOpenAI(String prompt) {
        String json = new JSONObject()
                .put("model", "gpt-4o-mini")
                .put("messages", new JSONArray()
                        .put(new JSONObject()
                                .put("role", "user")
                                .put("content", prompt)))
                .toString();


        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .addHeader("Authorization", "Bearer " + OPENAI_API_KEY)
                .post(RequestBody.create(json, MediaType.get("application/json")))
                .build();


        try (Response response = client.newCall(request).execute()) {
            if (response.body() != null) {
                JSONObject obj = new JSONObject(response.body().string());
                return obj.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");
            } else {
                return "Error: Empty response from OpenAI.";
            }
        } catch (IOException e) {
            return "Error calling OpenAI: " + e.getMessage();
        }
    }
}
