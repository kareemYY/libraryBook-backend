package com.luv2code.spring_boot_library.controller;


import com.luv2code.spring_boot_library.entity.History;
import com.luv2code.spring_boot_library.service.HistoryService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("https://localhost:3000")
@RequestMapping("/api/histories")
public class HistoryController {


    private HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/secure")
    public ResponseEntity<Page<History>> getHistory(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size)  throws Exception{

        String userEmail = jwt.getClaim("email");
        Page<History> histories = historyService.getHistory(userEmail, page, size);
        return ResponseEntity.ok(histories);
    }
}
