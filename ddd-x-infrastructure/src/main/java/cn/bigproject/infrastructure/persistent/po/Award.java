package cn.bigproject.infrastructure.persistent.po;

import lombok.Data;

import java.util.Date;
/*奖品*/
@Data
public class Award {

    /**自增ID*/
    private Long id;
    /**奖品ID*/
    private Integer awardId;
    /**奖品键名，用于业务逻辑识别*/
    private String awardKey;
    /**奖品配置信息，如数值、模型列表等*/
    private String awardConfig;
    /**奖品描述*/
    private String awardDesc;
    /**创建时间*/
    private Date createTime;
    /**更新时间*/
    private Date updateTime;

}
/*CREATE TABLE `award` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    `award_id` INT NOT NULL COMMENT '奖品ID',
    `award_key` VARCHAR(64) NOT NULL COMMENT '奖品键名，用于业务逻辑识别',
    `award_config` VARCHAR(255) DEFAULT NULL COMMENT '奖品配置信息，如数值、模型列表等',
    `award_desc` VARCHAR(255) NOT NULL COMMENT '奖品描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_award_id` (`award_id`),
    KEY `idx_award_key` (`award_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖品配置表';*/
