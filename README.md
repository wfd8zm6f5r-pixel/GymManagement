# GymManagement

## Inlämningsuppgift 3 - JPA CRUD

 ### Projektbeskrivning

GymManagement är ett Java program som hanterar träningspass, instruktörer, medlemmar och bokningar på ett gym.
Projekt använder MYSQL som database och Hibernate med JPA för att kommunicera med databasen.

Programmet kan skapa, läsa, uppdatera och ta bort träningspass.
Det går även att söka efter träningspass på en viss veckodag, boka en medlem på ett träningspass och visa medlemmens bokningar.

## Tekniker

- Java 26
- Maven
- MYSQL
- Hibernate 7
- Jakarta Persistence (JPA)
- HikariCP
- Git och GitHub

## Database

Databasen heter `gymdb` och består av fyra tabeller:

- `instructor` - instruktörer.
- `workout_class` - träningspass.
- `member` - gymmedlemmar.
- `booking` - koppling mellan medlemmar och träningspass.

En instruktör kan leda fyra träningspass.
En medlem kan boka flera träningspass och ett träningspass kan ha flera medlemmar.

## SQL-kod

### create.sql

```sql
DROP DATABASE IF EXISTS gymdb;
CREATE DATABASE gymdb;
USE gymdb;

CREATE TABLE instructor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

CREATE TABLE workout_class (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    weekday VARCHAR(20) NOT NULL,
    start_time TIME NOT NULL,
    max_spots INT NOT NULL CHECK (max_spots > 0),
    instructor_id INT NOT NULL,
    FOREIGN KEY (instructor_id) REFERENCES instructor(id)
);

SHOW TABLES;

INSERT INTO instructor (name, phone)
VALUES
    ('Johan Andersson', '0702867721'),
    ('Amanda Lind', '0709653488'),
    ('Yosef Nilsson', '0700100097');

SELECT * FROM instructor;

INSERT INTO workout_class
(name, weekday, start_time, max_spots, instructor_id)
VALUES
    ('Yoga', 'Monday', '09:00', 15, 1),
    ('Spinning', 'Monday', '17:00', 20, 2),
    ('Pilates', 'Wednesday', '10:00', 12, 1),
    ('Boxing', 'Friday', '18:30', 16, 2);

SELECT * FROM workout_class;

CREATE TABLE member (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE booking (
    member_id INT NOT NULL,
    workout_class_id INT NOT NULL,
    PRIMARY KEY (member_id, workout_class_id),
    FOREIGN KEY (member_id) REFERENCES member(id),
    FOREIGN KEY (workout_class_id) REFERENCES workout_class(id)
);

INSERT INTO member (name, email)
VALUES
    ('Erik Larsson', 'erik@example.com'),
    ('Sara Lindberg', 'sara@example.com'),
    ('Adam Karlsson', 'adam@example.com');

SELECT * FROM member;

INSERT INTO booking (member_id, workout_class_id)
VALUES
    (1, 1),
    (1, 2),
    (2, 1),
    (2, 3),
    (3, 2),
    (3, 4);

SELECT * FROM booking;
```

Databasen kan återskapas genom att köra create.sql igen.
Befintliga tabeller och data tas då bort och ersätts med
den ursprungliga testdatan.

## SQL-frågor och svar

### 3.1 Vilka träningspass finns på måndagar, sorterade efter starttid?

```sql
SELECT *
FROM workout_class
WHERE weekday = 'Monday'
ORDER BY start_time ASC;
```

Svar:

| Träningspass | Veckodag | Starttid |
|---|---|---|
| Yoga | Monday | 09:00 |
| Spinning | Monday | 17:00 |

### 3.2 Vilka träningspass finns och vem är instruktör för varje pass?

```sql
SELECT workout_class.name,
       instructor.name AS instructor_name
FROM workout_class
JOIN instructor
ON workout_class.instructor_id = instructor.id;
```

Svar:

