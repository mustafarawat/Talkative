package com.mustafa.chatapp.Mapper;

import com.mustafa.chatapp.DTO.RequestDto.MessageRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.MessageResponseDto;
import com.mustafa.chatapp.Entity.Message;

public class MessageMapper {
    public static MessageResponseDto todto(Message message){
        MessageResponseDto dto = new MessageResponseDto();
        dto.setId(message.getId());
        dto.setSender(message.getSender());
        dto.setContent(message.getContent());
        dto.setRoomId(message.getRoom().getRoomId());
        dto.setTimestamp(message.getTimestamp());
        return dto;
    }

    public static Message toEntity(MessageRequestDto dto){
        Message message = new Message();
        message.setSender(dto.getSender());
        message.setContent(dto.getContent());
        return message;
    }
}
