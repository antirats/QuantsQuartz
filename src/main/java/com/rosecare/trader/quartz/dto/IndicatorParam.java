package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class IndicatorParam {
    private Integer id;
    private String instrument;
    private Integer macd_fast_meas;
    private Integer macd_slow_meas;
    private Integer macd_signal_meas;
    private Integer kwindow;
    private Integer dwindow;
    private Integer histo_fast_meas;
    private Integer histo_slow_meas;
    private Integer ma_window;
    private Integer matrix_window;
    private String active;
    private String set_no;
    private Double profit_rate;
    private Double win_rate;
    private Integer net_win_count;
    private Integer threshold_re;//estimated histogram sign change length for +-, -+
    private Integer threshold_ext;//estimated histogram sign change length for ++, --
}
