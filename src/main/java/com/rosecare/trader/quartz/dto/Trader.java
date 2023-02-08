package com.rosecare.trader.quartz.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class Trader {
    private Integer id;//, 'int', 'NO', 'PRI', NULL, 'auto_increment'

    private String trader_name;//', 'varchar(128)', 'NO', '', NULL, ''

    private String trader_type;//', 'varchar(16)', 'NO', '', NULL, ''

    private String trader_id;//', 'varchar(128)', 'NO', 'UNI', NULL, ''

    private String trader_status;//', 'datetime', 'YES', '', NULL, ''

    private String init_amount;//', 'varchar(64)', 'YES', '', NULL, ''
    private String current_amount;//', 'varchar(45)', 'YES', '', NULL, ''
    private String currency_type;//
    private String profit;//', 'varchar(64)', 'YES', '', NULL, ''
    private String fee;//', 'varchar(64)', 'YES', '', NULL, ''
    private String create_date;//', 'datetime', 'YES', '', NULL, ''
    private String update_date;//', 'datetime', 'YES', '', NULL, ''
}
