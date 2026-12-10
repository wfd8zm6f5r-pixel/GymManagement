import jakarta.persistence.*;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.user",
                System.getenv("DB_USER"));

        properties.put("jakarta.persistence.jdbc.password",
                System.getenv("DB_PASSWORD"));

        try (EntityManagerFactory emf =
                Persistence.createEntityManagerFactory(
                        "gymPU", properties);
             EntityManager em = emf.createEntityManager()) {
            System.out.println("Database connection successful");
        }

    }
}
