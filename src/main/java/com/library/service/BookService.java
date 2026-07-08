package com.library.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.Book;

public interface BookService extends IService<Book> {

    Page<Book> getBooksByPage(int pageNo, int pageSize);

    boolean reduceStock(Long bookId, int num);

    boolean addStock(Long bookId, int num);
}