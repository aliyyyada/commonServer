package com.example.demo.service;

import com.example.demo.entity.Schedule;
import com.example.demo.entity.Student;
import com.example.demo.entity.User;
import com.example.demo.repository.ScheduleRepository;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleServiceStudent {

    private final ScheduleRepository scheduleRepository;
    private final StudentRepository studentRepository;

    @Transactional(readOnly = true)
    public List<Schedule> instructorSchedule(User user, LocalDate date) {
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("STUDENT_NOT_FOUND"));

        if (student.getInstructor() == null) {
            throw new IllegalStateException("INSTRUCTOR_NOT_ASSIGNED");
        }

        return scheduleRepository.findByInstructorIdAndDateAndStatus(
                student.getInstructor().getId(),
                date,
                "free"
        );
    }

    @Transactional(readOnly = true)
    public List<Schedule> allInstructorSchedule(Long instructorId) {
        return scheduleRepository.findByInstructorId(instructorId);
    }
}
