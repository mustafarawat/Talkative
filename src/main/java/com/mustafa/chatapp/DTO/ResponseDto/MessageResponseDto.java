package com.mustafa.chatapp.DTO.ResponseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MessageResponseDto {

    private Long id;
    private String sender;
    private String content;
    private String roomId;
    private LocalDateTime timestamp;
}