package cn.bigproject.infrastructure.persistent.dao;

import cn.bigproject.infrastructure.persistent.po.Award;
import cn.bigproject.infrastructure.persistent.po.StrategyAward;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/*抽奖策略奖品明细配置 Dao*/
@Mapper
public interface IStrategyAwardDao {
   // List<Award> QueryStrategyAwardList();

    List<StrategyAward> QueryStrategyAwardByStrategyId(Long strategyId);
}
