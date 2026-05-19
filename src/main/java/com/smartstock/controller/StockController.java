package com.smartstock.controller;

import com.smartstock.domain.vo.KLineVO;
import com.smartstock.domain.vo.Result;
import com.smartstock.domain.vo.StockDetailVO;
import com.smartstock.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockController {
    
    @Autowired
    private StockService stockService;
    
    /**
     * 获取股票详情
     */
    @GetMapping("/{code}")
    public Result<StockDetailVO> getStockDetail(@PathVariable String code) {
        StockDetailVO detail = stockService.getStockDetail(code);
        return Result.success(detail);
    }
    
    /**
     * 获取K线数据
     */
    @GetMapping("/{code}/kline")
    public Result<List<KLineVO>> getKLine(
            @PathVariable String code,
            @RequestParam(defaultValue = "day") String period,
            @RequestParam(defaultValue = "30") int limit) {
        List<KLineVO> klines = stockService.getKLine(code, period, limit);
        return Result.success(klines);
    }
}
