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
