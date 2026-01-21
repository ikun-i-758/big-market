package cn.bigproject.test.infrastructure.persistent;

import cn.bigproject.infrastructure.persistent.dao.IAwardDao;
import cn.bigproject.infrastructure.persistent.po.Award;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RunWith(SpringRunner.class) /*使用 Spring 的测试运行器 来执行测试*/
@SpringBootTest
public class AwardTest {
    @Resource
    private IAwardDao awardDao;

    @Test
    public void test_Award(){
        List<Award> awards = awardDao.QueryAwardList();
        log.info("查询奖品列表：{}", awards);
    }
}
