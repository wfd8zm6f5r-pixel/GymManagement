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
                    WorkoutClass workoutClass = em.find(WorkoutClass.class, 3);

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