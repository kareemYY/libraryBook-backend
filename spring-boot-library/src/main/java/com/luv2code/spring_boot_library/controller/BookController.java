package com.luv2code.spring_boot_library.controller;


import com.luv2code.spring_boot_library.entity.Book;
import com.luv2code.spring_boot_library.service.BookService;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("http://localhost:3000")
@RequestMapping("/api/books")
public class BookController {

    private BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }


    @PutMapping("/secure/checkout")
    public Book checkoutBook(@RequestParam Long bookId) throws Exception{
        String userEmail ="testuser@email.com";
        return bookService.chekoutBook(userEmail,bookId);
    }


    @GetMapping("/secure/isCheckout/byUser")
    public Boolean checkoutBookByUser(@RequestParam Long bookId) throws Exception{
        String userEmail="testuser@email.com";
        return bookService.checkoutBookByUser(userEmail,bookId);
    }


    @GetMapping("/secure/currentLoans/count")
    public int currentLoansCount(@RequestParam Long bookId) {
        String userEmail ="testuser@email.com";
        return bookService.currentLoansCount(userEmail);
    }








}
