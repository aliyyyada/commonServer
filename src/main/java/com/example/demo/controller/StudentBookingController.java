package com.example.demo.controller;


import com.example.demo.entity.Booking;
import com.example.demo.entity.User;
import com.example.demo.service.BookingServiceStudent;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/client/bookings")
public class StudentBookingController {

    private final BookingServiceStudent bookingService;

    @PostMapping("/book")
    public Booking book(@AuthenticationPrincipal User user,
                        @RequestParam Long scheduleId) {
        return bookingService.book(user, scheduleId);
    }

    @PostMapping("/{bookingId}/cancel")
    public Booking cancel(@AuthenticationPrincipal User user,
                          @PathVariable Long bookingId) {
        return bookingService.cancel(user, bookingId);
    }

    @GetMapping
    public List<Booking> myBookings(@AuthenticationPrincipal User user) {
        return bookingService.myBookings(user);
    }

}