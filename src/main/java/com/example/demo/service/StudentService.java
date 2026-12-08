package com.example.demo.service;

import com.example.demo.entity.Enrollment;
import com.example.demo.entity.Student;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервисный слой: здесь живут границы транзакций (раздел 7 лекции).
 */
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository repo;

    /**
     * Демонстрация dirty checking: НЕТ вызова save(), но возраст сохранится,
     * потому что сущности управляемые, а транзакция делает commit.
     */
    @Transactional
    public void promoteAll() {
        repo.findAll().forEach(s -> s.setAge(s.getAge() + 1));
    }

    @Transactional(readOnly = true)
    public List<Student> list() {
        return repo.findAll();
    }

    /** Пагинация: Page делает дополнительный count(*)-запрос. */
    @Transactional(readOnly = true)
    public Page<Student> firstPage(int size) {
        Pageable pageable = PageRequest.of(0, size, Sort.by("fullName"));
        return repo.findByAgeGreaterThan(18, pageable);
    }

    /** Slice: без count(*)-запроса. */
    @Transactional(readOnly = true)
    public Slice<Student> firstSlice(int size) {
        Pageable pageable = PageRequest.of(0, size, Sort.by("fullName"));
        return repo.findByAgeGreaterThanEqual(18, pageable);
    }

    /** Проблема N+1: обращаемся к ленивой связи в цикле. */
    @Transactional(readOnly = true)
    public int countEnrollmentsBad() {
        List<Student> students = repo.findAll();
        int total = 0;
        for (Student s : students) {
            total += s.getEnrollments().size(); // каждый вызов -> отдельный запрос
        }
        return total;
    }

    /** Исправление: одна связь, один запрос за счёт join fetch. */
    @Transactional(readOnly = true)
    public int countEnrollmentsGood() {
        List<Student> students = repo.findAllWithEnrollments();
        return students.stream().mapToInt(s -> s.getEnrollments().size()).sum();
    }

    @Transactional
    public Student create(String fullName, int age) {
        return repo.save(new Student(fullName, age));
    }

    @Transactional
    public void addEnrollment(Long studentId, String courseName) {
        Student student = repo.findById(studentId).orElseThrow();
        student.addEnrollment(new Enrollment(courseName));
        // save() не нужен: связь в managed-состоянии, сработает dirty checking
    }
}
