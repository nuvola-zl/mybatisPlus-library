package com.library.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BorrowDetailVo {

    private Long id;
    private Long readerId;
    private String readerName;
    private Long bookId;
    private String bookTitle;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;
}