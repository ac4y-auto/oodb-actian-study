package hu.study.actian.jvi;

import com.versant.trans.TransSession;
import hu.study.actian.model.Address;
import hu.study.actian.model.Person;
import hu.study.actian.model.Project;

/**
 * Alapveto CRUD muveletek bemutatasa JVI (Java Versant Interface) segitsegevel.
 *
 * A JVI transzparens binding modellt hasznal:
 * - Az objektumok automatikusan perzisztensek lesznek, amint a session kezeli oket
 * - Nincs szukseg save()/persist() hivasra, a commit menti a valtozasokat
 * - Az objektum-graf navigacio transzparens (lazy loading)
 */
public class BasicCrudExample {

    private static final String DB_URL = "pilotdb@localhost";

    /**
     * CREATE - Uj objektumok letrehozasa es tarolasa
     */
    public void createExample() {
        System.out.println("\n=== CREATE - Objektumok letrehozasa ===");

        TransSession session = new TransSession(DB_URL);
        try {
            // Komplex objektum-graf letrehozasa
            Address address = new Address(
                    "Kossuth Lajos utca 1.",
                    "Budapest",
                    "1055",
                    "Magyarorszag"
            );

            Person person = new Person("Kiss Janos", 35, "kiss.janos@example.com", address);

            Project project = new Project("OODBMS Pilot", "Actian NoSQL kiertekeles");
            person.addProject(project);

            // Root objektumkent regisztraljuk - igy kesobb nev alapjan visszakerhetjuk
            session.makeRoot("pilot-person-1", person);
            session.makeRoot("pilot-project-1", project);

            // Commit menti az egesz objektum grafot (Person + Address + Project)
            session.commit();
            System.out.println("Letrehozva: " + person);
            System.out.println("Letrehozva: " + project);

        } catch (Exception e) {
            session.rollback();
            System.err.println("Hiba a letrehozas soran: " + e.getMessage());
            throw e;
        }
    }

    /**
     * READ - Objektumok visszaolvasasa
     */
    public void readExample() {
        System.out.println("\n=== READ - Objektumok visszaolvasasa ===");

        TransSession session = new TransSession(DB_URL);
        try {
            // Root nev alapjan visszakeressuk az objektumot
            Person person = (Person) session.findRoot("pilot-person-1");

            if (person != null) {
                System.out.println("Szemely: " + person.getName());
                System.out.println("Kor: " + person.getAge());
                System.out.println("Email: " + person.getEmail());

                // Az Address objektumra navigalas transzparens - nincs kulon JOIN!
                Address addr = person.getAddress();
                if (addr != null) {
                    System.out.println("Cim: " + addr);
                }

                // A projektek listajara navigalas is transzparens
                System.out.println("Projektek szama: " + person.getProjects().size());
                for (Project p : person.getProjects()) {
                    System.out.println("  - " + p.getName() + ": " + p.getDescription());
                }
            } else {
                System.out.println("Nem talalhato a 'pilot-person-1' root objektum.");
            }

            session.commit();

        } catch (Exception e) {
            session.rollback();
            System.err.println("Hiba az olvasas soran: " + e.getMessage());
            throw e;
        }
    }

    /**
     * UPDATE - Objektumok modositasa
     */
    public void updateExample() {
        System.out.println("\n=== UPDATE - Objektumok modositasa ===");

        TransSession session = new TransSession(DB_URL);
        try {
            Person person = (Person) session.findRoot("pilot-person-1");

            if (person != null) {
                // Egyszeruen modositjuk az objektumot - nincs merge()/update()!
                person.setAge(36);
                person.setEmail("janos.kiss@newdomain.com");

                // Uj cim beallitasa
                person.setAddress(new Address(
                        "Andrassy ut 60.",
                        "Budapest",
                        "1062",
                        "Magyarorszag"
                ));

                // Uj projekt hozzaadasa
                Project newProject = new Project("Phase 2", "Masodik fazis");
                person.addProject(newProject);

                // Commit menti az osszes valtozast
                session.commit();
                System.out.println("Frissitve: " + person);
            }

        } catch (Exception e) {
            session.rollback();
            System.err.println("Hiba a modositas soran: " + e.getMessage());
            throw e;
        }
    }

    /**
     * DELETE - Objektumok torlese
     */
    public void deleteExample() {
        System.out.println("\n=== DELETE - Objektumok torlese ===");

        TransSession session = new TransSession(DB_URL);
        try {
            Person person = (Person) session.findRoot("pilot-person-1");

            if (person != null) {
                System.out.println("Torles elott: " + person);

                // Root hivatkozas eltavolitasa
                session.dropRoot("pilot-person-1");

                // Objektum torlese az adatbazisbol
                session.deleteObject(person);

                session.commit();
                System.out.println("Objektum torolve.");
            }

        } catch (Exception e) {
            session.rollback();
            System.err.println("Hiba a torles soran: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Osszes CRUD muvelet futtatasa
     */
    public void runAll() {
        System.out.println("========================================");
        System.out.println(" Actian NoSQL - JVI CRUD Pilot");
        System.out.println("========================================");

        createExample();
        readExample();
        updateExample();
        readExample(); // Frissitett adatok olvasasa
        deleteExample();

        System.out.println("\n=== CRUD pilot befejezve ===");
    }
}
