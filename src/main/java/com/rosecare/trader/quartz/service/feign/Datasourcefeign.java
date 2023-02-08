package com.rosecare.trader.quartz.service.feign;

import com.rosecare.trader.quartz.dto.IntraDayData;
import com.rosecare.trader.quartz.dto.QueryReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name="datasource")
public interface Datasourcefeign {

    @RequestMapping(value="/ib/retrieve_database")
    public List<IntraDayData> retrieve_database(@RequestBody QueryReq req);

    @RequestMapping(value="/oanda/retrieve_database")
    public List<IntraDayData> retrieve_database_oanda(@RequestBody QueryReq req);

    @RequestMapping(value="/ib/retrieve_history_data")
    public String retrieve_history_data_ib(@RequestParam("stocks_name") String stocks_name,
                                           @RequestParam("duration") String duration);

    @RequestMapping(value="/oanda/retrieve_history_data")
    public String retrieve_history_data_oanda(@RequestParam("instrument") String instrument,
        @RequestParam("start_time") String start_time, @RequestParam("end_time") String end_time, @RequestParam("count") String count);

}
