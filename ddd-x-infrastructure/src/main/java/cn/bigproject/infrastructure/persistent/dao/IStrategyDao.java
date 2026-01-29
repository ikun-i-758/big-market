package cn.bigproject.infrastructure.persistent.dao;

import cn.bigproject.infrastructure.persistent.po.Award;
import cn.bigproject.infrastructure.persistent.po.Strategy;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/*抽奖策略 Dao*/
@Mapper
public interface IStrategyDao {
    List<Award> QueryStrategyList();

    Strategy queryStrategyByStrategyId(Long strategyId);
}
