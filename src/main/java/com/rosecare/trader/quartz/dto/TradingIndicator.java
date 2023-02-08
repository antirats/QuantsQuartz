package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TradingIndicator extends TrendData{
    private String position;
    private String action;
    private Double price_suggest;
}