package com.example.demo.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Сущность «студент». Демонстрирует базовые аннотации JPA из раздела 3 лекции.
 */
@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor           // ОБЯЗАТЕЛЕН: Hibernate создаёт объект через рефлексию
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // автоинкремент (H2/MySQL-стиль)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    private int age;

    @Column(unique = true, length = 120)
    private String email;

    // LAZY явно: связь нужна не всегда. См. раздел 8 (ленивая загрузка) и раздел 9 (N+1).
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true,
               fetch = FetchType.LAZY)
    private List<Enrollment> enrollments = new ArrayList<>();

    public Student(String fullName, int age) {
        this.fullName = fullName;
        this.age = age;
    }

    public Student(String fullName, int age, String email) {
        this.fullName = fullName;
        this.age = age;
        this.email = email;
    }

    // Вспомогательный метод для поддержания двусторонней связи в памяти.
    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
        enrollment.setStudent(this);
    }
}
