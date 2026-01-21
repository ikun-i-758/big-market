package cn.bigproject.infrastructure.persistent.dao;

import cn.bigproject.infrastructure.persistent.po.Award;
import cn.bigproject.infrastructure.persistent.po.StrategyRule;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/*抽奖策略 Dao*/
@Mapper
public interface IStrategyRuleDao {
    List<Award> QueryStrategyRuleList();

    StrategyRule queryStrategyRule(StrategyRule strategyRuleReq);

    String queryStrategyRuleValue(StrategyRule strategyRule);
}
