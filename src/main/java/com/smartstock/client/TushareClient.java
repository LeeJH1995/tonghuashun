package com.smartstock.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.smartstock.domain.vo.KLineVO;
import com.smartstock.domain.vo.StockDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TushareClient {
    
    @Value("${tushare.token}")
    private String token;
    
    @Value("${tushare.base-url:https://api.tushare.pro}")
    private String baseUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    /**
     * 获取日线数据
     */
    public List<KLineVO> getDailyKLine(String tsCode, int days) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("ts_code", formatTsCode(tsCode));
            params.put("limit", days);
            
            JSONObject response = callApi("daily", params);
            
            if (!response.containsKey("data")) {
                log.warn("获取K线数据为空: {}", tsCode);
                return generateMockKLine(tsCode, days);
            }
            
            JSONArray data = response.getJSONObject("data").getJSONArray("items");
            List<KLineVO> result = new ArrayList<>();
            
            for (int i = 0; i < data.size(); i++) {
                JSONArray item = data.getJSONArray(i);
                KLineVO kline = new KLineVO();
                kline.setTime(item.getString(1));  // trade_date
                kline.setOpen(item.getBigDecimal(2));
                kline.setHigh(item.getBigDecimal(3));
                kline.setLow(item.getBigDecimal(4));
                kline.setClose(item.getBigDecimal(5));
                kline.setVolume(item.getLong(9));
                result.add(kline);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("获取K线数据失败: {}", tsCode, e);
            return generateMockKLine(tsCode, days);
        }
    }
    
    /**
     * 获取股票基本信息
     */
    public StockDetailVO getStockBasic(String tsCode) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("ts_code", formatTsCode(tsCode));
            
            JSONObject response = callApi("stock_basic", params);
            
            if (!response.containsKey("data") || response.getJSONObject("data").getJSONArray("items").isEmpty()) {
                log.warn("获取股票基本信息为空: {}", tsCode);
                return generateMockStockDetail(tsCode);
            }
            
            JSONArray items = response.getJSONObject("data").getJSONArray("items");
            JSONArray item = items.getJSONArray(0);
            
            StockDetailVO vo = new StockDetailVO();
            vo.setCode(tsCode);
            vo.setName(item.getString(2));
            vo.setIndustry(item.getString(4));
            vo.setMarket(tsCode.endsWith("SH") ? "上海" : "深圳");
            
            // 获取实时行情补充价格信息
            fillRealtimeData(vo, tsCode);
            
            return vo;
            
        } catch (Exception e) {
            log.error("获取股票基本信息失败: {}", tsCode, e);
            return generateMockStockDetail(tsCode);
        }
    }
    
    /**
     * 获取实时行情
     */
    public void fillRealtimeData(StockDetailVO vo, String tsCode) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("ts_code", formatTsCode(tsCode));
            params.put("limit", 2);
            
            JSONObject response = callApi("daily", params);
            
            if (response.containsKey("data") && !response.getJSONObject("data").getJSONArray("items").isEmpty()) {
                JSONArray items = response.getJSONObject("data").getJSONArray("items");
                JSONArray today = items.getJSONArray(0);
                JSONArray yesterday = items.getJSONArray(1);
                
                BigDecimal close = today.getBigDecimal(5);
                BigDecimal preClose = yesterday.getBigDecimal(5);
                BigDecimal change = close.subtract(preClose);
                BigDecimal changePct = change.divide(preClose, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));
                
                vo.setCurrentPrice(close);
                vo.setChangePercent(changePct);
                vo.setVolume(today.getBigDecimal(9));
            }
        } catch (Exception e) {
            log.warn("获取实时行情失败: {}", tsCode);
        }
    }
    
    private JSONObject callApi(String apiName, Map<String, Object> params) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> body = new HashMap<>();
        body.put("api_name", apiName);
        body.put("token", token);
        body.put("params", params);
        body.put("fields", "");
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        String response = restTemplate.postForObject(baseUrl, request, String.class);
        
        JSONObject json = JSON.parseObject(response);
        if (json.getIntValue("code") != 0) {
            throw new RuntimeException("Tushare API error: " + json.getString("msg"));
        }
        
        return json;
    }
    
    private String formatTsCode(String code) {
        if (code.matches("\\d{6}.(SH|SZ)")) {
            return code;
        }
        // 根据代码规则判断市场
        if (code.startsWith("6")) {
            return code + ".SH";
        } else {
            return code + ".SZ";
        }
    }
    
    // Mock 数据生成（用于演示/测试）
    private List<KLineVO> generateMockKLine(String tsCode, int days) {
        List<KLineVO> result = new ArrayList<>();
        BigDecimal basePrice = new BigDecimal("10.00");
        
        for (int i = days - 1; i >= 0; i--) {
            KLineVO kline = new KLineVO();
            kline.setTime(java.time.LocalDate.now().minusDays(i).toString());
            
            // 生成随机波动
            double change = (Math.random() - 0.5) * 0.1;
            BigDecimal price = basePrice.multiply(new BigDecimal(1 + change));
            
            kline.setOpen(price.multiply(new BigDecimal("0.99")));
            kline.setHigh(price.multiply(new BigDecimal("1.02")));
            kline.setLow(price.multiply(new BigDecimal("0.98")));
            kline.setClose(price);
            kline.setVolume((long) (Math.random() * 1000000));
            
            basePrice = price;
            result.add(kline);
        }
        
        return result;
    }
    
    private StockDetailVO generateMockStockDetail(String tsCode) {
        StockDetailVO vo = new StockDetailVO();
        vo.setCode(tsCode);
        vo.setName("示例股票");
        vo.setIndustry("科技");
        vo.setMarket(tsCode.endsWith("SH") ? "上海" : "深圳");
        vo.setCurrentPrice(new BigDecimal("15.50"));
        vo.setChangePercent(new BigDecimal("2.35"));
        vo.setMarketCap(new BigDecimal("10000000000"));
        vo.setVolume(BigDecimal.valueOf(1000000L));
        return vo;
    }
}
