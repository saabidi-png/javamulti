package com.example.agent;


import akka.actor.typed.ActorRef;
import akka.actor.typed.ActorSystem;


import java.util.Scanner;


public class Main {
    public static void main(String[] args) {


        ActorRef<SummaryAgent.SummaryRequest> summaryAgent =
                ActorSystem.create(SummaryAgent.create(), "SummaryAgentSystem");


        ActorRef<SearchAgent.SearchRequest> searchAgent =
                ActorSystem.create(SearchAgent.create(), "SearchAgentSystem");


        ActorRef<QuestionAgent.Command> questionAgent =
                ActorSystem.create(QuestionAgent.create(searchAgent, summaryAgent), "QuestionAgentSystem");


        Scanner scanner = new Scanner(System.in);
        System.out.println("Ask a question (type 'exit' to quit):");


        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine();
            if (input.equalsIgnoreCase("exit")) break;
            questionAgent.tell(new QuestionAgent.Ask(input));
        }


        scanner.close();
        System.exit(0);
    }
}
