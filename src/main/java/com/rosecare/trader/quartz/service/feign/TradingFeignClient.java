package com.rosecare.trader.quartz.service.feign;

import com.rosecare.facade.model.IndicatorParam;
import com.rosecare.facade.trading.Trader;
import com.rosecare.facade.trading.TradingData;
import com.rosecare.facade.trading.TradingIndicator;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name="trading")
public interface TradingFeignClient {

    @RequestMapping(value="/stocks_trading/add_trader")
    public Trader add_trader(@RequestBody Trader tradingData);

    @RequestMapping(value="/stocks_trading/inquiry_trader")
    public Trader inquiry_trader(@RequestBody Trader tradingData);

    @RequestMapping(value="/stocks_trading/pause_trader")
    public String pause_trader(@RequestBody Trader tradingData);

    @RequestMapping(value="/stocks_trading/resume_trader")
    public String resume_trader(@RequestBody Trader tradingData);

    @RequestMapping(value="/stocks_trading/close_trader")
    public String close_trader(@RequestBody Trader tradingData);

    @RequestMapping(value="/stocks_trading/trading_regression")
    public List<TradingData> trading_regression(@RequestParam("stocks_name") String stocks_name,
                                                @RequestParam("regression_length") String regression_length,
                                                @RequestParam("end_date") String end_date,
                                                @RequestParam("alg_no") String alg_no,
                                                @RequestBody IndicatorParam indicatorParam);


    @RequestMapping(value="/stocks_trading/trading_optimize")
    public String trading_optimize(@RequestParam("stocks_name") String stocks_name);

    @RequestMapping(value="/stocks_trading/get_trading_indicator")
    public List<TradingIndicator> get_trading_indicator(@RequestParam("end_date") String end_date,
                                                        @RequestParam("regression_length") String regression_length,
                                                        @RequestParam("alg_no") String alg_no,
                                                        @RequestBody IndicatorParam indicatorParam);
}
