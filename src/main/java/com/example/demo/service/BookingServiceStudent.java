package com.example.demo.service;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Schedule;
import com.example.demo.entity.Student;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.BookingStatus;
import com.example.demo.entity.enums.ScheduleStatus;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.ScheduleRepository;
import com.example.demo.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceStudent {

    private final BookingRepository bookingRepository;
    private final ScheduleRepository scheduleRepository;
    private final StudentRepository studentRepository;

    @Transactional
    public Booking book(User user, Long scheduleId) {
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("STUDENT_NOT_FOUND"));

        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("SCHEDULE_NOT_FOUND"));

        if (schedule.getStatus() == null || !"free".equalsIgnoreCase(schedule.getStatus().toString())) {
            throw new IllegalStateException("SCHEDULE_NOT_FREE");
        }

        if (bookingRepository.existsByScheduleIdAndStatus(scheduleId, "booked")) {
            throw new IllegalStateException("ALREADY_BOOKED");
        }

        schedule.setStatus(ScheduleStatus.booked);
        scheduleRepository.save(schedule);

        Booking booking = new Booking();
        booking.setStudent(student);
        booking.setSchedule(schedule);
        booking.setStatus(BookingStatus.booked);

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancel(User user, Long bookingId) {
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("STUDENT_NOT_FOUND"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("BOOKING_NOT_FOUND"));

        if (!booking.getStudent().getId().equals(student.getId())) {
            throw new IllegalStateException("NOT_YOUR_BOOKING");
        }

        if (!"booked".equalsIgnoreCase(booking.getStatus().toString())) {
            throw new IllegalStateException("CANT_CANCEL_THIS_STATUS");
        }

        booking.setStatus(BookingStatus.canceled);

        Schedule schedule = booking.getSchedule();
        if (schedule != null) {
            schedule.setStatus(ScheduleStatus.free);
            scheduleRepository.save(schedule);
        }

        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<Booking> myBookings(User user) {
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("STUDENT_NOT_FOUND"));

        return bookingRepository.findByStudentId(student.getId());
    }
}
