package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.library.entity.BorrowRecord;
import com.library.entity.Result;
import com.library.service.BookService;
import com.library.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
public class BorrowController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @Autowired
    private BookService bookService;

    @PostMapping("/borrow")
    public Result<BorrowRecord> borrow(@RequestBody BorrowRecord record) {
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(14));
        record.setStatus("BORROWED");
        bookService.reduceStock(record.getBookId(), 1);
        borrowRecordService.save(record);
        return Result.ok(record);
    }

    @PutMapping("/return/{recordId}")
    public Result<BorrowRecord> returnBook(@PathVariable Long recordId) {
        BorrowRecord record = borrowRecordService.getById(recordId);
        if (record == null) {
            return Result.fail("记录不存在");
        }
        UpdateWrapper<BorrowRecord> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", recordId)
               .set("return_date", LocalDate.now())
               .set("status", "RETURNED");
        borrowRecordService.update(wrapper);
        bookService.addStock(record.getBookId(), 1);
        return Result.ok(borrowRecordService.getById(recordId));
    }

    @GetMapping("/borrow/statistics")
    public Result<List<Map<String, Object>>> statistics() {
        return Result.ok(borrowRecordService.getBorrowCountByBook());
    }
}