package com.smartstock.service;

import com.smartstock.client.TushareClient;
import com.smartstock.domain.dto.TradeRequest;
import com.smartstock.domain.entity.PortfolioHolding;
import com.smartstock.domain.entity.TradeRecord;
import com.smartstock.domain.vo.StockDetailVO;
import com.smartstock.mapper.PortfolioHoldingMapper;
import com.smartstock.mapper.TradeRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class PortfolioService {
    
    @Autowired
    private PortfolioHoldingMapper holdingMapper;
    
    @Autowired
    private TradeRecordMapper tradeRecordMapper;
    
    @Autowired
    private TushareClient tushareClient;
    
    /**
     * 获取所有持仓
     */
    public List<PortfolioHolding> getAllHoldings() {
        List<PortfolioHolding> holdings = holdingMapper.selectAllHoldings();
        
        // 更新最新价格
        for (PortfolioHolding holding : holdings) {
            updateCurrentPrice(holding);
        }
        
        return holdings;
    }
    
    /**
     * 买入股票
     */
    @Transactional
    public TradeResult buy(TradeRequest request) {
        String stockCode = request.getStockCode();
        int quantity = request.getQuantity();
        BigDecimal price = request.getPrice();
        BigDecimal totalAmount = price.multiply(new BigDecimal(quantity));
        
        // 获取股票名称
        StockDetailVO stockInfo = tushareClient.getStockBasic(stockCode);
        String stockName = stockInfo.getName();
        
        // 查询现有持仓
        PortfolioHolding holding = holdingMapper.selectByStockCode(stockCode);
        
        if (holding == null) {
            // 新建持仓
            holding = new PortfolioHolding();
            holding.setStockCode(stockCode);
            holding.setStockName(stockName);
            holding.setQuantity(quantity);
            holding.setAvgCost(price);
            holding.setCurrentPrice(price);
            holding.setTotalValue(totalAmount);
            holding.setProfitLoss(BigDecimal.ZERO);
            holding.setProfitLossPct(BigDecimal.ZERO);
            holdingMapper.insert(holding);
        } else {
            // 更新持仓 - 计算新的平均成本
            int totalQuantity = holding.getQuantity() + quantity;
            BigDecimal totalCost = holding.getAvgCost()
                    .multiply(new BigDecimal(holding.getQuantity()))
                    .add(totalAmount);
            BigDecimal newAvgCost = totalCost.divide(new BigDecimal(totalQuantity), 3, RoundingMode.HALF_UP);
            
            holding.setStockName(stockName);  // 更新名称
            holding.setQuantity(totalQuantity);
            holding.setAvgCost(newAvgCost);
            holding.setCurrentPrice(price);
            updateHoldingValue(holding);
            
            holdingMapper.updateById(holding);
        }
        
        // 记录交易
        TradeRecord record = new TradeRecord();
        record.setStockCode(stockCode);
        record.setStockName(stockName);
        record.setTradeType(1);  // 买入
        record.setQuantity(quantity);
        record.setPrice(price);
        record.setTotalAmount(totalAmount);
        record.setTradeTime(LocalDateTime.now());
        tradeRecordMapper.insert(record);
        
        log.info("买入成功: {} {}, 数量: {}, 价格: {}", stockCode, stockName, quantity, price);
        
        return TradeResult.success("买入成功", holding);
    }
    
    /**
     * 卖出股票
     */
    @Transactional
    public TradeResult sell(TradeRequest request) {
        String stockCode = request.getStockCode();
        int quantity = request.getQuantity();
        BigDecimal price = request.getPrice();
        
        // 查询持仓
        PortfolioHolding holding = holdingMapper.selectByStockCode(stockCode);
        if (holding == null || holding.getQuantity() < quantity) {
            return TradeResult.fail("持仓不足或股票不存在");
        }
        
        BigDecimal totalAmount = price.multiply(new BigDecimal(quantity));
        String stockName = holding.getStockName();
        
        // 更新持仓
        int remainingQty = holding.getQuantity() - quantity;
        if (remainingQty == 0) {
            holdingMapper.deleteById(holding.getId());
        } else {
            holding.setQuantity(remainingQty);
            updateHoldingValue(holding);
            holdingMapper.updateById(holding);
        }
        
        // 记录交易
        TradeRecord record = new TradeRecord();
        record.setStockCode(stockCode);
        record.setStockName(stockName);
        record.setTradeType(2);  // 卖出
        record.setQuantity(quantity);
        record.setPrice(price);
        record.setTotalAmount(totalAmount);
        record.setTradeTime(LocalDateTime.now());
        tradeRecordMapper.insert(record);
        
        log.info("卖出成功: {} {}, 数量: {}, 价格: {}", stockCode, stockName, quantity, price);
        
        return TradeResult.success("卖出成功", holding);
    }
    
    /**
     * 更新持仓市值和盈亏
     */
    private void updateHoldingValue(PortfolioHolding holding) {
        if (holding.getQuantity() <= 0) {
            return;
        }
        
        BigDecimal currentPrice = holding.getCurrentPrice();
        if (currentPrice == null) {
            return;
        }
        
        BigDecimal totalValue = currentPrice.multiply(new BigDecimal(holding.getQuantity()));
        BigDecimal cost = holding.getAvgCost().multiply(new BigDecimal(holding.getQuantity()));
        BigDecimal profitLoss = totalValue.subtract(cost);
        BigDecimal profitLossPct = cost.compareTo(BigDecimal.ZERO) > 0
                ? profitLoss.divide(cost, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
        
        holding.setTotalValue(totalValue);
        holding.setProfitLoss(profitLoss);
        holding.setProfitLossPct(profitLossPct);
    }
    
    /**
     * 更新当前价格
     */
    private void updateCurrentPrice(PortfolioHolding holding) {
        try {
            StockDetailVO info = tushareClient.getStockBasic(holding.getStockCode());
            holding.setCurrentPrice(info.getCurrentPrice());
            updateHoldingValue(holding);
        } catch (Exception e) {
            log.warn("更新价格失败: {}", holding.getStockCode());
        }
    }
    
    /**
     * 交易结果
     */
    public record TradeResult(boolean success, String message, PortfolioHolding holding) {
        public static TradeResult success(String message, PortfolioHolding holding) {
            return new TradeResult(true, message, holding);
        }
        
        public static TradeResult fail(String message) {
            return new TradeResult(false, message, null);
        }
    }
}
