package com.luv2code.spring_boot_library.responseModel;


import com.luv2code.spring_boot_library.entity.Book;
import lombok.Data;

@Data
public class ShelfCurrentLoanResponse {

    private Book book;

    private int daysLeft;

    public ShelfCurrentLoanResponse(Book book, int daysLeft) {
        this.book = book;
        this.daysLeft = daysLeft;
    }
}
