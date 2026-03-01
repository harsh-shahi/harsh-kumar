package com.example.eventservice.controller;

import com.example.eventservice.dto.ParticipationDTO;
import com.example.eventservice.service.ParticipationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class ParticipationController {

    private final ParticipationService participationService;

    @PostMapping("/{eventId}/register")
    public ResponseEntity<ParticipationDTO> registerForEvent(
            @PathVariable Long eventId,
            @RequestParam String email) {
        ParticipationDTO participation = participationService.registerForEvent(eventId, email);
        return new ResponseEntity<>(participation, HttpStatus.CREATED);
    }

    @GetMapping("/{eventId}/participations")
    public ResponseEntity<List<ParticipationDTO>> getEventParticipations(@PathVariable Long eventId) {
        List<ParticipationDTO> participations = participationService.getParticipationsByEvent(eventId);
        return new ResponseEntity<>(participations, HttpStatus.OK);
    }

    @GetMapping("/participations/user/{email}")
    public ResponseEntity<List<ParticipationDTO>> getUserParticipations(@PathVariable String email) {
        List<ParticipationDTO> participations = participationService.getParticipationsByUser(email);
        return new ResponseEntity<>(participations, HttpStatus.OK);
    }
}
