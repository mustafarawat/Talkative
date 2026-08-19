package com.mustafa.chatapp.Service;

import com.mustafa.chatapp.DTO.RequestDto.MessageRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.MessageResponseDto;

import java.util.List;

public interface MessageService {
    MessageResponseDto sendMessage(String roomId, MessageRequestDto requestDto);
    List<MessageResponseDto> getMessages(String roomId, int page, int size);
}