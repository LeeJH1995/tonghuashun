package com.smartstock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartstock.domain.entity.TradeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TradeRecordMapper extends BaseMapper<TradeRecord> {
    
    @Select("SELECT * FROM trade_record WHERE stock_code = #{stockCode} ORDER BY trade_time DESC LIMIT 20")
    List<TradeRecord> selectRecentByStockCode(@Param("stockCode") String stockCode);
}
