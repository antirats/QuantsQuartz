package com.rosecare.trader.quartz.dto;

import com.mysql.cj.util.StringUtils;
import com.rosecare.facade.model.IntraDayData;
import com.rosecare.facade.model.TrendData;
import com.rosecare.facade.trading.TradingIndicator;
import lombok.Getter;
import lombok.Setter;

import java.text.SimpleDateFormat;
import java.util.Date;

@Getter
@Setter
public class DisplayData {
    private String id;
    private long time;
    private Double open;
    private Double high;
    private Double low;
    private Double close;
    private Double volume;

    private Double macd_histogram;
    private String macd_sign;
    private Integer macd_depth;
    private Double rsi_val;
    private String rsi_sign;
    private Double stochastic_d_value;
    private Double stochastic_k_value;
    private String stochastic_sign;
    private Integer stochastic_depth;
    private Double ema_histogram;
    private String ema_sign;
    private Double trix_histogram;
    private String trix_sign;
    private Double vwa_histogram;
    private String vwa_sign;
    private Double momentum_histogram;
    private String momentum_sign;
    private Double indicate_price;
    private String indicate_position;
    private String indicate_action;
    private Double price_slope;
    private Double price_slope_histogram;

    private Double trading_price;
    private String trading_position;
    private String trading_action;

    public DisplayData(IntraDayData dayData){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        this.setId(String.valueOf(dayData.getId()));
        this.setTime(dayData.getTime().getTime());
        this.setOpen(dayData.getOpen());
        this.setHigh(dayData.getHigh());
        this.setLow(dayData.getLow());
        this.setClose(dayData.getClose());
        this.setVolume(Double.parseDouble(String.valueOf(dayData.getVolume())));
    }

    public void AddTrendData(TrendData trendData){
        this.setMacd_histogram(trendData.getMacd_histogram());
        this.setMacd_sign(trendData.getMacd_sign());
        this.setMacd_depth(trendData.getMacd_depth());
        this.setRsi_val(trendData.getRsi_val());
        this.setRsi_sign(trendData.getRsi_sign());
        this.setStochastic_d_value(trendData.getStochastic_d_value());
        this.setStochastic_k_value(trendData.getStochastic_k_value());
        this.setStochastic_sign(trendData.getStochastic_sign());
        this.setStochastic_depth(trendData.getStochastic_depth());
        this.setEma_histogram(trendData.getEma_histogram());
        this.setEma_sign(trendData.getEma_sign());
        this.setTrix_histogram(trendData.getTrix_histogram());
        this.setTrix_sign(trendData.getTrix_sign());
        this.setMomentum_histogram(trendData.getMomentum_histogram());
        this.setMomentum_sign(trendData.getMomentum_sign());
    }

    public void AddTradingIndicator(TradingIndicator trendData){
        this.setMacd_histogram(trendData.getMacd_histogram());
        this.setMacd_sign(trendData.getMacd_sign());
        this.setMacd_depth(trendData.getMacd_depth());
        this.setRsi_val(trendData.getRsi_val());
        this.setRsi_sign(trendData.getRsi_sign());
        this.setStochastic_d_value(trendData.getStochastic_d_value());
        this.setStochastic_k_value(trendData.getStochastic_k_value());
        this.setStochastic_sign(trendData.getStochastic_sign());
        this.setStochastic_depth(trendData.getStochastic_depth());
        this.setEma_histogram(trendData.getEma_histogram());
        this.setEma_sign(trendData.getEma_sign());
        this.setTrix_histogram(trendData.getTrix_histogram());
        this.setTrix_sign(trendData.getTrix_sign());
        this.setVwa_histogram(trendData.getVwa_histogram());
        this.setVwa_sign(trendData.getVwa_sign());
        this.setMomentum_histogram(trendData.getMomentum_histogram());
        this.setMomentum_sign(trendData.getMomentum_sign());
        this.setPrice_slope(trendData.getSlope());
        this.setPrice_slope_histogram(trendData.getSlope_histogram());

        if(!StringUtils.isNullOrEmpty(trendData.getAction()) && (
                trendData.getAction().equalsIgnoreCase("sale") ||trendData.getAction().equalsIgnoreCase("buy"))){
            this.setIndicate_price(trendData.getPrice_suggest());
            this.setIndicate_position(trendData.getPosition());
            this.setIndicate_action(trendData.getAction());
        }
    }
}
