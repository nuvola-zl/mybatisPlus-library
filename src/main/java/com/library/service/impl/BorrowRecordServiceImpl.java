package com.library.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.entity.BorrowDetailVo;
import com.library.entity.BorrowRecord;
import com.library.mapper.BorrowRecordMapper;
import com.library.service.BorrowRecordService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BorrowRecordServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowRecordService {

    @Override
    public List<BorrowDetailVo> getBorrowDetailsByReaderId(Long readerId) {
        return this.baseMapper.selectBorrowDetailsByReaderId(readerId);
    }

    @Override
    public List<Map<String, Object>> getBorrowCountByBook() {
        return this.baseMapper.getBorrowCountByBook();
    }
}