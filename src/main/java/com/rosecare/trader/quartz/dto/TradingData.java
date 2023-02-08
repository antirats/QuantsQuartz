package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TradingData {
    private int idx;
    private String trade_name;
    private String trade_type;
    private String trade_id;
    private String entry_date;
    private String close_date;
    private String position;
    private double entry_price;
    private double close_price;
    private double profit;
    private double fee;
}
