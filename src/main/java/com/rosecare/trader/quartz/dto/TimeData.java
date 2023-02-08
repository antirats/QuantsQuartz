package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class TimeData {
    private Integer idx;
    private Date time;
    private Double value;
}