| Träningspass | Instruktör |
|---|---|
| Yoga | Johan Andersson |
| Spinning | Amanda Lind |
| Pilates | Johan Andersson |
| Boxing | Amanda Lind |

### 3.3 Hur många träningspass leder varje instruktör?

```sql
SELECT instructor.name,
       COUNT(workout_class.id) AS class_count
FROM instructor
LEFT JOIN workout_class
ON instructor.id = workout_class.instructor_id
GROUP BY instructor.id, instructor.name;
```

Svar:

| Instruktör | Antal träningspass |
|---|---:|
| Johan Andersson | 2 |
| Amanda Lind | 2 |
| Yosef Nilsson | 0 |

LEFT JOIN används för att även visa instruktörer
som inte har några träningspass.

### 3.4 Vilka instruktörer har inga träningspass?

```sql
SELECT instructor.name
FROM instructor
LEFT JOIN workout_class
ON instructor.id = workout_class.instructor_id
WHERE workout_class.id IS NULL;
```

Svar:

Yosef Nilsson har inga träningspass.

### 8. Hur många bokningar finns per träningspass? (VG)

```sql
SELECT workout_class.name,
       COUNT(booking.member_id) AS booking_count
FROM workout_class
LEFT JOIN booking
ON workout_class.id = booking.workout_class_id
GROUP BY workout_class.id, workout_class.name;
```

Svar:

| Träningspass | Antal bokningar |
|---|---:|
| Yoga | 2 |
| Spinning | 2 |
| Pilates | 1 |
| Boxing | 1 |

Resultaten ovan baseras på den ursprungliga testdatan
i create.sql, innan nya bokningar skapas via Java.

## Java-kod

### Instructor.java

```java
package entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Instructor() {
    }

    public Instructor(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }
}
```

Instructor representerar en instruktör i databasen.
Relationen OneToMany innebär att en instruktör kan
leda flera träningspass.

### WorkoutClass.java

```java
package entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 20)
    private String weekday;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "max_spots", nullable = false)
    private Integer maxSpots;

    @ManyToOne(optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    @ManyToMany(mappedBy = "workoutClasses")
    private Set<Member> members = new HashSet<>();

    public WorkoutClass(
            String name,
            String weekday,
            LocalTime startTime,
            Integer maxSpots,
            Instructor instructor) {

        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public WorkoutClass() {

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public Integer getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(Integer maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }

    public Set<Member> getMembers() {
        return members;
    }
}
```

WorkoutClass representerar ett träningspass i databasen.
ManyToOne används eftersom flera träningspass kan ha
samma instruktör.

ManyToMany används eftersom ett träningspass kan ha
flera medlemmar och en medlem kan boka flera träningspass.

### Member.java

```java
package entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @ManyToMany
    @JoinTable(
            name = "booking",
            joinColumns = @JoinColumn(name = "member_id"),
            inverseJoinColumns = @JoinColumn(name = "workout_class_id")
    )
    private Set<WorkoutClass> workoutClasses = new HashSet<>();

    public Member() {
    }

    public Member(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void bookWorkoutClass(WorkoutClass workoutClass) {
        workoutClasses.add(workoutClass);
        workoutClass.getMembers().add(this);
    }
}
```

Member representerar en medlem på gymmet.
Varje medlem har ett namn och en unik e-postadress.

ManyToMany och JoinTable används för att koppla
medlemmar till träningspass genom tabellen booking.

Metoden bookWorkoutClass lägger till ett träningspass
för medlemmen och uppdaterar relationen på båda sidor.
Bokningen sparas i databasen genom en transaktion i Main.

### WorkoutClassRepository.java

