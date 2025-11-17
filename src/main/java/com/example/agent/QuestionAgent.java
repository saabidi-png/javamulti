package com.example.agent;


import akka.actor.typed.Behavior;
import akka.actor.typed.ActorRef;
import akka.actor.typed.javadsl.Behaviors;


public class QuestionAgent {


    public interface Command {}


    public static class Ask implements Command {
        public final String question;
        public Ask(String question) { this.question = question; }
    }


    public static Behavior<Command> create(ActorRef<SearchAgent.SearchRequest> searchAgent,
                                           ActorRef<SummaryAgent.SummaryRequest> summaryAgent) {
        return Behaviors.receive(Command.class)
                .onMessage(Ask.class, msg -> {
                    System.out.println("[QuestionAgent] Received user question: " + msg.question);
                    System.out.println("[QuestionAgent] Sending question to SearchAgent...");
                    searchAgent.tell(new SearchAgent.SearchRequest(msg.question, summaryAgent));
                    return Behaviors.same();
                })
                .build();
    }
}
