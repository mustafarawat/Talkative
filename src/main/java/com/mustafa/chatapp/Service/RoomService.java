package com.mustafa.chatapp.Service;

import com.mustafa.chatapp.DTO.RequestDto.RoomRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.RoomResponseDto;

public interface RoomService {

    RoomResponseDto createRoom(RoomRequestDto requestDto);
    RoomResponseDto joinRoom(String roomId);
}