package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.Book;
import org.apache.ibatis.annotations.Param;

public interface BookMapper extends BaseMapper<Book> {

    IPage<Book> selectPageVo(Page<Book> page, @Param("category") String category);
}