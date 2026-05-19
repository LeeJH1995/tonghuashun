package com.smartstock.service;

import com.smartstock.client.TushareClient;
import com.smartstock.domain.entity.StockBasic;
import com.smartstock.domain.vo.KLineVO;
import com.smartstock.domain.vo.StockDetailVO;
import com.smartstock.mapper.StockBasicMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class StockService {
    
    @Autowired
    private TushareClient tushareClient;
    
    @Autowired
    private StockBasicMapper stockBasicMapper;
    
    /**
     * 获取股票详情
     */
    public StockDetailVO getStockDetail(String code) {
        return tushareClient.getStockBasic(code);
    }
    
    /**
     * 获取K线数据
     */
    public List<KLineVO> getKLine(String code, String period, int limit) {
        // 根据周期调整天数
        int days = switch (period.toLowerCase()) {
            case "week" -> limit * 7;
            case "month" -> limit * 30;
            default -> limit;
        };
        
        return tushareClient.getDailyKLine(code, days);
    }
}
