package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.entity.BorrowDetailVo;
import com.library.entity.Reader;
import com.library.entity.Result;
import com.library.service.BorrowRecordService;
import com.library.service.ReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/readers")
public class ReaderController {

    @Autowired
    private ReaderService readerService;

    @Autowired
    private BorrowRecordService borrowRecordService;

    @GetMapping("/search")
    public Result<List<Reader>> search(@RequestParam(required = false) String name) {
        LambdaQueryWrapper<Reader> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Reader::getName, name);
        return Result.ok(readerService.list(wrapper));
    }

    @GetMapping("/{readerId}/records")
    public Result<List<BorrowDetailVo>> getBorrowRecords(@PathVariable Long readerId) {
        return Result.ok(borrowRecordService.getBorrowDetailsByReaderId(readerId));
    }
}