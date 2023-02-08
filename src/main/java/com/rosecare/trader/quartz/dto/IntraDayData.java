package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class IntraDayData {
    private int id;
    private String name;
    private Date time;
    private double open;
    private double high;
    private double low;
    private double close;
    private int volume;
    private Date create_date;
    private String info_id;
}

