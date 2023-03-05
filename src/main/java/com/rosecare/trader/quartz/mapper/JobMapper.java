package com.rosecare.trader.quartz.mapper;

import com.rosecare.trader.quartz.dto.IndicatorParam;
import com.rosecare.trader.quartz.dto.SchedulerJobInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Mapper
public interface JobMapper {

    @InsertProvider(type = JobMapperSql.class, method = "save")
    int save(SchedulerJobInfo jobInfo);

    @UpdateProvider(type = JobMapperSql.class, method= "update")
    int update(SchedulerJobInfo jobInfo);

    @Select("select * from stocks.`quartz_jobs` where jobname=#{jobname}")
    SchedulerJobInfo findByJobName(@Param("jobname") String jobname);

    @Select("select * from stocks.`quartz_jobs` where jobname=#{jobname} and jobGroup=#{jobGroup}")
    SchedulerJobInfo findByJobGroupName(@Param("jobname") String jobname, @Param("jobGroup") String jobGroup);

    @DeleteProvider(type= JobMapperSql.class, method = "delete")
    int delete(SchedulerJobInfo jobInfo);

    @Select("SELECT * FROM stocks.quartz_jobs;")
    List<SchedulerJobInfo> findAll();

    @Select("SELECT macd_fast as macd_fast_meas," +
            " macd_slow  as macd_slow_meas," +
            " macd_signal as macd_signal_meas," +
            " st_osc_k as kwindow," +
            " st_osc_d as dwindow," +
            " histogram_fast as histo_fast_meas," +
            " hisogram_slow as histo_slow_meas, " +
            " trix_ma as ma_window, " +
            " trix_matrix as matrix_window," +
            " set_no as set_no," +
            " instrument as instrument, " +
            " profit_rate as profit_rate, "+
            " win_rate as win_rate, net_win_count as net_win_count" +
            " FROM stocks.optimized_param where instrument=#{instrument} order by id, set_no desc ;")
    List<IndicatorParam> findParameters(@Param("instrument") String stocks_name);

    @Select("SELECT macd_fast as macd_fast_meas," +
            " macd_slow  as macd_slow_meas," +
            " macd_signal as macd_signal_meas," +
            " st_osc_k as kwindow," +
            " st_osc_d as dwindow," +
            " histogram_fast as histo_fast_meas," +
            " hisogram_slow as histo_slow_meas, " +
            " trix_ma as ma_window, " +
            " trix_matrix as matrix_window," +
            " set_no as set_no," +
            " instrument as instrument, " +
            " profit_rate as profit_rate, "+
            " win_rate as win_rate, net_win_count as net_win_count, " +
            " threshold_re as threshold_re, threshold_ext as threshold_ext "+
            " FROM stocks.optimized_param where instrument=#{instrument} order by win_rate desc, profit_rate desc limit 10;")
    List<IndicatorParam> findParameters_optimized(@Param("instrument") String stocks_name);
}
