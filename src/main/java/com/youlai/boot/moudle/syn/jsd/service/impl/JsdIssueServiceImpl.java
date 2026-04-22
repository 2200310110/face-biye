package com.youlai.boot.moudle.syn.jsd.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.moudle.face.model.request.IssueRequest;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPerson;
import com.youlai.boot.moudle.syn.jsd.model.transfer.Transfer;
import com.youlai.boot.moudle.syn.jsd.service.JsdIssueService;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JsdIssueServiceImpl implements JsdIssueService {

    @Resource
    private JsdPersonService jsdPersonService;

    @Resource
    private JsdTreeService jsdTreeService;

    @Resource

    private VariableService variableService;

    @Override
    public Object page(IssueRequest request) {
        List<Variable> issuanceTypeList = variableService.findByDataId("personType");
        request.setCodeList(issuanceTypeList.stream().map(Variable::getCode).toList());
        if (StringUtils.isNotBlank(request.getIssueJudgment())){
            issuanceTypeList=issuanceTypeList.stream().filter(variable -> variable.getParamCode2().equals(request.getIssueJudgment())).toList();
            request.setCodeList(issuanceTypeList.stream().map(Variable::getCode).toList());
        }
        if (StringUtils.isNotBlank(request.getNodeId())) {
            String nodeId = request.getNodeId();
            List<String> nodeList =jsdTreeService.findNodeList(nodeId);
            if (nodeList.isEmpty()){
                return new Page<>();
            }
            request.setNodeIdList(nodeList);
        }
        Page<JsdPerson> page=jsdPersonService.jsdIssue(request);
        return Transfer.V3(page,issuanceTypeList);
    }
}
