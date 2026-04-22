package com.youlai.boot.moudle.syn.nsfz.service.an.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.moudle.face.model.request.IssueRequest;
import com.youlai.boot.moudle.syn.nsfz.model.entity.an.AnNsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzTreeService;
import com.youlai.boot.moudle.syn.nsfz.service.an.AnNsfzIssueService;
import com.youlai.boot.moudle.syn.nsfz.transfer.an.AnTransfer;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnNsfzIssueServiceImpl implements AnNsfzIssueService {

    @Resource
    private AnNsfzPersonService anNsfzPersonService;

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
        Page<AnNsfzPerson> page=anNsfzPersonService.jsdIssue(request);
        return AnTransfer.V3(page,issuanceTypeList);
    }
}
