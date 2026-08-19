package com.mustafa.chatapp.DTO.RequestDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageRequestDto {
    private long userId;
    private String sender;
    private String content;
}
