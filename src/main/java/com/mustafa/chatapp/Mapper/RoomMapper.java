package com.mustafa.chatapp.Mapper;

import com.mustafa.chatapp.DTO.RequestDto.RoomRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.RoomResponseDto;
import com.mustafa.chatapp.Entity.Room;

public class RoomMapper {
    public static RoomResponseDto todto(Room room){
        RoomResponseDto dto = new RoomResponseDto();
        dto.setId(room.getId());
        dto.setRoomId(room.getRoomId());
        dto.setTotalMessages(room.getMessages().size());
        return dto;
    }

    public static Room toEntity(RoomRequestDto dto){
        Room room = new Room();
        room.setRoomId(dto.getRoomId());
        return room;
    }
}
