package com.example.demo.controller;

import com.example.demo.entity.Schedule;
import com.example.demo.entity.User;
import com.example.demo.service.ScheduleServiceStudent;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/client/schedule")
public class StudentScheduleController {

    private final ScheduleServiceStudent scheduleService;

    @GetMapping("/free")
    public List<Schedule> freeSlots(@AuthenticationPrincipal User user,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return scheduleService.instructorSchedule(user, date);
    }

    @GetMapping("/instructor/{instructorId}")
    public List<Schedule> allByInstructor(@PathVariable Long instructorId) {
        return scheduleService.allInstructorSchedule(instructorId);
    }
}
