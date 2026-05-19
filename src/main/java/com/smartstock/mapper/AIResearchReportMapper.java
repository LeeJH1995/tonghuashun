package com.smartstock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartstock.domain.entity.AIResearchReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AIResearchReportMapper extends BaseMapper<AIResearchReport> {
    
    @Select("SELECT * FROM ai_research_report WHERE stock_code = #{stockCode} ORDER BY generated_at DESC LIMIT 10")
    List<AIResearchReport> selectRecentByStockCode(@Param("stockCode") String stockCode);
}
