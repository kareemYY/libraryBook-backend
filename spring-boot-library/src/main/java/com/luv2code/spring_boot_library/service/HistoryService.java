package com.luv2code.spring_boot_library.service;


import com.luv2code.spring_boot_library.dao.HistoryRepository;
import com.luv2code.spring_boot_library.entity.History;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class HistoryService {

    private HistoryRepository historyRepository;

    public HistoryService(HistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }




    public Page<History> getHistory(String email, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return historyRepository.findBooksByUserEmail(email, pageable);
    }

}
