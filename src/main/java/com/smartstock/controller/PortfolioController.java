package com.smartstock.controller;

import com.smartstock.domain.dto.TradeRequest;
import com.smartstock.domain.entity.PortfolioHolding;
import com.smartstock.domain.vo.Result;
import com.smartstock.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin(origins = "*")
public class PortfolioController {
    
    @Autowired
    private PortfolioService portfolioService;
    
    /**
     * 获取当前持仓
     */
    @GetMapping("/holdings")
    public Result<List<PortfolioHolding>> getHoldings() {
        List<PortfolioHolding> holdings = portfolioService.getAllHoldings();
        return Result.success(holdings);
    }
    
    /**
     * 买入股票
     */
    @PostMapping("/buy")
    public Result<PortfolioService.TradeResult> buyStock(@RequestBody @Valid TradeRequest request) {
        PortfolioService.TradeResult result = portfolioService.buy(request);
        if (result.success()) {
            return Result.success(result);
        } else {
            return Result.error(result.message());
        }
    }
    
    /**
     * 卖出股票
     */
    @PostMapping("/sell")
    public Result<PortfolioService.TradeResult> sellStock(@RequestBody @Valid TradeRequest request) {
        PortfolioService.TradeResult result = portfolioService.sell(request);
        if (result.success()) {
            return Result.success(result);
        } else {
            return Result.error(result.message());
        }
    }
}
