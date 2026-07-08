package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.entity.Book;
import com.library.mapper.BookMapper;
import com.library.service.BookService;
import org.springframework.stereotype.Service;

@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    @Override
    public Page<Book> getBooksByPage(int pageNo, int pageSize) {
        Page<Book> page = new Page<>(pageNo, pageSize);
        return this.page(page);
    }

    @Override
    public boolean reduceStock(Long bookId, int num) {
        Book book = this.getById(bookId);
        if (book == null || book.getStock() < num) {
            return false;
        }
        UpdateWrapper<Book> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", bookId)
               .setSql("stock = stock - " + num);
        return this.update(wrapper);
    }

    @Override
    public boolean addStock(Long bookId, int num) {
        UpdateWrapper<Book> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", bookId)
               .setSql("stock = stock + " + num);
        return this.update(wrapper);
    }
}