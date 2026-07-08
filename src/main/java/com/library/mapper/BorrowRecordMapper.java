package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.BorrowDetailVo;
import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    List<BorrowDetailVo> selectBorrowDetailsByReaderId(@Param("readerId") Long readerId);

    List<Map<String, Object>> getBorrowCountByBook();
}