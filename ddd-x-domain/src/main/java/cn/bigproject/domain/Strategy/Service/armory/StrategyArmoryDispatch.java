package cn.bigproject.domain.Strategy.Service.armory;
/*策略装配库，复制初始化策略计算*/


import cn.bigproject.domain.Strategy.model.entity.StrategyAwardEntity;
import cn.bigproject.domain.Strategy.model.entity.StrategyEntity;
import cn.bigproject.domain.Strategy.model.entity.StrategyRuleEntity;
import cn.bigproject.domain.Strategy.repository.IStrategyRepository;
import cn.bigproject.types.enums.ResponseCode;
import cn.bigproject.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.*;

import static javafx.beans.binding.Bindings.concat;

@Slf4j
@Service//声明该类是一个 Spring Bean
public class StrategyArmoryDispatch implements IStrategyArmory,IStrategyDispatch{

    @Resource
    private IStrategyRepository strategyRepository;//注入策略仓库
    @Override
    public boolean assembleLotteryStrategy(Long strategyId) {
        //1.装配抽奖策略
        List<StrategyAwardEntity> strategyAwardEntities=strategyRepository.queryStrategyAwardList(strategyId);
        //装配策略奖品概率查找表
        assembleLotteryStrategy(String.valueOf(strategyId),strategyAwardEntities);

        // 2. 权重策略配置 - 适用于 rule_weight 权重规则配置
        //查strategy表，返回策略实体
        StrategyEntity strategyEntity = strategyRepository.queryStrategyEntityByStrategyId(strategyId);
        String ruleWeight = strategyEntity.getRuleWeight();
        if(ruleWeight == null) return true;//如果规则权重为空，直接返回
        //根据策略ID和规则权重查询策略规则实体
        StrategyRuleEntity strategyRuleEntity = strategyRepository.queryStrategyRuleEntityByStrategyId(strategyId, ruleWeight);

        if(strategyRuleEntity==null) {
            throw new AppException(ResponseCode.STRATEGY_RULE_WEIGHT_IS_NULL.getCode(), ResponseCode.STRATEGY_RULE_WEIGHT_IS_NULL.getInfo());
        }
        //取出切分后的存入redis的key-value奖品集合
        Map<String, List<Integer>> ruleWeightValueMap = strategyRuleEntity.getRuleWeightValue();
        //获取map键值集合
        Set<String> keys = ruleWeightValueMap.keySet();

        for(String key:keys){
            //根据键取值
            List<Integer> ruleWeightValues = ruleWeightValueMap.get(key);
            //深拷贝一个StrategyAwardEntities集合
            List<StrategyAwardEntity> strategyAwardEntitiesClone = new ArrayList<>(strategyAwardEntities);
            //过滤掉奖品集合ruleWeightValues中不存在的元素
            strategyAwardEntitiesClone.removeIf(entity->!ruleWeightValues.contains(entity.getAwardId()));
            //最后进行装配
            assembleLotteryStrategy(String.valueOf(strategyId).concat("_").concat( key),strategyAwardEntitiesClone);
        }


        return true;
    }







    private void assembleLotteryStrategy(String Key,List<StrategyAwardEntity> strategyAward){
        //1.获取最小概率
        BigDecimal MinAwardRate = strategyAward.stream()
                .map(StrategyAwardEntity::getAwardRate)//将对象转成值，规则是getAwardRate（）
                .min(BigDecimal::compareTo)//用compareTo排序，获取最小值 返回值Optional<BigDecimal>  防止空指针
                .orElse(BigDecimal.ZERO);//如果有值，就返回它；如果没有（比如列表为空），返回默认值0
        //2.获取概率总和
        BigDecimal TotalAwardRates = strategyAward.stream()
                .map(StrategyAwardEntity::getAwardRate)
                .reduce(BigDecimal.ZERO, BigDecimal::add);//把流中的所有元素“合并”成一个值,需要两个参数：初始值（identity）,合并操作:BigDecimal::add加法
        //3.用1/概率获取概率的范围
        BigDecimal RateRange = TotalAwardRates.divide(MinAwardRate, 0, RoundingMode.CEILING);//.divide(divisor, scale, roundingMode) 除数 保留小数位数 舍入模式
        //4.生成策略奖品概率查找表「这里指需要在list集合中，存放上对应的奖品占位即可，占位越多等于概率越高」
        ArrayList<Integer> strategyAwardSearchRateTables = new ArrayList<>(RateRange.intValue());
        for(StrategyAwardEntity strategyawardentity:strategyAward){
            //获取奖品ID
            Integer awardId = strategyawardentity.getAwardId();
            BigDecimal awardRate = strategyawardentity.getAwardRate();
            //计算出每个概率值需要存放到查找表的数量，循环填充
            for(int i=0;i<RateRange.multiply(awardRate).setScale(0,RoundingMode.CEILING).intValue();i++){
                strategyAwardSearchRateTables.add(awardId);
            }
        }
        //5.将存储奖品占位的查找表打乱，保证抽取公平。
        Collections.shuffle(strategyAwardSearchRateTables);//原地打乱

        //6.生成Map集合，key值，对应的就是后续概率值，通过概率来获取对应奖品的ID
        LinkedHashMap<Integer, Integer> shuffleStrategyAwardSearchRateTable = new LinkedHashMap<>();
        for(int i=0;i<strategyAwardSearchRateTables.size();i++){
            shuffleStrategyAwardSearchRateTable.put(i, strategyAwardSearchRateTables.get(i));
        }
        //7.将表存放到Redis
        strategyRepository.storeStrategyAwardSearchRateTable(Key,shuffleStrategyAwardSearchRateTable.size(),shuffleStrategyAwardSearchRateTable);

    }

    @Override
    public Integer getRandomAwardId(Long strategyId) {
        //获取概率范围
        int rateRange =strategyRepository.getRateRang(strategyId);
        // 通过生成的随机值，获取概率值奖品查找表的结果
        //SecureRandom().nextInt(rateRange)生成一个安全的、均匀分布的随机整数，范围是 [0, rateRange)（即 0 到 rateRange - 1），用于在抽奖概率查找表中定位奖品
        return strategyRepository.getStrategyAwardAssemble(String.valueOf(strategyId), new SecureRandom().nextInt(rateRange));

    }

    @Override
    public Integer getRandomAwardId(Long strategyId, String ruleWeight) {
        String Key = String.valueOf(strategyId).concat("_").concat( ruleWeight);
        //获取概率范围
        int rateRange =strategyRepository.getRateRang(Key);
        // 通过生成的随机值，获取概率值奖品查找表的结果
        //SecureRandom().nextInt(rateRange)生成一个安全的、均匀分布的随机整数，范围是 [0, rateRange)（即 0 到 rateRange - 1），用于在抽奖概率查找表中定位奖品
        return strategyRepository.getStrategyAwardAssemble(Key, new SecureRandom().nextInt(rateRange));
    }

}
