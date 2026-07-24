package com.luv2code.spring_boot_library.service;


import com.luv2code.spring_boot_library.dao.BookRepository;
import com.luv2code.spring_boot_library.dao.CheckoutRepository;
import com.luv2code.spring_boot_library.dao.HistoryRepository;
import com.luv2code.spring_boot_library.dao.PaymentRepository;
import com.luv2code.spring_boot_library.entity.Book;
import com.luv2code.spring_boot_library.entity.Checkout;
import com.luv2code.spring_boot_library.entity.History;
import com.luv2code.spring_boot_library.entity.Payment;
import com.luv2code.spring_boot_library.responseModel.ShelfCurrentLoanResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final CheckoutRepository checkoutRepository;
    private final HistoryRepository historyRepository;
    private final PaymentRepository paymentRepository;


    public BookService(BookRepository bookRepository,
                       CheckoutRepository checkoutRepository,
                       HistoryRepository historyRepository,
                       PaymentRepository paymentRepository) {
        this.bookRepository = bookRepository;
        this.checkoutRepository = checkoutRepository;
        this.historyRepository = historyRepository;
        this.paymentRepository = paymentRepository;
    }

    public Book chekoutBook(String userEmail, Long bookId) throws Exception {
        Optional<Book> book = bookRepository.findById(bookId);
        Checkout validateCheckout= checkoutRepository.findByUserEmailAndBookId(userEmail, bookId);

        if(!book.isPresent() || validateCheckout != null || book.get().getCopiesAvailable() <= 0){
            throw new Exception("Book doesn't exist or already checked out by user");
        }

        List<Checkout> currentBookCheckout = checkoutRepository.findBookByUserEmail(userEmail);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        boolean bookNeedsReturned = false;
        for(Checkout checkout : currentBookCheckout){
            Date d1 = sdf.parse(checkout.getReturnDate());
            Date d2 = sdf.parse(LocalDate.now().toString());
            TimeUnit time = TimeUnit.DAYS;
            double differentInTime = time.convert(d1.getTime()-d2.getTime(), TimeUnit.MILLISECONDS);

            if (differentInTime<0){ bookNeedsReturned = true;
            break;}
        }
        Payment userPayment = paymentRepository.findByUserEmail(userEmail);
        if((userPayment != null && userPayment.getAmount()>0)|| (userPayment != null && bookNeedsReturned)){
            throw new Exception("Outstanding fees");
        }
        if (userPayment == null){
            Payment payment = new Payment();
            payment.setAmount(00.00);
            payment.setUserEmail(userEmail);
            paymentRepository.save(payment);
        }

        book.get().setCopiesAvailable(book.get().getCopiesAvailable() - 1);
        bookRepository.save(book.get());

        Checkout checkout = new Checkout(
                userEmail,
                LocalDate.now().toString(),
                LocalDate.now().plusDays(7).toString(),
                book.get().getId()
        );
        checkoutRepository.save(checkout);

        return book.get();
    }

    public Boolean checkoutBookByUser(String userEmail, Long bookId)  {
        Checkout validateCheckout = checkoutRepository.findByUserEmailAndBookId(userEmail, bookId);
        return validateCheckout != null;
    }


    public int currentLoansCount(String userEmail) {
        return checkoutRepository.findBookByUserEmail(userEmail).size();
    }

    public List<ShelfCurrentLoanResponse> currentLoans(String userEmail) throws Exception{
        List<ShelfCurrentLoanResponse> shelfCurrentLoanResponseList = new ArrayList<>();
        List<Checkout> checkoutsList= checkoutRepository.findBookByUserEmail(userEmail);
        List<Long> bookIdsList = new ArrayList<>();

        for (Checkout checkout : checkoutsList) {
            bookIdsList.add(checkout.getBookId());
        }

        List<Book> bookList = bookRepository.findBooksByBookIds(bookIdsList);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (Book book : bookList) {
            Optional<Checkout> checkout =checkoutsList.stream()
                    .filter(x-> x.getBookId()==book.getId()).findFirst();
            if(checkout.isPresent()){
                Date d1 = sdf.parse(checkout.get().getReturnDate());
                Date d2 = sdf.parse(LocalDate.now().toString());

                TimeUnit time= TimeUnit.DAYS;

                long difference_in_time =time.convert(d1.getTime()-d2.getTime(),TimeUnit.MILLISECONDS);
                shelfCurrentLoanResponseList.add(new ShelfCurrentLoanResponse(book,(int) difference_in_time));
            }
        }
        return shelfCurrentLoanResponseList;
    }


    public void returnBook(String userEmail , Long bookId) throws Exception {
        Optional<Book> book = bookRepository.findById(bookId);


        Checkout validateCheckout =checkoutRepository.findByUserEmailAndBookId(userEmail, bookId);

        if(!book.isPresent()|| validateCheckout == null ){
            throw new Exception("Book doesn't exist or not checked out by user");
        }
        book.get().setCopiesAvailable(book.get().getCopiesAvailable() + 1);

        bookRepository.save(book.get());

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date d1 = sdf.parse(validateCheckout.getReturnDate());
        Date d2 = sdf.parse(LocalDate.now().toString());
        TimeUnit time= TimeUnit.DAYS;
        double difference_in_time =time.convert(d1.getTime()-d2.getTime(),TimeUnit.MILLISECONDS);
        if (difference_in_time<0){
            Payment payment = paymentRepository.findByUserEmail(userEmail);
            payment.setAmount(payment.getAmount()+(difference_in_time*-1));
            paymentRepository.save(payment);

        }
        checkoutRepository.deleteById(validateCheckout.getId());

        History history = new History(userEmail,
                validateCheckout.getCheckoutDate(),
                LocalDate.now().toString()  ,
                book.get().getTitle(),
                book.get().getAuthor(),
                book.get().getDescription(),
                book.get().getImg());

        historyRepository.save(history);
    }


    public void renewLoan (String userEmail, Long bookId) throws Exception {
        Checkout validateCheckout = checkoutRepository.findByUserEmailAndBookId(userEmail, bookId);

        if(validateCheckout == null){
            throw new Exception("Book doesn't exist or not checked out by user");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date d1 = sdf.parse(validateCheckout.getReturnDate());
        Date d2 = sdf.parse(LocalDate.now().toString());

        if(d1.compareTo(d2) > 0  || d1.compareTo(d2) == 0){
            validateCheckout.setReturnDate(LocalDate.now().plusDays(7).toString());
            checkoutRepository.save(validateCheckout);
        }
    }







}
