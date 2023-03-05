package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TrendData extends TimeData{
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
    private Integer trix_depth;
    private Double vwa_histogram;
    private String vwa_sign;
    private Integer vwa_depth;
    private Double momentum_histogram;
    private String momentum_sign;
    private Integer momentum_depth;
    private Double high_price;
    private Double low_price;
}
