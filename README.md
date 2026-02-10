# Actian NoSQL (Versant) Object Database - Pilot / Proof of Technology

Ez a projekt egy **Actian NoSQL Object Database** (korabban Versant Object Database) pilot-ot tartalmaz,
amely bemutatja az objektum-orientalt adatbazis alapveto kepessegeit Java nyelven.

## Mi az Actian NoSQL?

Az Actian NoSQL egy enterprise-szintu **objektum-orientalt adatbazis (OODBMS)**, amely:
- Nativ objektum-perzisztenciat biztosit (nincs ORM mapping!)
- ACID tranzakciokat tamogat
- Elosztott tranzakciokat (two-phase commit) kezel
- Online schema evoluciot tesz lehetove
- C/C++, Java es .NET SDK-t kinal

## Projekt Struktura

```
oodb-actian-study/
├── README.md                    # Ez a fajl
├── docker-compose.yml           # Actian NoSQL szerver inditas Docker-rel
├── docker/
│   └── init/                    # Inicializalo scriptek
├── src/main/java/
│   └── hu/study/actian/
│       ├── model/               # Domain modellek (Person, Address, Project)
│       │   ├── Person.java
│       │   ├── Address.java
│       │   └── Project.java
│       ├── jvi/                 # JVI (Java Versant Interface) peldak
│       │   ├── BasicCrudExample.java
│       │   ├── QueryExample.java
│       │   └── RelationshipExample.java
│       ├── jpa/                 # JPA interface pelda
│       │   └── JpaExample.java
│       └── Main.java            # Belepesi pont
├── build.gradle                 # Gradle build konfiguracio
├── settings.gradle
├── gradle.properties
└── scripts/
    ├── start-db.sh              # DB inditasa
    ├── stop-db.sh               # DB leallitasa
    ├── create-db.sh             # Adatbazis letrehozasa
    └── status.sh                # Szerver statusz lekerdezese
```

## Elofeltetelek

- **Docker** es **Docker Compose** (v2+)
- **Java 11+** (JDK)
- **Gradle 7+** (vagy a mellekelt wrapper)
- Actian NoSQL license (trial: https://www.actian.com/databases/nosql/)

## Gyors Inditas

### 1. Actian NoSQL szerver inditas Docker-rel

```bash
docker compose up -d
```

Ez elinditja az Actian NoSQL szervert a `actian/nsql` Docker image-bol.

### 2. Adatbazis letrehozasa

```bash
./scripts/create-db.sh
```

### 3. Pelda alkalmazas futtatasa

```bash
./gradlew run
```

## Java API Opciok

### JVI (Java Versant Interface) - Transzparens Binding

A JVI a Versant nativ Java API-ja, amely transzparens objektum-perzisztenciat biztosit:

```java
// Session letrehozasa es tranzakcio inditasa
TransSession session = new TransSession("pilotdb@localhost");

// Objektum letrehozasa es perzisztalasa
Person person = new Person("Kiss Janos", 30);
session.makeRoot("firstPerson", person);
session.commit();

// Objektum visszaolvasasa
TransSession session2 = new TransSession("pilotdb@localhost");
Person p = (Person) session2.findRoot("firstPerson");
System.out.println(p.getName()); // "Kiss Janos"
session2.commit();
```

### VQL (Versant Query Language)

```java
// Osszes Person lekerdezese
VQLQuery query = new VQLQuery(session,
    "select selfoid from hu.study.actian.model.Person");
QueryResult result = query.execute();

// Szurt lekerdezes
VQLQuery filtered = new VQLQuery(session,
    "select selfoid from hu.study.actian.model.Person where age > 25");
```

### JPA (Java Persistence API)

Az Actian NoSQL JPA 4 szabvanyos JPA interfeszt biztosit:

```java
EntityManagerFactory emf = Persistence.createEntityManagerFactory("actian-nosql");
EntityManager em = emf.createEntityManager();
em.getTransaction().begin();
em.persist(new Person("Nagy Eva", 28));
em.getTransaction().commit();
```

## Hasznos Linkek

- [Actian NoSQL hivatalos oldal](https://www.actian.com/databases/nosql/)
- [Actian NoSQL Database 11 Dokumentacio](https://esd.actian.com/product/Versant_Object_Database/11/docs/Actian_NoSQL_Database_11_Documentation)
- [Actian NoSQL JPA 4 Dokumentacio](https://esd.actian.com/platform/docs/Versant_JPA/4/Actian_NoSQL_Database_JPA_Documentation)
- [Docker Hub - actian/nsql](https://hub.docker.com/r/actian/nsql)
- [Actian ESD Portal](https://esd.actian.com/product/Versant_Object_Database)

## Megjegyzesek

> **Fontos:** Az Actian NoSQL hasznalatahoz regisztracio es license szukseges az Actian ESD portalon.
> A JVI JAR fajlokat manuálisan kell beszerezni az Actian SDK-bol, mivel nem erheto el publikus Maven repobol.
> A `libs/` konyvtarba kell masolni oket a build elott.
