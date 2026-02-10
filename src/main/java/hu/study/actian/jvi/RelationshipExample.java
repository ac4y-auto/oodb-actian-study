package hu.study.actian.jvi;

import com.versant.trans.TransSession;
import hu.study.actian.model.Address;
import hu.study.actian.model.Person;
import hu.study.actian.model.Project;

import java.util.List;

/**
 * Objektum-kapcsolatok (relationship) bemutatasa.
 *
 * Az OODBMS egyik fo elonye az ORM-mel szemben:
 * - 1:1, 1:N, N:M kapcsolatok nativan tarolodnak
 * - Nincs szukseg foreign key-ekre vagy join table-okra
 * - Az objektum-graf navigacio transzparens es hatekony
 * - Bidirectional kapcsolatok termeszetesek
 */
public class RelationshipExample {

    private static final String DB_URL = "pilotdb@localhost";

    /**
     * 1:1 kapcsolat bemutatasa - Person -> Address
     */
    public void oneToOneExample() {
        System.out.println("\n=== 1:1 kapcsolat: Person -> Address ===");

        TransSession session = new TransSession(DB_URL);
        try {
            Address address = new Address("Deak Ferenc ter 1.", "Budapest", "1052", "Magyarorszag");
            Person person = new Person("Molnar Gabor", 40, "molnar@example.com", address);

            session.makeRoot("rel-person-1", person);
            session.commit();

            // Uj session - visszaolvassuk
            TransSession session2 = new TransSession(DB_URL);
            Person loaded = (Person) session2.findRoot("rel-person-1");

            // Transzparens navigacio - nincs lazy loading problema!
            System.out.println("Szemely: " + loaded.getName());
            System.out.println("Cim varos: " + loaded.getAddress().getCity());
            System.out.println("Cim utca: " + loaded.getAddress().getStreet());

            session2.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * 1:N kapcsolat bemutatasa - Person -> List<Project>
     */
    public void oneToManyExample() {
        System.out.println("\n=== 1:N kapcsolat: Person -> Projects ===");

        TransSession session = new TransSession(DB_URL);
        try {
            Person person = new Person("Horvath Zita", 33);

            // Tobb projekt hozzaadasa - egyszeruen List-be tesszuk
            person.addProject(new Project("Frontend", "UI fejlesztes"));
            person.addProject(new Project("Backend", "API fejlesztes"));
            person.addProject(new Project("DevOps", "Infrastruktura"));

            session.makeRoot("rel-person-2", person);
            session.commit();

            // Visszaolvassuk es navigalunk
            TransSession session2 = new TransSession(DB_URL);
            Person loaded = (Person) session2.findRoot("rel-person-2");

            System.out.println(loaded.getName() + " projektjei:");
            for (Project p : loaded.getProjects()) {
                System.out.println("  - " + p.getName() + ": " + p.getDescription());
            }

            session2.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * N:M kapcsolat bemutatasa - Person <-> Project bidirectional
     */
    public void manyToManyExample() {
        System.out.println("\n=== N:M kapcsolat: Person <-> Project (bidirectional) ===");

        TransSession session = new TransSession(DB_URL);
        try {
            Person alice = new Person("Kovacs Alice", 29);
            Person bob = new Person("Fekete Bob", 34);
            Person charlie = new Person("Barna Charlie", 27);

            Project web = new Project("WebApp", "Web alkalmazas fejlesztes");
            Project mobile = new Project("MobileApp", "Mobil alkalmazas fejlesztes");

            // Alice mindket projekten dolgozik
            alice.addProject(web);
            alice.addProject(mobile);

            // Bob csak a web projekten
            bob.addProject(web);

            // Charlie csak a mobil projekten
            charlie.addProject(mobile);

            session.makeRoot("rel-alice", alice);
            session.makeRoot("rel-bob", bob);
            session.makeRoot("rel-charlie", charlie);
            session.makeRoot("rel-web", web);
            session.makeRoot("rel-mobile", mobile);

            session.commit();

            // Visszaolvassuk es mindket iranyt ellenorizzuk
            TransSession session2 = new TransSession(DB_URL);

            // Person -> Project irany
            Person loadedAlice = (Person) session2.findRoot("rel-alice");
            System.out.println(loadedAlice.getName() + " projektjei:");
            for (Project p : loadedAlice.getProjects()) {
                System.out.println("  - " + p.getName());
            }

            // Project -> Person irany (bidirectional!)
            Project loadedWeb = (Project) session2.findRoot("rel-web");
            System.out.println("\n" + loadedWeb.getName() + " tagjai:");
            for (Person p : loadedWeb.getMembers()) {
                System.out.println("  - " + p.getName());
            }

            Project loadedMobile = (Project) session2.findRoot("rel-mobile");
            System.out.println("\n" + loadedMobile.getName() + " tagjai:");
            for (Person p : loadedMobile.getMembers()) {
                System.out.println("  - " + p.getName());
            }

            session2.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * Deep graph navigacio bemutatasa
     */
    public void deepNavigationExample() {
        System.out.println("\n=== Deep Graph Navigacio ===");

        TransSession session = new TransSession(DB_URL);
        try {
            // Visszaolvassuk es melyen navigalunk
            Person alice = (Person) session.findRoot("rel-alice");

            // Person -> Project -> Members -> Address
            // Egesz objektum graf bejaras egyetlen session-ben
            System.out.println("Kiindulas: " + alice.getName());
            for (Project project : alice.getProjects()) {
                System.out.println("  Projekt: " + project.getName());
                for (Person member : project.getMembers()) {
                    System.out.println("    Tag: " + member.getName()
                            + (member.getAddress() != null
                            ? " (" + member.getAddress().getCity() + ")"
                            : ""));
                }
            }

            session.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * Osszes relationship pelda futtatasa
     */
    public void runAll() {
        System.out.println("========================================");
        System.out.println(" Actian NoSQL - Relationship Pilot");
        System.out.println("========================================");

        oneToOneExample();
        oneToManyExample();
        manyToManyExample();
        deepNavigationExample();

        System.out.println("\n=== Relationship pilot befejezve ===");
    }
}