```java
package repository;

import java.util.List;
import entity.WorkoutClass;
import jakarta.persistence.*;

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void create(WorkoutClass workoutClass) {
        try (EntityManager em = emf.createEntityManager()) {

            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();
                em.persist(workoutClass);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public WorkoutClass findById(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(WorkoutClass.class, id);
        }
    }

    public List<WorkoutClass> findAll() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                    "SELECT w FROM WorkoutClass w",
                    WorkoutClass.class)
                    .getResultList();
        }
    }

    public void update(WorkoutClass workoutClass) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();
                em.merge(workoutClass);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public void delete(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();
                WorkoutClass workoutClass = em.find(WorkoutClass.class, id);

                if (workoutClass != null) {
                    em.remove(workoutClass);
                }

                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public List<WorkoutClass> findByWeekday(String weekday) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                    "SELECT w FROM WorkoutClass w WHERE w.weekday = :weekday",
                    WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }
}
```

WorkoutClassRepository innehåller metoder för att skapa,
läsa, uppdatera och ta bort träningspass.

Metoderna create, update och delete använder transaktioner
med commit och rollback vid fel.

EntityManager stängs automatiskt med try-with-resources,
även om ett undantag uppstår.

Metoden findByWeekday använder JPQL med en namngiven
parameter i stället för att sammanfoga strängar.

### Main.java

```java
import entity.Instructor;
import entity.WorkoutClass;
import jakarta.persistence.*;
import repository.WorkoutClassRepository;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import entity.Member;

public class Main {

    public static void main(String[] args) {

        Map<String, Object> properties = new HashMap<>();

        properties.put("jakarta.persistence.jdbc.user",
                System.getenv("DB_USER"));

        properties.put("jakarta.persistence.jdbc.password",
                System.getenv("DB_PASSWORD"));

        try (EntityManagerFactory emf =
                     Persistence.createEntityManagerFactory(
                             "gymPU", properties)) {

            System.out.println("Database connection successful");

            WorkoutClassRepository repository =
                    new WorkoutClassRepository(emf);

            System.out.println(
                    "Total workout classes: " +
                            repository.findAll().size());

            // Read
            WorkoutClass originalClass = repository.findById(1);

            if (originalClass == null) {
                System.out.println("Workout class not found");
                return;
            }

            Instructor instructor = originalClass.getInstructor();

            // Create
            WorkoutClass newClass = new WorkoutClass(
                    "Test Yoga",
                    "Monday",
                    LocalTime.of(10, 0),
                    15,
                    instructor
            );

            repository.create(newClass);

            int createdId = newClass.getId();

            System.out.println("Created class ID: " + createdId);

            // Read
            WorkoutClass existingClass =
                    repository.findById(createdId);

            System.out.println(
                    "Found class: " + existingClass.getName());

            // Update
            existingClass.setName("Updated Yoga");
            repository.update(existingClass);

            System.out.println(
                    "Updated class: " +
                            repository.findById(createdId).getName());

            // Find workout classes by weekday
            System.out.println("Workout classes on Monday:");

            for (WorkoutClass workoutClass :
                    repository.findByWeekday("Monday")) {
                System.out.println(workoutClass.getName());
            }

            // Book a workout class
            try (EntityManager em = emf.createEntityManager()) {
                EntityTransaction transaction = em.getTransaction();

                try {
                    transaction.begin();

                    Member member = em.find(Member.class, 1);
                    WorkoutClass workoutClass =
                            em.find(WorkoutClass.class, 3);

                    if (member != null && workoutClass != null) {
                        member.bookWorkoutClass(workoutClass);
                        System.out.println("Booking successful");
                    }

                    transaction.commit();

                } catch (RuntimeException e) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw e;
                }
            }

            // Read member bookings
            try (EntityManager em = emf.createEntityManager()) {
                Member member = em.find(Member.class, 1);

                if (member != null) {
                    System.out.println("Bookings for: " + member.getName());

                    for (WorkoutClass workout : member.getWorkoutClasses()) {
                        System.out.println(workout.getName());
                    }
                }
            }

            // Delete
            repository.delete(createdId);

            System.out.println(
                    "Deleted class: " +
                            repository.findById(createdId));

            System.out.println(
                    "Total workout classes: " +
                            repository.findAll().size());
        }
    }
}
```

Main visar hur programmets CRUD-operationer fungerar.
Ett träningspass skapas, hämtas, uppdateras och tas bort.

