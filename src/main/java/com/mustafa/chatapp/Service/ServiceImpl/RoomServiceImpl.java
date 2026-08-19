package com.mustafa.chatapp.Service.ServiceImpl;

import com.mustafa.chatapp.DTO.RequestDto.RoomRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.RoomResponseDto;
import com.mustafa.chatapp.Entity.Room;
import com.mustafa.chatapp.Mapper.RoomMapper;
import com.mustafa.chatapp.Repository.RoomRepository;
import com.mustafa.chatapp.Service.RoomService;
import org.springframework.stereotype.Service;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository repo;

    public RoomServiceImpl(RoomRepository repo) {
        this.repo = repo;
    }

    @Override
    public RoomResponseDto createRoom(RoomRequestDto requestDto) {
        Room existingRoom = repo.findByRoomId(requestDto.getRoomId());
        if(existingRoom != null){
            return  null;
        }
        Room room = RoomMapper.toEntity(requestDto);
        Room savedRoom = repo.save(room);
        return RoomMapper.todto(savedRoom);
    }

    @Override
    public RoomResponseDto joinRoom(String roomId) {
        Room room = repo.findByRoomId(roomId);
        if(room==null){
            return null;
        }
        return RoomMapper.todto(room);
    }
}
