package cn.bigproject.infrastructure.persistent.po;

import lombok.Data;
import java.util.Date;

//抽奖策略

@Data
public class Strategy {
    /**自增ID*/
    private Long id;

    /**抽奖策略ID*/
    private Long strategyId;

    /**策略描述*/
    private String strategyDesc;

    /**规则模型*/
    private String ruleModels;

    /**创建时间*/
    private Date createTime;

    /**更新时间*/
    private Date updateTime;

}
//CREATE TABLE `strategy` (
//        `id` bigint(11) unsigned NOT NULL AUTO_INCREMENT COMMENT '自增ID',
//        `strategy_id` bigint(8) NOT NULL COMMENT '抽奖策略ID',
//        `strategy_desc` varchar(128) NOT NULL DEFAULT '' COMMENT '抽奖策略描述',
//        `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
//        `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
//PRIMARY KEY (`id`),
//KEY `idx_strategy_id` (`strategy_id`)
//        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