Programmet visar även träningspass på måndagar,
bokar en medlem på ett träningspass och skriver ut
medlemmens bokningar.

Användarnamn och lösenord hämtas från miljövariablerna
DB_USER och DB_PASSWORD i stället för att skrivas direkt
i koden.

EntityManager och EntityManagerFactory stängs automatiskt
med try-with-resources.

## Resultat från körning

Programmet kördes utan fel och gav följande resultat
(Hibernate-loggarna är utelämnade):

```text
Database connection successful
Total workout classes: 4
Created class ID: 14
Found class: Test Yoga
Updated class: Updated Yoga
Workout classes on Monday:
Yoga
Spinning
Updated Yoga
Booking successful
Bookings for: Erik Larsson
Yoga
Pilates
Spinning
Deleted class: null
Total workout classes: 4

Process finished with exit code 0
```

## Konfiguration

### persistence.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>

<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             version="3.2">

    <persistence-unit name="gymPU"
                      transaction-type="RESOURCE_LOCAL">

        <provider>
            org.hibernate.jpa.HibernatePersistenceProvider
        </provider>

        <class>entity.Instructor</class>
        <class>entity.WorkoutClass</class>
        <class>entity.Member</class>

        <properties>
            <property name="jakarta.persistence.jdbc.driver"
                      value="com.mysql.cj.jdbc.Driver"/>

            <property name="jakarta.persistence.jdbc.url"
                      value="jdbc:mysql://localhost:3306/gymdb"/>

            <property name="hibernate.hbm2ddl.auto"
                      value="validate"/>

            <property name="hibernate.show_sql"
                      value="true"/>

            <property name="hibernate.format_sql"
                      value="true"/>

            <property name="hibernate.connection.provider_class"
                      value="org.hibernate.hikaricp.internal.HikariCPConnectionProvider"/>

            <property name="hibernate.hikari.minimumIdle"
                      value="2"/>

            <property name="hibernate.hikari.maximumPoolSize"
                      value="10"/>
        </properties>

    </persistence-unit>
</persistence>
```

I persistence.xml konfigureras anslutningen till MySQL
och de tre entiteterna registreras.

Hibernate använder validate för att kontrollera att
entiteterna stämmer överens med databasens struktur.

SQL-loggning är aktiverad för att kunna se vilka
SQL-frågor Hibernate skickar till databasen.

HikariCP används för hantering av databasanslutningar
med en pool på minst 2 och högst 10 anslutningar.

Användarnamn och lösenord finns inte i persistence.xml
utan hämtas från miljövariabler i Main.

### pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>GymManagement</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>26</maven.compiler.source>
        <maven.compiler.target>26</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>7.4.18.Final</version>
        </dependency>

        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-hikaricp</artifactId>
            <version>7.4.18.Final</version>
        </dependency>

        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>9.2.0</version>
        </dependency>
    </dependencies>

</project>
```

Maven används för att hantera projektets beroenden.
Projektet använder Java 26, Hibernate 7, HikariCP
och MySQL Connector/J.

## Körinstruktioner

1. Klona projektet från GitHub.
2. Öppna projektet i IntelliJ IDEA.
3. Kontrollera att Java 26 är installerat.
4. Ladda projektets Maven-beroenden.
5. Starta MySQL-servern på localhost:3306.
6. Kör sql/create.sql för att skapa databasen och testdatan.
7. Lägg till miljövariablerna DB_USER och DB_PASSWORD
   under Run Configurations i IntelliJ.
8. Kör Main.java.

Observera att create.sql tar bort den befintliga
databasen gymdb och skapar den på nytt.

## Sammanfattning

Projektet visar hur JPA och Hibernate kan användas
för att arbeta med en relationsdatabas i Java.

CRUD-operationer, JPQL, transaktioner och relationerna
OneToMany, ManyToOne och ManyToMany har implementerats.

VG-delen innehåller även medlemmar, bokningar och
funktionalitet för att boka och visa träningspass.
