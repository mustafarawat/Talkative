package com.mustafa.chatapp.Controller;

import com.mustafa.chatapp.DTO.RequestDto.MessageRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.MessageResponseDto;
import com.mustafa.chatapp.Service.MessageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms/{roomId}/messages")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> sendMessage(
            @PathVariable String roomId,
            @RequestBody MessageRequestDto requestDto
    ) {
        MessageResponseDto response = service.sendMessage(roomId, requestDto);

        if (response == null) {
            return ResponseEntity.badRequest().body("Room not found ");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<?> getMessages(
            @PathVariable String roomId,
            @RequestParam(value = "page", defaultValue = "0", required = false) int page,
            @RequestParam(value = "size", defaultValue = "20", required = false) int size
    ) {
        List<MessageResponseDto> messages = service.getMessages(roomId, page, size);

        if (messages == null) {
            return ResponseEntity.badRequest().body(" no messages found ");
        }

        return ResponseEntity.ok(messages);
    }
}