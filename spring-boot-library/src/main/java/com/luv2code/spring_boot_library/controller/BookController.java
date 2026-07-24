package com.luv2code.spring_boot_library.controller;


import com.luv2code.spring_boot_library.entity.Book;
import com.luv2code.spring_boot_library.responseModel.ShelfCurrentLoanResponse;
import com.luv2code.spring_boot_library.service.BookService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

@RestController
@CrossOrigin("https://localhost:3000")
@RequestMapping("/api/books")
public class BookController {

    private BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }


    @PutMapping("/secure/checkout")
    public Book checkoutBook(@AuthenticationPrincipal Jwt jwt ,
                             @RequestParam Long bookId) throws Exception{
        String userEmail = jwt.getClaim("email");
        return bookService.chekoutBook(userEmail,bookId);
    }


    @GetMapping("/secure/isCheckout/byUser")
    public Boolean checkoutBookByUser(@AuthenticationPrincipal Jwt jwt ,
                                      @RequestParam Long bookId) throws Exception{
        String userEmail = jwt.getClaim("email");
        return bookService.checkoutBookByUser(userEmail,bookId);
    }


    @GetMapping("/secure/currentloans/count")
    public int currentLoansCount(@AuthenticationPrincipal Jwt jwt) {
        String userEmail = jwt.getClaim("email");
        return bookService.currentLoansCount(userEmail);
    }


    @GetMapping("/secure/currentloans")
    public List<ShelfCurrentLoanResponse> currentLoansList(@AuthenticationPrincipal Jwt jwt)
            throws Exception {

        String userEmail = jwt.getClaim("email");
        return bookService.currentLoans(userEmail);
    }

    @PutMapping("/secure/return")
    public void returnBook(@AuthenticationPrincipal Jwt jwt,
                           @RequestParam Long bookId) throws Exception{
        String userEmail = jwt.getClaim("email");
        bookService.returnBook(userEmail,bookId);
    }

    @PutMapping("/secure/renew/loan")
    public void renewBook(@AuthenticationPrincipal Jwt jwt,
                          @RequestParam Long bookId) throws Exception{
        String userEmail = jwt.getClaim("email");
        bookService.renewLoan(userEmail,bookId);

    }







}
