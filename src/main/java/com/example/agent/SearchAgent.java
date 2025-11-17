package com.example.agent;


import akka.actor.typed.Behavior;
import akka.actor.typed.ActorRef;
import akka.actor.typed.javadsl.Behaviors;
import okhttp3.*;
import org.json.JSONObject;


import java.io.IOException;
import java.util.concurrent.CompletableFuture;


public class SearchAgent {


    public static class SearchRequest {
        public final String query;
        public final ActorRef<SummaryAgent.SummaryRequest> replyTo;


        public SearchRequest(String query, ActorRef<SummaryAgent.SummaryRequest> replyTo) {
            this.query = query;
            this.replyTo = replyTo;
        }
    }


    private static final OkHttpClient client = new OkHttpClient();
    //will add serper


    public static Behavior<SearchRequest> create() {
        return Behaviors.receive(SearchRequest.class)
                .onMessage(SearchRequest.class, msg -> {


                    System.out.println("[SearchAgent] Searching for: " + msg.query);
                    System.out.println("[SearchAgent] Calling Serper API...");


                    // async call
                    CompletableFuture.supplyAsync(() -> callSerper(msg.query))
                            .thenAccept(result -> msg.replyTo.tell(new SummaryAgent.SummaryRequest(result)));


                    return Behaviors.same();
                })
                .build();
    }


    private static String callSerper(String query) {
        String json = new JSONObject().put("q", query).toString();


        Request request = new Request.Builder()
                .url("https://google.serper.dev/search") // old working Google endpoint
                .addHeader("X-API-KEY", SERPER_API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(json, MediaType.get("application/json")))
                .build();


        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null) return "Empty response from Serper.";


            JSONObject obj = new JSONObject(response.body().string());
            StringBuilder sb = new StringBuilder("Search Results:\n");


            var results = obj.optJSONArray("organic");
            if (results != null) {
                for (int i = 0; i < Math.min(results.length(), 3); i++) {
                    JSONObject r = results.getJSONObject(i);
                    sb.append("- ").append(r.optString("title"))
                            .append(": ").append(r.optString("link")).append("\n");
                }
            } else {
                sb.append("No organic results found.\n");
            }


            return sb.toString();


        } catch (IOException e) {
            return "Error calling Serper: " + e.getMessage();
        }
    }
}
