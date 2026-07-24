package com.luv2code.spring_boot_library.controller;


import com.luv2code.spring_boot_library.entity.Message;
import com.luv2code.spring_boot_library.requestModels.AdminQuestionRequest;
import com.luv2code.spring_boot_library.service.MessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;


@RestController
@CrossOrigin("https://localhost:3000")
@RequestMapping("/api/messages")
public class MessagesController {

    private MessageService messageService;

    public MessagesController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/secure/add/message")
    public void addMessage(@AuthenticationPrincipal Jwt jwt,
                           @RequestBody Message messageRequest) throws Exception {
        String userEmail = jwt.getClaim("email");

        messageService.postMessage(messageRequest,userEmail);
    }


    @GetMapping("/secure/get")
    public ResponseEntity<Page<Message>> getMessage(@AuthenticationPrincipal Jwt jwt,
                                              @RequestParam("page") int page,
                                              @RequestParam("size") int size) {

        String userEmail = jwt.getClaim("email");
        Page<Message>messages = messageService.getMessages(userEmail,page,size);
        return  ResponseEntity.ok(messages);
    }

    @GetMapping("/secure/getByClose")
    public ResponseEntity<Page<Message>> getAllMessages(@RequestParam("page") int page,
                                                        @RequestParam("size") int size ){
        Page<Message>messages = messageService.getMessagesByClosed(page,size);
        return  ResponseEntity.ok(messages);
    }

    @PutMapping("/secure/admin/message")
    public void putMessage(@AuthenticationPrincipal Jwt jwt,
                           @RequestBody AdminQuestionRequest adminQuestionRequest) throws Exception {

        String userEmail = jwt.getClaim("email");
        List<String> roles = jwt.getClaimAsStringList("https://luv2code-react-library.com/roles");
        String admin = roles != null && !roles.isEmpty() ? roles.get(0) : null;
        if (admin == null || !admin.equals("ADMIN")) {
            throw new Exception("Administration page only.");
        }
        messageService.putMessage(adminQuestionRequest, userEmail);
    }

}
