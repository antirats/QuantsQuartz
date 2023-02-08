package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QueryReq {
    private String stocks_name;
    private String start_time;
    private String end_time;
    private int number;
}
