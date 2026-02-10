package hu.study.actian.jvi;

import com.versant.trans.TransSession;
import com.versant.trans.QueryResult;
import com.versant.trans.VQLQuery;
import hu.study.actian.model.Person;
import hu.study.actian.model.Project;
import hu.study.actian.model.Address;

import java.util.Enumeration;

/**
 * VQL (Versant Query Language) lekerdezes peldak.
 *
 * A VQL egy objektum-orientalt lekerdezo nyelv, amely:
 * - Osztaly-alapu (nem tabla-alapu) lekerdezeseket tamogat
 * - Komplex objektum-navigaciot tesz lehetove
 * - Nincs szukseg JOIN-okra - az objektum-graf navigalas nativ
 */
public class QueryExample {

    private static final String DB_URL = "pilotdb@localhost";

    /**
     * Teszt adatok feltoltese a lekerdezesekhez
     */
    public void setupTestData() {
        System.out.println("\n=== Teszt adatok feltoltese ===");

        TransSession session = new TransSession(DB_URL);
        try {
            // Szemelyek kulonbozo korral es cimu
            Address bpAddress = new Address("Vaci utca 10.", "Budapest", "1052", "Magyarorszag");
            Address debAddress = new Address("Piac utca 5.", "Debrecen", "4024", "Magyarorszag");
            Address szegedAddr = new Address("Karasz utca 1.", "Szeged", "6720", "Magyarorszag");

            Person p1 = new Person("Kiss Janos", 35, "kiss@example.com", bpAddress);
            Person p2 = new Person("Nagy Eva", 28, "nagy@example.com", debAddress);
            Person p3 = new Person("Szabo Peter", 42, "szabo@example.com", szegedAddr);
            Person p4 = new Person("Toth Anna", 31, "toth@example.com", bpAddress);
            Person p5 = new Person("Varga Miklos", 55, "varga@example.com", debAddress);

            Project proj1 = new Project("Alpha", "Elso projekt");
            Project proj2 = new Project("Beta", "Masodik projekt");
            Project proj3 = new Project("Gamma", "Harmadik projekt");

            p1.addProject(proj1);
            p1.addProject(proj2);
            p2.addProject(proj1);
            p3.addProject(proj2);
            p3.addProject(proj3);
            p4.addProject(proj3);

            session.makeRoot("query-p1", p1);
            session.makeRoot("query-p2", p2);
            session.makeRoot("query-p3", p3);
            session.makeRoot("query-p4", p4);
            session.makeRoot("query-p5", p5);
            session.makeRoot("query-proj1", proj1);
            session.makeRoot("query-proj2", proj2);
            session.makeRoot("query-proj3", proj3);

            session.commit();
            System.out.println("5 szemely es 3 projekt letrehozva.");

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * 1. pelda: Osszes Person lekerdezese
     */
    public void queryAllPersons() {
        System.out.println("\n=== Osszes Person lekerdezese ===");

        TransSession session = new TransSession(DB_URL);
        try {
            VQLQuery query = new VQLQuery(session,
                    "select selfoid from hu.study.actian.model.Person");
            QueryResult result = query.execute();

            Enumeration<?> en = result.elements();
            int count = 0;
            while (en.hasMoreElements()) {
                Person person = (Person) en.nextElement();
                System.out.println("  " + person);
                count++;
            }
            System.out.println("Osszesen: " + count + " szemely");

            session.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * 2. pelda: Szurt lekerdezes - 30 evnel idosebb szemelyek
     */
    public void queryByAge() {
        System.out.println("\n=== 30 evnel idosebb szemelyek ===");

        TransSession session = new TransSession(DB_URL);
        try {
            VQLQuery query = new VQLQuery(session,
                    "select selfoid from hu.study.actian.model.Person where age > 30");
            QueryResult result = query.execute();

            Enumeration<?> en = result.elements();
            while (en.hasMoreElements()) {
                Person person = (Person) en.nextElement();
                System.out.println("  " + person.getName() + " (kor: " + person.getAge() + ")");
            }

            session.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * 3. pelda: String alapu szures - nev tartalmazza
     */
    public void queryByName() {
        System.out.println("\n=== Nev alapjan szures (tartalmazza: 'a') ===");

        TransSession session = new TransSession(DB_URL);
        try {
            // VQL string muveletek
            VQLQuery query = new VQLQuery(session,
                    "select selfoid from hu.study.actian.model.Person where name like '%a%'");
            QueryResult result = query.execute();

            Enumeration<?> en = result.elements();
            while (en.hasMoreElements()) {
                Person person = (Person) en.nextElement();
                System.out.println("  " + person.getName());
            }

            session.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * 4. pelda: Osszes aktiv projekt lekerdezese
     */
    public void queryActiveProjects() {
        System.out.println("\n=== Aktiv projektek ===");

        TransSession session = new TransSession(DB_URL);
        try {
            VQLQuery query = new VQLQuery(session,
                    "select selfoid from hu.study.actian.model.Project where active == true");
            QueryResult result = query.execute();

            Enumeration<?> en = result.elements();
            while (en.hasMoreElements()) {
                Project project = (Project) en.nextElement();
                System.out.println("  " + project.getName()
                        + " - tagok: " + project.getMembers().size());
            }

            session.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * 5. pelda: Osszetett lekerdezes - kor es cim alapjan
     */
    public void queryComplex() {
        System.out.println("\n=== Osszetett lekerdezes: kor > 30 ===");

        TransSession session = new TransSession(DB_URL);
        try {
            // Kombinalt feltetel
            VQLQuery query = new VQLQuery(session,
                    "select selfoid from hu.study.actian.model.Person "
                            + "where age > 30 order by age asc");
            QueryResult result = query.execute();

            Enumeration<?> en = result.elements();
            while (en.hasMoreElements()) {
                Person person = (Person) en.nextElement();
                System.out.println("  " + person.getName()
                        + " (kor: " + person.getAge() + ")"
                        + " - cim: " + person.getAddress());
            }

            session.commit();

        } catch (Exception e) {
            session.rollback();
            throw e;
        }
    }

    /**
     * Osszes query pelda futtatasa
     */
    public void runAll() {
        System.out.println("========================================");
        System.out.println(" Actian NoSQL - VQL Query Pilot");
        System.out.println("========================================");

        setupTestData();
        queryAllPersons();
        queryByAge();
        queryByName();
        queryActiveProjects();
        queryComplex();

        System.out.println("\n=== Query pilot befejezve ===");
    }
}
