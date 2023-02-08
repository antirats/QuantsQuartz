package com.rosecare.trader.quartz.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rosecare.trader.quartz.dto.SchedulerJobInfo;
import com.rosecare.trader.quartz.job.SimpleCronJob;
import com.rosecare.trader.quartz.job.SimpleJob;
import com.rosecare.trader.quartz.mapper.JobMapper;
import com.rosecare.trader.quartz.scheduler.JobScheduleCreator;
import org.apache.commons.lang.time.DateUtils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Service;
import org.thymeleaf.util.StringUtils;

import java.util.Date;
import java.util.List;

@Service
public class SchedulerJobService {

    Logger logger = LoggerFactory.getLogger(SchedulerJobService.class);

    @Autowired
    private Scheduler scheduler;

    @Autowired
    private SchedulerFactoryBean schedulerFactoryBean;

    @Autowired
    private JobMapper jobMapper;

    @Autowired
    private ApplicationContext context;

    @Autowired
    private JobScheduleCreator scheduleCreator;

    @Autowired
    TraderService traderService;

    Gson gson = new GsonBuilder().create();


    public SchedulerMetaData getMetaData() throws SchedulerException {
        SchedulerMetaData metaData = scheduler.getMetaData();
        return metaData;
    }

    public List<SchedulerJobInfo> getAllJobList() {
        return jobMapper.findAll();
    }


    public void saveOrUpdate(SchedulerJobInfo scheduleJob) throws Exception {


        SchedulerJobInfo getJobInfo = jobMapper.findByJobGroupName(scheduleJob.getJobName(), scheduleJob.getJobGroup());

        if (getJobInfo == null) {
            logger.info("Job Info: {}", gson.toJson(scheduleJob));
            if (scheduleJob.getCronExpression() !=null && scheduleJob.getCronExpression().length() > 0) {
                scheduleJob.setCronExpression(scheduleJob.getCronExpression());
                scheduleJob.setJobClass(SimpleCronJob.class.getName());
                scheduleJob.setCronJob(true);
            } else {
                scheduleJob.setJobClass(SimpleJob.class.getName());
                scheduleJob.setCronJob(false);
                scheduleJob.setRepeatTime((long) 1);
            }
            scheduleNewJob(scheduleJob);
        } else {
            getJobInfo.setJobStatus(scheduleJob.getJobStatus());
            updateScheduleJob(getJobInfo);
        }
        scheduleJob.setJobDesc("i am job number " + scheduleJob.getId());
        scheduleJob.setInterfaceName("interface_" + scheduleJob.getId());
        logger.info(">>>>> jobName = [" + scheduleJob.getJobName() + "]" + " created.");
    }

