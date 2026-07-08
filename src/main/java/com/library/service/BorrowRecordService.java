package com.library.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.BorrowDetailVo;
import com.library.entity.BorrowRecord;

import java.util.List;
import java.util.Map;

public interface BorrowRecordService extends IService<BorrowRecord> {

    List<BorrowDetailVo> getBorrowDetailsByReaderId(Long readerId);

    List<Map<String, Object>> getBorrowCountByBook();
}