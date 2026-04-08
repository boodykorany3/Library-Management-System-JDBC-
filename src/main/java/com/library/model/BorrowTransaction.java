package com.library.model;

import java.sql.Timestamp;

public class BorrowTransaction {
    private int id;
    private int bookId;
    private int userId;
    private Timestamp borrowDate;
    private Timestamp returnDate;
    private String status;

    public BorrowTransaction(int id, int bookId, int userId, Timestamp borrowDate, Timestamp returnDate, String status) {
        this.id = id;
        this.bookId = bookId;
        this.userId = userId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public int getUserId() {
        return userId;
    }

    public Timestamp getBorrowDate() {
        return borrowDate;
    }

    public Timestamp getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }
}
