package cn.bigproject.infrastructure.persistent.dao;

import cn.bigproject.infrastructure.persistent.po.Award;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/*奖品 Dao*/
@Mapper
public interface IAwardDao {
    List<Award> QueryAwardList();
}
