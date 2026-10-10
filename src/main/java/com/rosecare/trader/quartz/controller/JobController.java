package com.rosecare.trader.quartz.controller;

import com.google.gson.Gson;
import com.rosecare.facade.model.IndicatorParam;
import com.rosecare.facade.model.IntraDayData;
import com.rosecare.facade.model.QueryReq;
import com.rosecare.facade.model.TrendData;
import com.rosecare.facade.trading.TradingIndicator;
import com.rosecare.facade.trading.TradingData;
import com.rosecare.trader.quartz.dto.*;
import com.rosecare.trader.quartz.mapper.JobMapper;
import com.rosecare.trader.quartz.service.SchedulerJobService;
import com.rosecare.trader.quartz.service.feign.Datasourcefeign;
import com.rosecare.trader.quartz.service.feign.IndicatorsFeign;
import com.rosecare.trader.quartz.service.feign.TradingFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.lang.StringUtils;
import org.quartz.SchedulerException;
import org.quartz.SchedulerMetaData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class JobController {

        private final SchedulerJobService scheduleJobService;

        @Value("${window.size.total}")
        Integer total_window;

        @Autowired
        Datasourcefeign datasourcefeign;

        @Autowired
        IndicatorsFeign indicatorsFeign;

        @Autowired
        JobMapper jobMapper;

        @Autowired
        TradingFeignClient tradingFeignClient;

        Gson gson = new Gson();

        @RequestMapping(value = "/saveOrUpdate", method = { RequestMethod.GET, RequestMethod.POST })
        public Object saveOrUpdate(HttpServletRequest request, SchedulerJobInfo job) {
            log.info("params, job = {}", gson.toJson(job));
            String time_str = request.getParameter("t");
            log.info("timestr = "+time_str);
            String jobName = job.getJobName();
            jobName = jobName + time_str;
            job.setJobName(jobName);
            Message message = Message.failure();
            try {
                scheduleJobService.saveOrUpdate(job);
                message = Message.success();
            } catch (Exception e) {
                message.setMsg(e.getMessage());
                log.error("updateCron ex:", e);
            }
            return message;
        }

        @RequestMapping("/metaData")
        public Object metaData() throws SchedulerException {
            SchedulerMetaData metaData = scheduleJobService.getMetaData();
            return metaData;
        }

        @RequestMapping("/getAllJobs")
        public Object getAllJobs() throws SchedulerException {
            List<SchedulerJobInfo> jobList = scheduleJobService.getAllJobList();
            return jobList;
        }

        @RequestMapping(value = "/runJob", method = { RequestMethod.GET, RequestMethod.POST })
        public Object runJob(SchedulerJobInfo job) {
            log.info("params, job = {}", gson.toJson(job));
            Message message = Message.failure();
            try {
                scheduleJobService.startJobNow(job);
                message = Message.success();
            } catch (Exception e) {
                message.setMsg(e.getMessage());
                log.error("runJob ex:", e);
            }
            return message;
        }

        @RequestMapping(value = "/pauseJob", method = { RequestMethod.GET, RequestMethod.POST })
        public Object pauseJob(SchedulerJobInfo job) {
            log.info("params, job = {}", gson.toJson(job));
            Message message = Message.failure();
            try {
                scheduleJobService.pauseJob(job);
                message = Message.success();
            } catch (Exception e) {
                message.setMsg(e.getMessage());
                log.error("pauseJob ex:", e);
            }
            return message;
        }

        @RequestMapping(value = "/resumeJob", method = { RequestMethod.GET, RequestMethod.POST })
        public Object resumeJob(SchedulerJobInfo job) {
            log.info("params, job = {}", gson.toJson(job));
            Message message = Message.failure();
            try {
                scheduleJobService.resumeJob(job);
                message = Message.success();
            } catch (Exception e) {
                message.setMsg(e.getMessage());
                log.error("resumeJob ex:", e);
            }
            return message;
        }

        @RequestMapping(value = "/deleteJob", method = { RequestMethod.GET, RequestMethod.POST })
        public Object deleteJob(SchedulerJobInfo job) {
            log.info("params, job = {}", gson.toJson(job));
            Message message = Message.failure();
            try {
                scheduleJobService.deleteJob(job);
                message = Message.success();
            } catch (Exception e) {
                message.setMsg(e.getMessage());
                log.error("deleteJob ex:", e);
            }
            return message;
        }

        @RequestMapping(value="/trade_detail", method = { RequestMethod.GET, RequestMethod.POST })
        public ModelAndView trade_detail(HttpServletRequest request, HttpServletResponse response){

            ModelAndView modelAndView = new ModelAndView("trader_detail_update");

            log.info("trade_detail: ");
            String jobName = request.getParameter("jobName");
            String jobGroup = request.getParameter("jobGroup");
            String set_no = request.getParameter("set_no");
            String update_flag = request.getParameter("update");
            String alg_no = request.getParameter("alg");

            log.info("jobName: {}, jobGroup:{}, set_no:{}, update:{}, alg:{}", jobName, jobGroup, set_no, update_flag, alg_no);
            if(StringUtils.isEmpty(alg_no)){
                alg_no = "9";
            }
            int indx_no = Integer.parseInt(set_no)-1;

            String[] name_array = jobName.split("-");
            String stocks_name = name_array[0];

            List<IndicatorParam> params = jobMapper.findParameters_optimized(stocks_name);
            log.info("params: {}", gson.toJson(params));

            //------------------------------------------------retrieve latest 100 raw data------------------------------------
            QueryReq req = new QueryReq();
            req.setStocks_name(stocks_name);
            req.setNumber(total_window);

            //---------------------------------update raw data from platform---------------------------------------------------
            if(StringUtils.isNotEmpty(update_flag) && update_flag.equalsIgnoreCase("true")){
                if(jobGroup.equalsIgnoreCase("STKS")){
                    LocalDate now_local = LocatTime();
                    LocalDate start_time_local = now_local.minusDays(10);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                    Date start_time = Date.from(start_time_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                    String start_time_str = sdf.format(start_time);
                    Date now = Date.from(now_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                    String end_time_str = sdf.format(now);
                    String count = "1000";
                    log.info("update Twelve data, start_time: "+start_time_str+", end_time: "+end_time_str);

                    //String check_flag = datasourcefeign.retrieve_history_data_ib(stocks_name, duration);
                    String check_flag = datasourcefeign.retrieve_history_twelvedata(stocks_name, start_time_str, end_time_str);
                }else{
                    LocalDate now_local = LocatTime();
                    LocalDate start_time_local = now_local.minusDays(10);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date start_time = Date.from(start_time_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                    String start_time_str = sdf.format(start_time);
                    Date now = Date.from(now_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                    String end_time_str = sdf.format(now);
                    String count = "1000";
                    log.info("update Oanda, start_time: "+start_time_str+", end_time: "+end_time_str);
                    String check_flag = datasourcefeign.retrieve_history_data_oanda(stocks_name, start_time_str, end_time_str, count);
                }
            }

            //log.info("Query database: "+ gson.toJson(req, QueryReq.class));
            List<IntraDayData> rawdata = null;
            if(jobGroup.equalsIgnoreCase("FX")){
                rawdata = datasourcefeign.retrieve_database_oanda(req);
            }else{
                rawdata = datasourcefeign.retrieve_database_twelvedata(req);
            }
            rawdata = sortIntraDayDataList(rawdata);

            //log.info("rawdata, {}",gson.toJson(rawdata));

            List<DisplayData> displayData = new ArrayList<DisplayData>();
            for(IntraDayData dayData: rawdata){
                DisplayData data_ins = new DisplayData(dayData);
                //log.info("Displaydata, {}", gson.toJson(data_ins));
                displayData.add(data_ins);
            }

            Map<Long, Integer> trendKeyMap = new HashMap<Long, Integer>();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            IndicatorParam indicatorParam = params.get(indx_no);
            /**
            indicatorParam.setMacd_fast_meas(params.get(indx_no).getMacd_fast_meas());
            indicatorParam.setMacd_slow_meas(params.get(indx_no).getMacd_slow_meas());
            indicatorParam.setMacd_signal_meas(params.get(indx_no).getMacd_signal_meas());

            indicatorParam.setHisto_fast_meas(params.get(indx_no).getHisto_fast_meas());
            indicatorParam.setHisto_slow_meas(params.get(indx_no).getHisto_slow_meas());

            indicatorParam.setKwindow(params.get(indx_no).getKwindow());
            indicatorParam.setDwindow(params.get(indx_no).getDwindow());

            indicatorParam.setMa_window(params.get(indx_no).getMa_window());
            indicatorParam.setMatrix_window(params.get(indx_no).getMatrix_window());**/

            log.info("indicatorparam: {}", gson.toJson(indicatorParam));

            SimpleDateFormat sdf_new  = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");

            //List<TrendData> trendData = indicatorsFeign.getTrendData(stocks_name, sdf.format(new Date()), String.valueOf(total_window), indicatorParam);
            List<TradingIndicator> trendData = tradingFeignClient.get_trading_indicator(sdf_new.format(new Date()), String.valueOf(total_window), alg_no, indicatorParam);
            log.info("trendData last: {}, time: {}", gson.toJson(trendData.get(trendData.size()-1)), trendData.get(trendData.size()-1).getTime());
            //trendData = sortTrendDataList(trendData);
            trendData = sortTradingIndicators(trendData);
            Integer idx = 0;
            for(TradingIndicator data_ins: trendData){
                trendKeyMap.put(data_ins.getTime().getTime(), idx);
                //log.info("TrendData, {}", gson.toJson(data_ins));
                idx++;
            }

            for(DisplayData data_ins: displayData){
                try{
                    Integer indx = trendKeyMap.get(data_ins.getTime());
                    if( indx != null){
                        data_ins.AddTradingIndicator(trendData.get(indx));
                    }
                }catch (Exception ex){
                    ex.printStackTrace();
                    log.info("exception in parse date time: "+ex.getMessage());
                }
            }

            //---------------------------------------------regression data--------------------------------------------------------
            List<TradingData> tradingData = tradingFeignClient.trading_regression(stocks_name, String.valueOf(total_window), sdf_new.format(new Date()) ,alg_no, indicatorParam);
            //log.info("trading data: {}", gson.toJson(tradingData));

            try {
                for (TradingData trading_ins : tradingData) {
                    Date entry_time = sdf.parse(trading_ins.getEntry_date());
                    Integer indx = trendKeyMap.get(entry_time.getTime());
                    DisplayData display_data_in = displayData.get(indx);
                    display_data_in.setTrading_price(trading_ins.getEntry_price());
                    if(trading_ins.getPosition().equalsIgnoreCase("long")){
                        display_data_in.setTrading_position("long");
                    }else{
                        display_data_in.setTrading_position("short");
                    }

                    Date close_time = sdf.parse((trading_ins.getClose_date()));
                    Integer indx_close = trendKeyMap.get(close_time.getTime());
                    DisplayData display_data_close = displayData.get(indx_close);
                    display_data_close.setTrading_price(trading_ins.getClose_price());
                    display_data_close.setTrading_position("close");
                }
            }catch (Exception ex){
                ex.printStackTrace();
                log.info("Exception in get tradingData: "+ex.getMessage());
            }

            //------------------------------------regulate displaydata--------------------------------------------------------------
            Double close_max = displayData.get(0).getClose();
            Double close_min = displayData.get(0).getClose();
            Double close_mean = displayData.get(0).getClose();
            Double close_count = 0d;

            Double volume_max = 0d;
            Double macd_histo_max = 0d;
            Double macd_histo_min = 0d;

            Double ema_histo_max = 0d;
            Double ema_histo_min = 0d;

            Double trix_histo_max = 0d;
            Double trix_histo_min = 0d;

            Double vwa_histo_max = 0d;
            Double vwa_histo_min = 0d;

            Double momentum_histo_max = 0d;
            Double momentum_histo_min = 0d;

            Double slope_max = 0d;
            Double slope_min = 0d;
;
            for(DisplayData data_ins: displayData){
                if(data_ins.getClose() > close_max){
                    close_max = data_ins.getClose();
                }
                if(data_ins.getClose() <= close_min){
                    close_min = data_ins.getClose();
                }
                close_mean = close_mean + data_ins.getClose();
                close_count = close_count + 1d;

                if(data_ins.getVolume() > volume_max){
                    volume_max = data_ins.getVolume();
                }

                //log.info("data_ins: {}", gson.toJson(data_ins));
                if(data_ins.getMacd_histogram() != null ){
                    if(macd_histo_max == 0d || Math.abs(data_ins.getMacd_histogram())> macd_histo_max){
                        macd_histo_max = Math.abs(data_ins.getMacd_histogram());
                    }
                }
                if(data_ins.getMacd_histogram() != null){
                    if(macd_histo_min == 0d ||Math.abs(data_ins.getMacd_histogram())<= macd_histo_min){
                        macd_histo_min = Math.abs(data_ins.getMacd_histogram());
                    }
                }


                if(data_ins.getEma_histogram() != null){
                    if(ema_histo_max == 0d ||Math.abs(data_ins.getEma_histogram()) > ema_histo_max){
                        ema_histo_max = Math.abs(data_ins.getEma_histogram());
                    }
                }
                if(data_ins.getEma_histogram() != null){
                    if(ema_histo_min == 0d || Math.abs(data_ins.getEma_histogram()) <= ema_histo_min){
                        ema_histo_min = Math.abs(data_ins.getEma_histogram());
                    }
                }

                if(data_ins.getTrix_histogram() != null){
                    if(trix_histo_max == 0d ||Math.abs(data_ins.getTrix_histogram()) > trix_histo_max){
                        trix_histo_max = Math.abs(data_ins.getTrix_histogram());
                    }
                }
                if(data_ins.getTrix_histogram() != null){
                    if(trix_histo_min == 0d || Math.abs(data_ins.getTrix_histogram()) <= trix_histo_min){
                        trix_histo_min = Math.abs(data_ins.getTrix_histogram());
                    }
                }

                if(data_ins.getVwa_histogram() != null){
                    if(vwa_histo_max == 0d ||Math.abs(data_ins.getVwa_histogram()) > vwa_histo_max){
                        vwa_histo_max = Math.abs(data_ins.getVwa_histogram());
                    }
                }
                if(data_ins.getVwa_histogram() != null){
                    if(vwa_histo_min == 0d || Math.abs(data_ins.getVwa_histogram()) <= vwa_histo_min){
                        vwa_histo_min = Math.abs(data_ins.getVwa_histogram());
                    }
                }

                if(data_ins.getMomentum_histogram() != null){
                    if(momentum_histo_max == 0d ||Math.abs(data_ins.getMomentum_histogram()) > momentum_histo_max){
                        momentum_histo_max = Math.abs(data_ins.getMomentum_histogram());
                    }
                }
                if(data_ins.getMomentum_histogram() != null){
                    if(momentum_histo_min == 0d || Math.abs(data_ins.getMomentum_histogram()) <= momentum_histo_min){
                        momentum_histo_min = Math.abs(data_ins.getMomentum_histogram());
                    }
                }

                if(data_ins.getPrice_slope_histogram() != null){
                    if(slope_max == 0d ||Math.abs(data_ins.getPrice_slope_histogram()) > slope_max){
                        slope_max = Math.abs(data_ins.getPrice_slope_histogram());
                    }
                }
                if(data_ins.getPrice_slope_histogram() != null){
                    if(slope_min == 0d || Math.abs(data_ins.getPrice_slope_histogram()) <= slope_min){
                        slope_min = Math.abs(data_ins.getPrice_slope_histogram());
                    }
                }
            }

            Double close_delta = (close_max-close_min)/2d;
            close_mean = close_mean/close_count;

            Double macd_delta = (macd_histo_max-macd_histo_min);
            Double ema_delta = (ema_histo_max - ema_histo_min);
            Double trix_delta = (trix_histo_max - trix_histo_min);
            Double vwa_delta = (vwa_histo_max - vwa_histo_min);
            Double momentum_delta = (momentum_histo_max - momentum_histo_min);
            Double slope_delta = (slope_max - slope_min);

            for (DisplayData data_ins: displayData){
                data_ins.setClose((data_ins.getClose()-close_mean)/close_delta);
                data_ins.setOpen((data_ins.getOpen()-close_mean)/close_delta);
                data_ins.setHigh((data_ins.getHigh()-close_mean)/close_delta);
                data_ins.setLow((data_ins.getLow()-close_mean)/close_delta);
                data_ins.setVolume(data_ins.getVolume()/volume_max);

                if(data_ins.getIndicate_price() != null){
                    data_ins.setIndicate_price((data_ins.getIndicate_price()-close_mean)/close_delta);
                }

                if(data_ins.getTrading_price() != null){
                    data_ins.setTrading_price((data_ins.getTrading_price()-close_mean)/close_delta);
                }

                if(data_ins.getMacd_histogram() != null){
                    data_ins.setMacd_histogram(data_ins.getMacd_histogram()/macd_delta);
                }
                if(data_ins.getStochastic_d_value() != null){
                    data_ins.setStochastic_d_value(data_ins.getStochastic_d_value()/100.0d-0.5);
                }
                if(data_ins.getRsi_val() != null){
                    data_ins.setRsi_val(data_ins.getRsi_val()/100.0d-0.5);
                }
                if(data_ins.getEma_histogram() != null){
                    data_ins.setEma_histogram(data_ins.getEma_histogram()/ema_delta);
                }
                if(data_ins.getTrix_histogram() != null){
                    data_ins.setTrix_histogram(data_ins.getTrix_histogram()/trix_delta);
                }
                if(data_ins.getVwa_histogram() != null){
                    data_ins.setVwa_histogram(data_ins.getVwa_histogram()/vwa_delta);
                }
                if(data_ins.getMomentum_histogram() != null){
                    data_ins.setMomentum_histogram(data_ins.getMomentum_histogram()/momentum_delta);
                }
                if(data_ins.getPrice_slope_histogram() != null){
                    data_ins.setPrice_slope_histogram(data_ins.getPrice_slope_histogram()/slope_delta);
                }
                try{
                    //Date time_ins = sdf.parse(data_ins.getTime());
                    data_ins.setTime(data_ins.getTime());
                    log.info("data_ins: "+gson.toJson(data_ins));
                }catch (Exception ex){
                    ex.printStackTrace();
                }
            }


            modelAndView.addObject("instrument",stocks_name);
            modelAndView.addObject("trader_name", jobName);
            modelAndView.addObject("trader_type", jobGroup);
            modelAndView.addObject("rawdata", displayData);
            modelAndView.addObject("tradingdata", tradingData);
            modelAndView.addObject("algorithm",alg_no);
            modelAndView.addObject("set_no",set_no);

            return modelAndView;

        }

    @RequestMapping(value="/export", method = { RequestMethod.GET, RequestMethod.POST })
    public Object export(HttpServletRequest request, HttpServletResponse response){

        log.info("export: ");
        String jobName = request.getParameter("jobName");
        String jobGroup = request.getParameter("jobGroup");
        String set_no = request.getParameter("set_no");
        String update_flag = request.getParameter("update");
        String alg_no = request.getParameter("alg");

        log.info("jobName: {}, jobGroup:{}, set_no:{}, update:{}, alg:{}", jobName, jobGroup, set_no, update_flag, alg_no);
        if(StringUtils.isEmpty(alg_no)){
            alg_no = "9";
        }
        int indx_no = Integer.parseInt(set_no)-1;

        String[] name_array = jobName.split("-");
        String stocks_name = name_array[0];

        List<IndicatorParam> params = jobMapper.findParameters_optimized(stocks_name);
        IndicatorParam indicatorParam = params.get(indx_no);

        QueryReq req = new QueryReq();
        req.setStocks_name(stocks_name);
        req.setNumber(total_window);

        if(StringUtils.isNotEmpty(update_flag) && update_flag.equalsIgnoreCase("true")){
            if(jobGroup.equalsIgnoreCase("STKS")){
                LocalDate now_local = LocatTime();
                LocalDate start_time_local = now_local.minusDays(10);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                Date start_time = Date.from(start_time_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                String start_time_str = sdf.format(start_time);
                Date now = Date.from(now_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                String end_time_str = sdf.format(now);
                String count = "1000";
                log.info("update Oanda, start_time: "+start_time_str+", end_time: "+end_time_str);

                //String check_flag = datasourcefeign.retrieve_history_data_ib(stocks_name, duration);
                String check_flag = datasourcefeign.retrieve_history_twelvedata(stocks_name, start_time_str, end_time_str);
            }else{
                LocalDate now_local = LocatTime();
                LocalDate start_time_local = now_local.minusDays(10);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date start_time = Date.from(start_time_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                String start_time_str = sdf.format(start_time);
                Date now = Date.from(now_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
                String end_time_str = sdf.format(now);
                datasourcefeign.retrieve_history_data_oanda(stocks_name, start_time_str, end_time_str, "1000");
            }
        }

        List<IntraDayData> rawdata = null;
        if(jobGroup.equalsIgnoreCase("FX")){
            rawdata = datasourcefeign.retrieve_database_oanda(req);
        }else{
            rawdata = datasourcefeign.retrieve_database_twelvedata(req);
        }
        rawdata = sortIntraDayDataList(rawdata);

        SimpleDateFormat sdf_new  = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
        List<TradingData> tradingData = tradingFeignClient.trading_regression(stocks_name, String.valueOf(total_window), sdf_new.format(new Date()) ,alg_no, indicatorParam);

        try (FileWriter rawWriter = new FileWriter("raw.csv");
             CSVPrinter rawPrinter = new CSVPrinter(rawWriter, CSVFormat.DEFAULT.withHeader("id", "name", "time", "open", "high", "low", "close", "volume", "create_date", "info_id"));
             FileWriter tradeWriter = new FileWriter("trade.csv");
             CSVPrinter tradePrinter = new CSVPrinter(tradeWriter, CSVFormat.DEFAULT.withHeader("id", "instrument_name", "trader_id", "trade_id", "external_trade_id", "trade_status", "entry_date", "close_date", "position", "trade_volume", "entry_price", "target_price", "lost_threshold_price", "current_amount", "close_price", "profit", "profit_rate", "accumulate_profit_rate", "fee", "create_date", "update_date"))) {

            for (IntraDayData data : rawdata) {
                rawPrinter.printRecord(data.getId(), data.getName(), data.getTime(), data.getOpen(), data.getHigh(), data.getLow(), data.getClose(), data.getVolume(), data.getCreate_date(), data.getInfo_id());
            }

            for (TradingData data : tradingData) {
                tradePrinter.printRecord(data.getId(), data.getInstrument_name(), data.getTrader_id(), data.getTrade_id(), data.getExternal_trade_id(), data.getTrade_status(), data.getEntry_date(), data.getClose_date(), data.getPosition(), data.getTrade_volume(), data.getEntry_price(), data.getTarget_price(), data.getLost_threshold_price(), data.getCurrent_amount(), data.getClose_price(), data.getProfit(), data.getProfit_rate(), data.getAccumulate_profit_rate(), data.getFee(), data.getCreate_date(), data.getUpdate_date());
            }
            return Message.success("Exported to raw.csv and trade.csv");
        } catch (IOException e) {
            log.error("Export failed", e);
            return Message.failure("Export failed: " + e.getMessage());
        }
    }

        private List<IntraDayData> sortIntraDayDataList(List<IntraDayData> list){
            Collections.sort(list, new Comparator<IntraDayData>(){
                public int compare(IntraDayData o1, IntraDayData o2){
                    return o1.getTime().compareTo(o2.getTime());
                }
            });

            return list;
        }

        private List<TrendData> sortTrendDataList(List<TrendData> list){
            Collections.sort(list, new Comparator<TrendData>(){
                public int compare(TrendData o1, TrendData o2){
                    return o1.getTime().compareTo(o2.getTime());
                }
            });

            return list;
        }

        private List<TradingIndicator> sortTradingIndicators(List<TradingIndicator> list){
            Collections.sort(list, new Comparator<TrendData>(){
                public int compare(TrendData o1, TrendData o2){
                    return o1.getTime().compareTo(o2.getTime());
                }
            });

            return list;
        }

        @RequestMapping(value="/trade_optimize", method = { RequestMethod.GET, RequestMethod.POST })
        public ModelAndView trade_optimize(HttpServletRequest request, HttpServletResponse response){

            ModelAndView modelAndView = new ModelAndView("trader_optimize");

            log.info("trade_optimize: ");
            String stocks_name = request.getParameter("stocks_name");

            String rtn = tradingFeignClient.trading_optimize(stocks_name);

            return modelAndView;

        }

    @RequestMapping(value="/retrieve_history", method = { RequestMethod.GET, RequestMethod.POST })
    public ModelAndView retrieve_history(HttpServletRequest request, HttpServletResponse response){

        ModelAndView modelAndView = new ModelAndView("trader_optimize");

        log.info("retrieve_history: ");
        String stocks_name = request.getParameter("stocks_name");
        String duration = request.getParameter("duration");
        String jobGroup = request.getParameter("jobGroup");

        if(jobGroup.equalsIgnoreCase("STKS")){
            LocalDate now_local = LocatTime();
            LocalDate start_time_local = now_local.minusDays(10);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            Date start_time = Date.from(start_time_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
            String start_time_str = sdf.format(start_time);
            Date now = Date.from(now_local.atStartOfDay().atZone(ZoneId.of("America/Toronto")).toInstant());
            String end_time_str = sdf.format(now);
            String count = "1000";
            log.info("update Oanda, start_time: "+start_time_str+", end_time: "+end_time_str);

            //String check_flag = datasourcefeign.retrieve_history_data_ib(stocks_name, duration);
            String check_flag = datasourcefeign.retrieve_history_twelvedata(stocks_name, start_time_str, end_time_str);
        }else{
            Date now = new Date();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(now);
            calendar.add(Calendar.DAY_OF_MONTH, -2);
            Date start_time = calendar.getTime();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String start_time_str = sdf.format(start_time);
            String end_time_str = "now";
            String count = "200";
            String check_flag = datasourcefeign.retrieve_history_data_oanda(stocks_name, start_time_str, end_time_str, count);
        }

        return modelAndView;

    }

    public LocalDate LocatTime(){

        ZonedDateTime utcDateTime = ZonedDateTime.now();// Example UTC time

        log.info("UTC Time: " + utcDateTime.format(DateTimeFormatter.ISO_ZONED_DATE_TIME));

        // Define the target time zone (Eastern Time)
        ZoneId easternZone = ZoneId.of("America/New_York");

        // Convert the UTC ZonedDateTime to the Eastern Time Zone
        ZonedDateTime easternDateTime = utcDateTime.withZoneSameInstant(easternZone);

        log.info("Eastern Time: " + easternDateTime.format(DateTimeFormatter.ISO_ZONED_DATE_TIME));

        return easternDateTime.toLocalDate();
    }
}
