package com.youlai.boot.moudle.syn.jsd.model.transfer;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.config.IocBeanUtil;
import com.youlai.boot.moudle.syn.jsd.model.PersonType;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPerson;
import com.youlai.boot.moudle.syn.jsd.model.response.IssueResponse;
import com.youlai.boot.moudle.syn.jsd.model.response.PersonSynResponse;
import com.youlai.boot.moudle.syn.jsd.service.impl.JsdTreeService;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class Transfer {

    public static Object V2(Page<JsdPerson> jsdPersonPage) {
        Page<PersonSynResponse> transferV1Page = new Page<>();
        BeanUtils.copyProperties(jsdPersonPage, transferV1Page);
        Map<String, String> organizationPaths = IocBeanUtil.getBean(JsdTreeService.class).getOrganizationPaths(jsdPersonPage.getRecords().stream().map(JsdPerson::getNodeId).toList());
        transferV1Page.setRecords(jsdPersonPage.getRecords().stream().map(jsdPerson -> {
            PersonSynResponse personSynResponse = new PersonSynResponse();
            personSynResponse.setName(jsdPerson.getName());
            personSynResponse.setNumber(jsdPerson.getNumber());
            personSynResponse.setSex(jsdPerson.getSex());
            personSynResponse.setId(jsdPerson.getId());
            personSynResponse.setPersonType(PersonType.fromDescription(jsdPerson.getPersonType()));
            personSynResponse.setCardNumber(jsdPerson.getCardNumber());
            personSynResponse.setIdCard(jsdPerson.getIdCard());
            personSynResponse.setMobile(jsdPerson.getMobile());
            personSynResponse.setUpdateTime(jsdPerson.getUpdateTime());
            personSynResponse.setPersonState(jsdPerson.getIsDeleted() == 1 ? "离校" : "在校");
            personSynResponse.setNodeName(organizationPaths.get(jsdPerson.getNodeId()));
            return personSynResponse;
        }).toList());
        return transferV1Page;
    }

    public static Object V3(Page<JsdPerson> page, List<Variable> issuanceTypeList) {
        final Map<String, List<Variable>> collect = issuanceTypeList.stream()
                .collect(Collectors.groupingBy(Variable::getCode));

        Page<IssueResponse> issueResponsePage = new Page<>();
        BeanUtils.copyProperties(page, issueResponsePage);

        issueResponsePage.setRecords(page.getRecords().stream().map(jsdPerson -> {
            IssueResponse issueResponse = new IssueResponse();
            issueResponse.setName(jsdPerson.getName());
            issueResponse.setNumber(jsdPerson.getNumber());
            issueResponse.setId(jsdPerson.getId());

            // 安全获取下发判断
            String issueJudgment = getIssueJudgment(collect, jsdPerson.getPersonType());
            issueResponse.setIssueJudgment(issueJudgment);

            issueResponse.setType(PersonType.fromDescription(jsdPerson.getPersonType()));
            issueResponse.setAvatar(jsdPerson.getAvatar());

            // 安全的状态判断
            String issuePersonStatus = StringUtils.isNotBlank(jsdPerson.getUuid()) ? "已下发" : "未下发";
            issueResponse.setIssuePerson(issuePersonStatus);

            String issueFaceStatus = StringUtils.isNotBlank(jsdPerson.getPangGuAvatar()) ? "已下发" : "未下发";
            issueResponse.setIssueFace(issueFaceStatus);

            return issueResponse;
        }).toList());

        return issueResponsePage;
    }

    private static String getIssueJudgment(Map<String, List<Variable>> collect, String personType) {
        List<Variable> variables = collect.get(personType);
        if (variables == null || variables.isEmpty()) {
            return "不下发";
        }

        Variable firstVariable = variables.get(0);
        return "1".equals(firstVariable.getParamCode2())?  "下发":"不下发" ;
    }

}
