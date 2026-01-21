package cn.bigproject.domain.Strategy.model.entity;


import cn.bigproject.types.common.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StrategyRuleEntity {
    /** 抽奖策略ID */
    private Long strategyId;
    /** 抽奖奖品ID【规则类型为策略，则不需要奖品ID】 */
    private Integer awardId;
    /** 抽象规则类型；1-策略规则、2-奖品规则 */
    private Integer ruleType;
    /** 抽奖规则类型【rule_random - 随机值计算、rule_lock - 抽奖几次后解锁、rule_luck_award - 幸运奖(兜底奖品)】 */
    private String ruleModel;
    /** 抽奖规则比值 */
    private String ruleValue;
    /** 抽奖规则描述 */
    private String ruleDesc;

    /**
     * 获取权重值
     * 数据案例；4000:102,103,104,105 5000:102,103,104,105,106,107 6000:102,103,104,105,106,107,108,109
     */

    public Map<String, List<Integer>> getRuleWeightValue(){
        //规则模型不是rule_weight，返回
        if(!ruleModel.equals("rule_weight")) return null;
        //切分为4000:102,103,104,105        5000:102,103,104,105,106,107   6000:102,103,104,105,106,107,108,109 三部分
        String[] ruleValueGroups = ruleValue.split(Constants.SPACE);
        //创建一个Map集合，用于存放结果
        Map<String,List<Integer>> resultMap = new HashMap<>();
        for(String ruleValueGroup :ruleValueGroups){
            //如果存在空值则直接返回
            if(ruleValueGroup==null||ruleValueGroup.isEmpty()) return resultMap;
            //继续分割4000   102,103,104,105成两部分
            String[] part = ruleValueGroup.split(Constants.COLON);
            if(part.length!=2){
                throw new IllegalArgumentException("规则值格式错误，请重新配置"+ruleValueGroup);
            }

            List<Integer> values=new ArrayList<>();
            String[] valueStrings = part[1].split(Constants.SPLIT);
            for(String valueString:valueStrings){
                //102 103 104 105存入集合
                values.add(Integer.parseInt(valueString));  //Integer.parseInt()不缓存Integer.valueOf（）会存储
            }
            //key=4000:102,103,104,105  values存入Map集合
            resultMap.put(ruleValueGroup,values);
        }

        return resultMap;

    }

}
