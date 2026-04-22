package com.youlai.boot.moudle.syn.nsfz.service.xz.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.moudle.face.model.request.IssueRequest;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.service.xz.NsfzIssueService;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzTreeService;
import com.youlai.boot.moudle.syn.nsfz.transfer.xz.Transfer;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NsfzIssueServiceImpl implements NsfzIssueService {

    @Resource
    private NsfzPersonService nsfzPersonService;

    @Resource
    private NsfzTreeService nsfzTreeService;

    @Resource

    private VariableService variableService;

    @Override
    public Object page(IssueRequest request) {
        List<Variable> issuanceTypeList = variableService.findByDataId("personType");
        request.setCodeList(issuanceTypeList.stream().map(Variable::getName).toList());
        if (StringUtils.isNotBlank(request.getIssueJudgment())){
            issuanceTypeList=issuanceTypeList.stream().filter(variable -> variable.getParamCode2().equals(request.getIssueJudgment())).toList();
            request.setCodeList(issuanceTypeList.stream().map(Variable::getName).toList());
        }
        if (StringUtils.isNotBlank(request.getNodeId())) {
            String nodeId = request.getNodeId();
            List<String> nodeList =nsfzTreeService.findNodeList(nodeId);
            if (nodeList.isEmpty()){
                return new Page<>();
            }
            request.setNodeIdList(nodeList);
        }
        Page<NsfzPerson> page=nsfzPersonService.jsdIssue(request);
        return Transfer.V3(page,issuanceTypeList);
    }
}
