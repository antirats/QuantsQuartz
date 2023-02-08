package com.rosecare.trader.quartz.config;

import com.mysql.cj.log.LogFactory;
import com.rosecare.trader.quartz.scheduler.JobScheduleCreator;
import com.rosecare.trader.quartz.scheduler.SchedulerJobFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.PropertiesFactoryBean;
import org.springframework.boot.autoconfigure.quartz.QuartzProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Properties;

@Configuration
public class SchedulerConfig {

    Logger logger = LoggerFactory.getLogger(SchedulerConfig.class);

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private QuartzProperties properties_qz;

    @Bean
    public SchedulerFactoryBean schedulerFactoryBean() {

        try{
            SchedulerJobFactory jobFactory = new SchedulerJobFactory();
            jobFactory.setApplicationContext(applicationContext);

            //Properties properties = new Properties();
            //properties.putAll(properties_qz.getProperties());

            SchedulerFactoryBean factory = new SchedulerFactoryBean();
            factory.setOverwriteExistingJobs(true);
            factory.setDataSource(dataSource);
            factory.setQuartzProperties(quartzProperties());
            factory.setJobFactory(jobFactory);
            return factory;
        }catch (Exception ex){
            ex.printStackTrace();
            logger.error("Excpetion in schedulerFactoryBean, "+ex.getMessage());
            return null;
        }
    }

    public Properties quartzProperties() throws IOException {
        PropertiesFactoryBean propertiesFactoryBean = new PropertiesFactoryBean();
        propertiesFactoryBean.setLocation(new ClassPathResource("/quartz.properties"));
        propertiesFactoryBean.afterPropertiesSet();
        return propertiesFactoryBean.getObject();
    }
}
