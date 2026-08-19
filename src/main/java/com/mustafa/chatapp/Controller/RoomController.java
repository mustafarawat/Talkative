package com.mustafa.chatapp.Controller;

import com.mustafa.chatapp.DTO.RequestDto.RoomRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.RoomResponseDto;
import com.mustafa.chatapp.Service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody RoomRequestDto requestDto) {
        RoomResponseDto response = service.createRoom(requestDto);

        if (response == null) {
            return ResponseEntity.badRequest().body("Room already exists");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<?> joinRoom(@PathVariable String roomId) {
        RoomResponseDto response = service.joinRoom(roomId);

        if (response == null) {
            return ResponseEntity.badRequest().body("Room not found !!");
        }

        return ResponseEntity.ok(response);
    }
}