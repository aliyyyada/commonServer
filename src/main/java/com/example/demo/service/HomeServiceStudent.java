package com.example.demo.service;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Schedule;
import com.example.demo.entity.Student;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.BookingStatus;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HomeServiceStudent {

    private final StudentRepository studentRepository;
    private final BookingRepository bookingRepository;

    @Transactional // не readOnly, мы обновляем booking + student.hours
    public Map<String, Object> home(User user) {

        Student student = studentRepository.findByUserId(user.getId()).orElse(null);

        if (student == null) {
            Map<String, Object> res = new HashMap<>();
            res.put("student", null);
            res.put("instructor", null);
            res.put("upcomingBookings", List.of());
            res.put("hours", 0);
            res.put("message", "Профиль студента ещё не создан или не назначен инструктор");
            return res;
        }

        List<Booking> all = bookingRepository.findByStudentId(student.getId());

        // авто-завершение прошедших занятий + начисление часов
        autoCompleteAndAddHours(student, all);

        // перечитываем после обновлений
        all = bookingRepository.findByStudentId(student.getId());

        List<Booking> upcoming = all.stream()
                .filter(b -> b != null && b.getStatus() != null)
                .filter(b -> "booked".equalsIgnoreCase(b.getStatus().toString())
                        || "cancel_requested".equalsIgnoreCase(b.getStatus().toString()))
                .filter(b -> b.getSchedule() != null
                        && b.getSchedule().getDate() != null
                        && !b.getSchedule().getDate().isBefore(LocalDate.now()))
                .toList();

        Map<String, Object> res = new HashMap<>();
        res.put("student", student);
        res.put("instructor", student.getInstructor());
        res.put("upcomingBookings", upcoming);
        res.put("hours", student.getHours() == null ? 0 : student.getHours());

        return res;
    }

    private void autoCompleteAndAddHours(Student student, List<Booking> all) {
        LocalDateTime now = LocalDateTime.now();

        int currentHours = student.getHours() == null ? 0 : student.getHours();
        boolean studentChanged = false;

        for (Booking b : all) {
            if (b == null) continue;
            if (!"booked".equalsIgnoreCase(b.getStatus().toString())) continue;

            Schedule s = b.getSchedule();
            if (s == null) continue;

            LocalDate date = s.getDate();
            LocalTime start = s.getStartTime();
            LocalTime end = s.getEndTime();
            if (date == null || start == null || end == null) continue;

            LocalDateTime endDateTime = LocalDateTime.of(date, end);

            if (endDateTime.isBefore(now)) {
                long minutes = Duration.between(start, end).toMinutes();
                if (minutes < 0) minutes = 0;

                int addHours = (int) Math.ceil(minutes / 60.0);
                currentHours += addHours;
                studentChanged = true;

                // ВАЖНО: меняем только booking (schedule не трогаем, чтобы не ставить "completed")
                b.setStatus(BookingStatus.completed);
                bookingRepository.save(b);
            }
        }

        if (studentChanged) {
            student.setHours(currentHours);
            studentRepository.save(student);
        }
    }
}
