package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Getter
@Setter
public class SchedulerJobInfo {
    private String id;//, 'int', 'NO', 'PRI', NULL, 'auto_increment'
    private String jobName;//', 'varchar(64)', 'NO', '', NULL, ''
    private String jobId;//
    private String jobType;//
    private String jobGroup;//', 'varchar(64)', 'YES', '', NULL, ''
    private String jobStatus;//', 'varchar(16)', 'YES', '', NULL, ''
    private String jobClass;//', 'varchar(32)', 'YES', '', NULL, ''
    private String cronExpression;//', 'varchar(32)', 'YES', '', NULL, ''
    private String jobDesc;//', 'varchar(64)', 'YES', '', NULL, ''
    private String interfaceName;//', 'varchar(64)', 'YES', '', NULL, ''
    private Long repeatTime;//', 'int', 'YES', '', NULL, ''
    private Boolean cronJob;//', 'tinyint', 'NO', '', NULL, ''
}
