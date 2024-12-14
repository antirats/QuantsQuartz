package com.rosecare.trader.quartz.job;

import com.rosecare.trader.quartz.dto.SchedulerJobInfo;
import com.rosecare.trader.quartz.mapper.JobMapper;
import com.rosecare.trader.quartz.service.SchedulerJobService;
import com.rosecare.trader.quartz.service.TraderService;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

@DisallowConcurrentExecution
public class SimpleCronJob extends QuartzJobBean {
    Logger logger = LoggerFactory.getLogger(SimpleJob.class);

    @Autowired
    TraderService traderService;

    @Autowired
    SchedulerJobService schedulerJobService;

    @Autowired
    JobMapper jobMapper;


    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        logger.info("SimpleCronJob Start................");
        JobDetail detail = context.getJobDetail();
        logger.info("Counting - {}", detail.getKey());
        try {
            JobKey key = detail.getKey();
            if(key != null){
                String rtn_str = traderService.query_stocks_trader(key);
                logger.info("query_stocks_trader, return="+rtn_str);
                if(rtn_str.equalsIgnoreCase("NOTEXIST")){
                    SchedulerJobInfo info = new SchedulerJobInfo();
                    info.setJobName(key.getName());
                    info.setJobGroup(key.getGroup());
                    boolean delete_flag = schedulerJobService.deleteJob(info);
                    logger.info("The job is deleted, due to: "+rtn_str);
                }else{
                    SchedulerJobInfo info = new SchedulerJobInfo();
                    info.setJobName(key.getName());
                    info.setJobGroup(key.getGroup());
                    logger.info("The job is updated, due to: "+rtn_str);
                    schedulerJobService.saveOrUpdate(info);
                }

                //....................................refresh the detail page.................................................
                //String redirect_url = "api/trade_detail?jobName="+key.getName()+"&jobGroup="+key.getGroup()+"&set_no=1";

            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage(), e);
        }
        logger.info("SimpleCronJob End................");
    }
}