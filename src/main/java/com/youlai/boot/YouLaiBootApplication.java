package com.youlai.boot;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.youlai.boot.config.IocBeanUtil;
import com.youlai.boot.moudle.syn.nsfz.mapper.xz.NsfzPersonMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;


/**
 * 应用启动类
 *
 * @author Ray.Hao
 * @since 0.0.1
 */
@SpringBootApplication
@Slf4j
public class YouLaiBootApplication implements ApplicationRunner {

    public static void main(String[] args) {
        SpringApplication.run(YouLaiBootApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
//        IocBeanUtil.getBean(NsfzApi.class).test();
//        List<String> personType = IocBeanUtil.getBean(VariableService.class).findByDataId("personType")
//                .stream().filter(item -> "1".equals(item.getParamCode2()))
//                .map(Variable::getName).toList();
//        List<String> issueType = IocBeanUtil.getBean(VariableService.class).findByDataId("issueType1")
//                .stream().filter(item -> "1".equals(item.getParamCode2()))
//                .map(Variable::getCode).toList();
//
//        // 查询数据库中现有的所有数据
//        List<NsfzPerson> existingList = IocBeanUtil.getBean(NsfzPersonMapper.class).selectList(new QueryWrapper<NsfzPerson>()
//                .lambda()
//                .in(NsfzPerson::getPersonType, personType)
//                .in(NsfzPerson::getIsDeleted, issueType)
//        );
    }
}
