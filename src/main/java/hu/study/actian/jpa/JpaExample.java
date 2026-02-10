package hu.study.actian.jpa;

import hu.study.actian.model.Address;
import hu.study.actian.model.Person;
import hu.study.actian.model.Project;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;

/**
 * Actian NoSQL JPA 4 interfesz pelda.
 *
 * Az Actian NoSQL JPA szabvanyos JPA interfeszt biztosit,
 * igy a meglevo JPA tudassal is hasznalhato az objektum-adatbazis.
 *
 * Elonye:
 * - Szabvanyos JPA API (EntityManager, JPQL)
 * - Konnyebb migracio relational JPA-rol
 * - Ismeros annotaciok (@Entity, @Id, stb.)
 *
 * Hatranya az ORM-es JPA-hoz kepest:
 * - Az Actian JPA alatt NEM relational DB van, hanem OODBMS
 * - Igy az objektum-grafok hatekonyabban tarolodnak
 * - Nincs impedance mismatch
 *
 * MEGJEGYZES: Ehhez szukseges az Actian NoSQL JPA 4 SDK telepitese,
 * es a persistence.xml konfiguracio.
 */
public class JpaExample {

    private static final String PERSISTENCE_UNIT = "actian-nosql";

    /**
     * JPA alapu CRUD muveletek bemutatasa
     */
    public void runAll() {
        System.out.println("========================================");
        System.out.println(" Actian NoSQL - JPA Pilot");
        System.out.println("========================================");

        EntityManagerFactory emf = null;
        try {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);

            createWithJpa(emf);
            readWithJpa(emf);
            queryWithJpql(emf);
            updateWithJpa(emf);
            deleteWithJpa(emf);

        } catch (Exception e) {
            System.err.println("JPA Hiba: " + e.getMessage());
            System.err.println("(Ellenorizd, hogy az Actian NoSQL JPA 4 SDK telepitve van-e "
                    + "es a persistence.xml konfiguracio helyes-e)");
            e.printStackTrace();
        } finally {
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
        }

        System.out.println("\n=== JPA pilot befejezve ===");
    }

    private void createWithJpa(EntityManagerFactory emf) {
        System.out.println("\n=== JPA CREATE ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Address address = new Address("Szabadsag ter 1.", "Budapest", "1054", "Magyarorszag");
            Person person = new Person("Kiraly Laszlo", 45, "kiraly@example.com", address);

            Project project = new Project("JPA Pilot", "JPA interfesz kiertekeles");
            person.addProject(project);

            em.persist(person);
            em.persist(project);

            em.getTransaction().commit();
            System.out.println("JPA-val letrehozva: " + person);

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private void readWithJpa(EntityManagerFactory emf) {
        System.out.println("\n=== JPA READ ===");

        EntityManager em = emf.createEntityManager();
        try {
            // JPQL lekerdezes
            TypedQuery<Person> query = em.createQuery(
                    "SELECT p FROM Person p WHERE p.name = :name", Person.class);
            query.setParameter("name", "Kiraly Laszlo");

            List<Person> results = query.getResultList();
            for (Person person : results) {
                System.out.println("Talalt: " + person);
                if (person.getAddress() != null) {
                    System.out.println("  Cim: " + person.getAddress());
                }
            }

        } finally {
            em.close();
        }
    }

    private void queryWithJpql(EntityManagerFactory emf) {
        System.out.println("\n=== JPA JPQL Query ===");

        EntityManager em = emf.createEntityManager();
        try {
            // Osszes szemely
            TypedQuery<Person> allQuery = em.createQuery(
                    "SELECT p FROM Person p", Person.class);
            System.out.println("Osszes szemely: " + allQuery.getResultList().size());

            // Kor alapjan szurt lekerdezes
            TypedQuery<Person> ageQuery = em.createQuery(
                    "SELECT p FROM Person p WHERE p.age > :minAge ORDER BY p.age",
                    Person.class);
            ageQuery.setParameter("minAge", 30);

            List<Person> older = ageQuery.getResultList();
            System.out.println("30 evnel idosebbek:");
            for (Person p : older) {
                System.out.println("  " + p.getName() + " (" + p.getAge() + ")");
            }

            // Aggregacio
            Long count = em.createQuery(
                    "SELECT COUNT(p) FROM Person p WHERE p.age > 30", Long.class)
                    .getSingleResult();
            System.out.println("30 evnel idosebbek szama: " + count);

        } finally {
            em.close();
        }
    }

    private void updateWithJpa(EntityManagerFactory emf) {
        System.out.println("\n=== JPA UPDATE ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            TypedQuery<Person> query = em.createQuery(
                    "SELECT p FROM Person p WHERE p.name = :name", Person.class);
            query.setParameter("name", "Kiraly Laszlo");

            Person person = query.getSingleResult();
            person.setAge(46);
            person.setEmail("laszlo.kiraly@newdomain.com");

            // Az Actian JPA automatikusan detektalja a dirty objektumokat
            em.getTransaction().commit();
            System.out.println("Frissitve: " + person);

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private void deleteWithJpa(EntityManagerFactory emf) {
        System.out.println("\n=== JPA DELETE ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            TypedQuery<Person> query = em.createQuery(
                    "SELECT p FROM Person p WHERE p.name = :name", Person.class);
            query.setParameter("name", "Kiraly Laszlo");

            List<Person> results = query.getResultList();
            for (Person person : results) {
                em.remove(person);
                System.out.println("Torolve: " + person.getName());
            }

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
