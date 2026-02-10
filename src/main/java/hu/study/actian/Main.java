package hu.study.actian;

import hu.study.actian.jvi.BasicCrudExample;
import hu.study.actian.jvi.QueryExample;
import hu.study.actian.jvi.RelationshipExample;
import hu.study.actian.jpa.JpaExample;

/**
 * Actian NoSQL Object Database - Pilot / Proof of Technology
 *
 * Belepesi pont az osszes pilot pelda futtatásahoz.
 */
public class Main {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "all";

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║  Actian NoSQL Object Database Pilot     ║");
        System.out.println("║  Proof of Technology                    ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println();

        switch (mode.toLowerCase()) {
            case "crud":
                System.out.println(">> JVI CRUD peldak futtatasa...");
                new BasicCrudExample().runAll();
                break;

            case "query":
                System.out.println(">> VQL Query peldak futtatasa...");
                new QueryExample().runAll();
                break;

            case "relationship":
            case "rel":
                System.out.println(">> Relationship peldak futtatasa...");
                new RelationshipExample().runAll();
                break;

            case "jpa":
                System.out.println(">> JPA peldak futtatasa...");
                new JpaExample().runAll();
                break;

            case "all":
            default:
                System.out.println(">> Osszes pelda futtatasa...\n");

                System.out.println("--- 1/4: JVI CRUD ---");
                new BasicCrudExample().runAll();

                System.out.println("\n--- 2/4: VQL Query ---");
                new QueryExample().runAll();

                System.out.println("\n--- 3/4: Relationships ---");
                new RelationshipExample().runAll();

                System.out.println("\n--- 4/4: JPA ---");
                new JpaExample().runAll();
                break;
        }

        System.out.println("\n========================================");
        System.out.println(" Pilot befejezve.");
        System.out.println("========================================");
    }
}
