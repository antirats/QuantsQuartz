package com.rosecare.trader.quartz.mapper;

import com.rosecare.trader.quartz.dto.SchedulerJobInfo;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;

public class JobMapperSql {

    Logger logger = LoggerFactory.getLogger(JobMapperSql.class);

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public String save(SchedulerJobInfo parameters) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sql = new StringBuilder();
        sql.append("insert into stocks.`quartz_jobs` ");
        sql.append("(jobId," +
                "jobName," +
                "jobType," +
                "jobGroup," +
                "jobStatus," +
                "jobClass," +
                "cronExpression," +
                "jobDesc," +
                "interfaceName," +
                "repeatTime," +
                "cronJob) values");
        sql.append("(");
        sql.append("'"+parameters.getJobName()+"', ");
        sql.append("'"+parameters.getJobName()+"', ");
        sql.append("'"+parameters.getJobGroup()+"', ");
        sql.append("'"+parameters.getJobGroup()+"', ");
        sql.append("'"+parameters.getJobStatus()+"', ");
        sql.append("'"+parameters.getJobClass()+"', ");
        sql.append("'"+parameters.getCronExpression()+"', ");
        sql.append("'"+parameters.getJobDesc()+"', ");
        sql.append("'"+parameters.getInterfaceName()+"', ");;
        sql.append(" "+parameters.getRepeatTime()+", ");
        sql.append(" '"+parameters.getCronJob()+"' ");
        sql.append(")");

        logger.info("sql =" + sql.toString());

        return sql.toString();
    }

    public String update(SchedulerJobInfo parameters) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sql = new StringBuilder();
        sql.append("update stocks.`quartz_jobs` set ");
        if(StringUtils.isNotEmpty(parameters.getJobStatus())){
            sql.append("jobStatus=#{jobStatus},");
        }
        if(StringUtils.isNotEmpty(parameters.getCronExpression())){
            sql.append("cronExpression=#{cronExpression},");
        }
        sql.deleteCharAt(sql.length()-1);
        sql.append(" where jobName=#{jobName} ");

        logger.info("sql =" + sql.toString());
        return sql.toString();
    }

    public String delete(SchedulerJobInfo parameters) {

        StringBuilder sql = new StringBuilder();
        sql.append("delete from stocks.`quartz_jobs` ");
        sql.append(" where jobName=#{jobName}");

        logger.info("sql =" + sql.toString());

        return sql.toString();
    }

}
