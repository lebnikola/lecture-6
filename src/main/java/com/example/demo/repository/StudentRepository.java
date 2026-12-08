package com.example.demo.repository;

import com.example.demo.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий: НИ ОДНОЙ строки реализации — Spring генерирует её сам.
 * Раздел 4 лекции — derived queries; раздел 5 — @Query.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    // ===== Derived queries (генерируются из имени метода) =====

    List<Student> findByFullNameContainingIgnoreCase(String part);

    List<Student> findByAgeGreaterThanOrderByAgeAsc(int age);

    Optional<Student> findByFullName(String fullName);

    Optional<Student> findByEmail(String email);

    Optional<Student> findFirstByEmail(String email);

    boolean existsByFullName(String fullName);

    boolean existsByEmail(String email);

    void deleteByEmail(String email);

    long countByAgeGreaterThan(int age);

    List<Student> findTop5ByOrderByAgeDesc();

    // ===== Пагинация =====
    // Spring Data определяет вид результата по типу возврата: Page делает дополнительный
    // count-запрос, Slice — нет. Для разных видов результата объявлены разные методы.

    org.springframework.data.domain.Page<Student> findByAgeGreaterThan(
            int age, org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Slice<Student> findByAgeGreaterThanEqual(
            int age, org.springframework.data.domain.Pageable pageable);

    // ===== @Query: JPQL =====

    @Query("select s from Student s where s.age >= :minAge and s.fullName like %:part%")
    List<Student> search(@org.springframework.data.repository.query.Param("minAge") int minAge,
                         @org.springframework.data.repository.query.Param("part") String part);

    // ===== Исправление N+1: загружаем связи одним запросом =====

    @Query("select distinct s from Student s join fetch s.enrollments")
    List<Student> findAllWithEnrollments();
}
