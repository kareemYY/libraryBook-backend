package com.luv2code.spring_boot_library.service;


import com.luv2code.spring_boot_library.dao.MessageRepository;
import com.luv2code.spring_boot_library.entity.Message;
import com.luv2code.spring_boot_library.requestModels.AdminQuestionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class MessageService {

    private MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public void postMessage(Message messageRequest, String userEmail) {
        Message message =new Message(messageRequest.getTitle(),messageRequest.getQuestion());
        message.setUserEmail(userEmail);
        messageRepository.save(message);
    }

    public Page<Message> getMessages(String userEmail, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findByUserEmail(userEmail, pageable);
    }

    public Page<Message> getMessagesByClosed( int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findByClosed(false, pageable);
    }


    public void putMessage(AdminQuestionRequest adminQuestionRequest , String userEmail) throws Exception{
        Optional<Message> message= messageRepository.findById(adminQuestionRequest.getId());
        if (!message.isPresent()) {
            throw new Exception("Message not found");
        }
        message.get().setAdminEmail(userEmail);
        message.get().setResponse(adminQuestionRequest.getResponse());
        message.get().setClosed(true);
        messageRepository.save(message.get());

    }

}