    private void scheduleNewJob(SchedulerJobInfo jobInfo) {
        try {
            Scheduler scheduler = schedulerFactoryBean.getScheduler();

            JobDetail jobDetail = JobBuilder
                    .newJob((Class<? extends QuartzJobBean>) Class.forName(jobInfo.getJobClass()))
                    .withIdentity(jobInfo.getJobName(), jobInfo.getJobGroup()).build();
            if (!scheduler.checkExists(jobDetail.getKey())) {

                jobDetail = scheduleCreator.createJob(
                        (Class<? extends QuartzJobBean>) Class.forName(jobInfo.getJobClass()), false, context,
                        jobInfo.getJobName(), jobInfo.getJobGroup());

                int addMinuteTime = 1;
                Date targetTime = new Date();
                System.out.println("Before Adding : " + targetTime);
                targetTime = DateUtils.addMinutes(targetTime, addMinuteTime);

                Trigger trigger;
                if (jobInfo.getCronJob()) {
                    trigger = scheduleCreator.createCronTrigger(
                            jobInfo.getJobName(),
                            targetTime,
                            jobInfo.getCronExpression(),
                            SimpleTrigger.MISFIRE_INSTRUCTION_FIRE_NOW);
                } else {
                    trigger = scheduleCreator.createSimpleTrigger(
                            jobInfo.getJobName(),
                            targetTime,
                            jobInfo.getRepeatTime(),
                            SimpleTrigger.MISFIRE_INSTRUCTION_FIRE_NOW);
                }

                Date schedule_date = scheduler.scheduleJob(jobDetail, trigger);
                String trader_flag = traderService.add_stocks_trader(jobDetail.getKey(), schedule_date);
                if(trader_flag.equalsIgnoreCase("OK")){
                    logger.info(">>>>> jobName = [" + jobInfo.getJobName() + "]" + " scheduled.");
                    jobInfo.setJobStatus("SCHEDULED");
                }else{
                    logger.info(">>>>> jobName = [" + jobInfo.getJobName() + "]" + " fail to create trader.");
                    jobInfo.setJobStatus("FAILED");
                }

                jobMapper.save(jobInfo);

            } else {
                logger.error("scheduleNewJobRequest.jobAlreadyExist");
            }
        } catch (ClassNotFoundException e) {
            logger.error("Class Not Found - {}", jobInfo.getJobClass(), e);
        } catch (SchedulerException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void updateScheduleJob(SchedulerJobInfo jobInfo) {
        Trigger newTrigger;

        int addMinuteTime = 1;
        Date targetTime = new Date();
        System.out.println("Before Adding time : " + targetTime);
        targetTime = DateUtils.addMinutes(targetTime, addMinuteTime);

        if (jobInfo.getCronJob()) {
            newTrigger = scheduleCreator.createCronTrigger(
                    jobInfo.getJobName(),
                    targetTime,
                    jobInfo.getCronExpression(),
                    SimpleTrigger.MISFIRE_INSTRUCTION_FIRE_NOW);
        } else {

            newTrigger = scheduleCreator.createSimpleTrigger(
                    jobInfo.getJobName(),
                    targetTime,
                    jobInfo.getRepeatTime(),
                    SimpleTrigger.MISFIRE_INSTRUCTION_FIRE_NOW);
        }
        try {
            SchedulerJobInfo getJobInfo = jobMapper.findByJobName(jobInfo.getJobName());
            schedulerFactoryBean.getScheduler().rescheduleJob(TriggerKey.triggerKey(getJobInfo.getJobName()), newTrigger);
            getJobInfo.setCronExpression(jobInfo.getCronExpression());
            getJobInfo.setJobStatus("EDITED & SCHEDULED");
            jobMapper.update(getJobInfo);
            logger.info(">>>>> jobName = [" + getJobInfo.getJobName() + "]" + " updated and scheduled.");
        } catch (SchedulerException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public boolean startJobNow(SchedulerJobInfo jobInfo) {
        try {
            SchedulerJobInfo getJobInfo = jobMapper.findByJobName(jobInfo.getJobName());
            getJobInfo.setJobStatus("SCHEDULED & STARTED");
            jobMapper.update(getJobInfo);
            schedulerFactoryBean.getScheduler().triggerJob(new JobKey(jobInfo.getJobName(), jobInfo.getJobGroup()));
            logger.info(">>>>> jobName = [" + jobInfo.getJobName() + "]" + " scheduled and started now.");
            return true;
        } catch (SchedulerException e) {
            logger.error("Failed to start new job - {}", jobInfo.getJobName(), e);
            return false;
        }
    }

    public boolean resumeJob(SchedulerJobInfo jobInfo) {
        try {
            SchedulerJobInfo getJobInfo = jobMapper.findByJobName(jobInfo.getJobName());
            getJobInfo.setJobStatus("RESUMED");
            jobMapper.update(getJobInfo);
            schedulerFactoryBean.getScheduler().resumeJob(new JobKey(jobInfo.getJobName(), jobInfo.getJobGroup()));
            logger.info(">>>>> jobName = [" + jobInfo.getJobName() + "]" + " resumed.");

            return true;
        } catch (SchedulerException e) {
            logger.error("Failed to resume job - {}", jobInfo.getJobName(), e);
            return false;
        }
    }

    public boolean pauseJob(SchedulerJobInfo jobInfo) {
        try {
            SchedulerJobInfo getJobInfo = jobMapper.findByJobGroupName(jobInfo.getJobName(), jobInfo.getJobGroup());
            if(getJobInfo != null){
                getJobInfo.setJobStatus("PAUSED");
                jobMapper.update(getJobInfo);
            }
            schedulerFactoryBean.getScheduler().pauseJob(new JobKey(jobInfo.getJobName(), jobInfo.getJobGroup()));
            logger.info(">>>>> jobName = [" + jobInfo.getJobName() + "]" + " paused.");
            return true;
        } catch (SchedulerException e) {
            logger.error("Failed to pause job - {}", jobInfo.getJobName(), e);
            return false;
        }
    }

    public boolean deleteJob(SchedulerJobInfo jobInfo) {
        try {
            SchedulerJobInfo getJobInfo = jobMapper.findByJobGroupName(jobInfo.getJobName(), jobInfo.getJobGroup());
            if(getJobInfo != null){
                jobMapper.delete(getJobInfo);
            }
            logger.info(">>>>> jobName = [" + jobInfo.getJobName() + "]" + " deleted.");
            return schedulerFactoryBean.getScheduler().deleteJob(new JobKey(jobInfo.getJobName(), jobInfo.getJobGroup()));
        } catch (SchedulerException e) {
            logger.error("Failed to delete job - {}", jobInfo.getJobName(), e);
            return false;
        }
    }
}
