package com.rosecare.trader.quartz.service;

import com.google.gson.Gson;
import com.rosecare.trader.quartz.dto.SchedulerJobInfo;
import com.rosecare.trader.quartz.dto.Trader;
import com.rosecare.trader.quartz.dto.TradingData;
import com.rosecare.trader.quartz.mapper.JobMapper;
import com.rosecare.trader.quartz.service.feign.TradingFeignClient;
import org.quartz.JobKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class TraderService {
    Logger logger = LoggerFactory.getLogger(TraderService.class);
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");

    @Autowired
    TradingFeignClient tradingFeignClient;

    @Autowired
    JobMapper jobMapper;

    public String add_stocks_trader(JobKey key, Date schedule_date){

        String rtn_ = "FAIL";

        Trader tradingData = new Trader();
        String trader_id = key.getName();
        String[] strs = trader_id.split("-");
        String trader_name = strs[0];

        tradingData.setTrader_name(trader_name);
        tradingData.setTrader_id(trader_id);
        tradingData.setTrader_type(key.getGroup());
        String time_str = sdf.format(schedule_date);
        tradingData.setCreate_date(time_str);
        tradingData.setUpdate_date(time_str);

        Trader trader_new = tradingFeignClient.add_trader(tradingData);
        if(trader_new.getTrader_status().equals("ACTIVE")){
            rtn_ = "OK";
        }else{
            rtn_ = "FAIL";
        }

        return rtn_;
    }

    public String query_stocks_trader(JobKey key){

        logger.info("query_stocks_trader: {}", key);

        String rtn_ = "FAIL";

        SchedulerJobInfo info = jobMapper.findByJobGroupName(key.getGroup(), key.getName());

        String trader_id = key.getName();
        String[] strs = trader_id.split("-");
        String trader_name = strs[0];
        Trader tradingData = new Trader();
        tradingData.setTrader_name(trader_name);
        tradingData.setTrader_id(trader_id);
        tradingData.setTrader_type(key.getGroup());
        String time_str = sdf.format(new Date());
        tradingData.setUpdate_date(time_str);

        Trader rtn_trader = tradingFeignClient.inquiry_trader(tradingData);
        Gson gson = new Gson();
        logger.info("return trader, "+gson.toJson(rtn_trader));
        if(rtn_trader.getTrader_status().equalsIgnoreCase("NOTEXIST")){
            rtn_ = "NOTEXIST";
        }else{
            rtn_ = rtn_trader.getTrader_status();
        }

        return rtn_;
    }
}
