package com.example.demo;

import com.example.demo.entity.Student;
import com.example.demo.repository.StudentRepository;
import com.example.demo.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

/**
 * Сценарий живого демо. Запускается после старта приложения.
 * Во время лекции удобно комментировать/раскомментировать блоки и наблюдать SQL в логе.
 */
@Component
@RequiredArgsConstructor
public class DemoRunner implements CommandLineRunner {

    private final StudentRepository repo;
    private final StudentService service;

    @Override
    public void run(String... args) {
        banner("1. CRUD и derived queries");
        Student ivan = service.create("Иван Петров", 20);
        Student anna = service.create("Анна Смирнова", 22);
        service.create("Пётр Иванов", 19);

        System.out.println("findById: " + repo.findById(ivan.getId()).orElseThrow());
        System.out.println("ContainingIgnoreCase('иван'): "
                + repo.findByFullNameContainingIgnoreCase("иван").size() + " шт.");
        System.out.println("countByAgeGreaterThan(19): " + repo.countByAgeGreaterThan(19));
        System.out.println("Top5 по возрасту: " + repo.findTop5ByOrderByAgeDesc().size());
        banner("2. Пагинация: Page (2 запроса) vs Slice (1 запрос)");
        Page<Student> page = service.firstPage(2);
        System.out.println("Page: content=" + page.getContent().size()
                + ", totalElements=" + page.getTotalElements()
                + ", totalPages=" + page.getTotalPages());
        Slice<Student> slice = service.firstSlice(2);
        System.out.println("Slice: content=" + slice.getContent().size()
                + ", hasNext=" + slice.hasNext());

        banner("3. Dirty checking: promoteAll() без save()");
        service.promoteAll();
        System.out.println("После promoteAll: "
                + repo.findByFullName("Иван Петров").orElseThrow().getAge());

        // Наполняем связи для демонстрации N+1.
        service.addEnrollment(ivan.getId(), "Базы данных");
        service.addEnrollment(ivan.getId(), "Java");
        service.addEnrollment(anna.getId(), "Алгоритмы");

        banner("4. N+1: сравните число запросов ниже с демо 5");
        System.out.println("Плохо (N+1), всего записей: " + service.countEnrollmentsBad());

        banner("5. join fetch: N+1 исправлен");
        System.out.println("Хорошо (join fetch), всего записей: " + service.countEnrollmentsGood());

        banner("Демо завершено. Смотрите SQL выше.");
    }

    private void banner(String title) {
        System.out.println();
        System.out.println("========================================================");
        System.out.println("  " + title);
        System.out.println("========================================================");
    }
}
