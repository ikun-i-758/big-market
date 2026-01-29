package cn.bigproject.domain.Strategy.repository;

import cn.bigproject.domain.Strategy.model.entity.StrategyAwardEntity;
import cn.bigproject.domain.Strategy.model.entity.StrategyEntity;
import cn.bigproject.domain.Strategy.model.entity.StrategyRuleEntity;

import java.util.List;
import java.util.Map;

/*策略仓储实现*/
public interface IStrategyRepository {
    List<StrategyAwardEntity> queryStrategyAwardList(Long strategyId);

    void storeStrategyAwardSearchRateTable(String Key, Integer rateRange, Map<Integer, Integer> shuffleStrategyAwardSearchRateTable);

    int getRateRang(Long strategyId);

    int getRateRang(String key);

    Integer getStrategyAwardAssemble(String key, int rateKey);

    StrategyEntity queryStrategyEntityByStrategyId(Long strategyId);

    StrategyRuleEntity queryStrategyRuleEntityByStrategyId(Long strategyId, String ruleModel);

    String queryStrategyRuleValue(Long strategyId, Integer awardId, String ruleModel);
}
