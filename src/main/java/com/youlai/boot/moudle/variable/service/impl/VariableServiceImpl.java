package com.youlai.boot.moudle.variable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.youlai.boot.moudle.variable.mapper.VariableMapper;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.model.request.UpdateVariableRequest;
import com.youlai.boot.moudle.variable.model.request.VariableRequest;
import com.youlai.boot.moudle.variable.service.VariableService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VariableServiceImpl implements VariableService {

    @Resource
    private VariableMapper variableMapper;

    @Override
    public Object list(VariableRequest request) {
        return variableMapper.selectList(new QueryWrapper<Variable>()
                .lambda()
                .eq(StringUtils.isNotBlank(request.getDateId()),Variable::getDateId, request.getDateId()));
    }

    @Override
    public List<Variable> findByDataId(String issuanceType) {
        return variableMapper.selectList(new QueryWrapper<Variable>()
                .lambda()
                .eq(Variable::getDateId, issuanceType));
    }

    @Override
    public Object update(UpdateVariableRequest request) {

        Variable variable = variableMapper.selectById(request.getId());
        if (variable.getDateId().equals("personType") || variable.getDateId().equals("issueType1")){
            String[] split = variable.getParamCode3().split("\\|");
            return variableMapper.update(new UpdateWrapper<Variable>()
                    .lambda()
                    .set(Variable::getParamCode1, split[Integer.parseInt(request.getParamCode2())])
                    .set(Variable::getParamCode2, request.getParamCode2())
                    .eq(Variable::getId, request.getId()));
        }
        return variableMapper.update(new UpdateWrapper<Variable>()
                .lambda()
                .set(Variable::getParamCode1, request.getParamCode1())
                .set(Variable::getParamCode2, request.getParamCode2())
                .set(Variable::getParamCode3, request.getParamCode3())
                .eq(Variable::getId, request.getId()));
    }


}
