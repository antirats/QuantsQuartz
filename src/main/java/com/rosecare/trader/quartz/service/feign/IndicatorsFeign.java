package com.rosecare.trader.quartz.service.feign;

import com.rosecare.trader.quartz.dto.IndicatorParam;
import com.rosecare.trader.quartz.dto.TrendData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@FeignClient(name="indicators")
public interface IndicatorsFeign {

    @RequestMapping(value="/indicators/getTrendData")
    public List<TrendData> getTrendData(@RequestParam("stocks_name") String stocks_name,
                                        @RequestParam("end_date") String end_date,
                                        @RequestParam("regression_length") String regression_length,
                                        @RequestBody IndicatorParam param);

    @RequestMapping(value="/indicators/updateTrendData")
    public List<TrendData> updateTrendData(@RequestParam("stocks_name") String stocks_name,
                                       @RequestParam("regression_length") String regression_length);
}
