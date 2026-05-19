package com.smartstock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartstock.domain.entity.PortfolioHolding;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PortfolioHoldingMapper extends BaseMapper<PortfolioHolding> {
    
    @Select("SELECT * FROM portfolio_holding ORDER BY total_value DESC")
    List<PortfolioHolding> selectAllHoldings();
    
    @Select("SELECT * FROM portfolio_holding WHERE stock_code = #{stockCode}")
    PortfolioHolding selectByStockCode(@Param("stockCode") String stockCode);
}
