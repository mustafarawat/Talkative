package com.mustafa.chatapp.Service.ServiceImpl;

import com.mustafa.chatapp.DTO.RequestDto.MessageRequestDto;
import com.mustafa.chatapp.DTO.ResponseDto.MessageResponseDto;
import com.mustafa.chatapp.Entity.Message;
import com.mustafa.chatapp.Entity.Room;
import com.mustafa.chatapp.Entity.User;
import com.mustafa.chatapp.Mapper.MessageMapper;
import com.mustafa.chatapp.Repository.MessageRepository;
import com.mustafa.chatapp.Repository.RoomRepository;
import com.mustafa.chatapp.Repository.UserRepository;
import com.mustafa.chatapp.Service.MessageService;
import com.mustafa.chatapp.Websocket.ChatWebSocketHandler;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepo;
    private final RoomRepository roomRepo;
    private final UserRepository userRepo;

    public MessageServiceImpl(MessageRepository messageRepo, RoomRepository roomRepo, UserRepository userRepo) {
        this.messageRepo = messageRepo;
        this.roomRepo = roomRepo;
        this.userRepo = userRepo;
    }

    @Override
    public MessageResponseDto sendMessage(String roomId, MessageRequestDto Dto) {
        Room room = roomRepo.findByRoomId(roomId);
        if (room == null) {
            return null;
        }

        User user = userRepo.findById(Dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));


        Message message = new Message();
        message.setSender(Dto.getSender());
        message.setContent(Dto.getContent());
        message.setRoom(room);
        message.setUser(user);

        Message savedMessage = messageRepo.save(message);

        return MessageMapper.todto(savedMessage);
    }

    @Override
    public List<MessageResponseDto> getMessages(String roomId, int page, int size) {
        Room room = roomRepo.findByRoomId(roomId);
        if (room == null) {
            return null;
        }

        List<Message> messages = messageRepo.findByRoom_RoomId(roomId);

        int start = Math.max(0, messages.size() - (page + 1) * size);
        int end = Math.min(messages.size(), start + size);
        List<Message> paginatedMessages = messages.subList(start, end);

        List<MessageResponseDto> responseList = new ArrayList<>();
        for (Message msg : paginatedMessages) {
            responseList.add(MessageMapper.todto(msg));
        }

        return responseList;
    }
}