package com.youlai.boot.moudle.syn.jsd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.syn.jsd.mapper.JsdPersonHistoryMapper;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPerson;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPersonHistory;
import com.youlai.boot.moudle.syn.jsd.util.HistoryUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class JsdPersonHistoryService extends ServiceImpl<JsdPersonHistoryMapper, JsdPersonHistory> {

    @Autowired
    private JsdPersonHistoryMapper historyMapper;

    /**
     * 记录字段变更
     */
    @Transactional(rollbackFor = Exception.class)
    public void recordChange(JsdPerson oldPerson, JsdPerson newPerson, String operator) {
        List<JsdPersonHistory> changes = compareAndRecord(oldPerson, newPerson, operator);
        if (!changes.isEmpty()) {
            saveBatch(changes);
        }
    }

    public List<JsdPersonHistory> recordChangeList(JsdPerson oldPerson, JsdPerson newPerson, String operator) {
        return compareAndRecord(oldPerson, newPerson, operator);
    }

    /**
     * 获取指定人员的变更记录
     */
    public List<JsdPersonHistory> getChangeHistory(Long personId) {
        LambdaQueryWrapper<JsdPersonHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JsdPersonHistory::getJsdPersonId, personId)
                .orderByDesc(JsdPersonHistory::getCreateTime);
        List<JsdPersonHistory> jsdPersonHistories = historyMapper.selectList(wrapper);
        for (JsdPersonHistory jsdPersonHistory : jsdPersonHistories) {
            jsdPersonHistory.setFieldName(HistoryUtil.getFieldDescription(jsdPersonHistory.getFieldName()));
        }
        return jsdPersonHistories;
    }

    private List<JsdPersonHistory> compareAndRecord(JsdPerson oldPerson, JsdPerson newPerson, String operator) {
        List<JsdPersonHistory> changes = new ArrayList<>();
        Date now = new Date();

        if (oldPerson == null) {
            recordFieldChange(changes, newPerson.getId(), "name", null, newPerson.getName(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "number", null, newPerson.getNumber(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "personType", null, newPerson.getPersonType(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "sex", null, newPerson.getSex(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "idCard", null, newPerson.getIdCard(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "mobile", null, newPerson.getMobile(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "cardNumber", null, newPerson.getCardNumber(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "address", null, newPerson.getAddress(), "INSERT", operator, now);
            recordFieldChange(changes, newPerson.getId(), "nodeId", null, newPerson.getNodeId(), "INSERT", operator, now);
        } else { // 更新
            recordIfChanged(changes, oldPerson.getId(), "name", oldPerson.getName(), newPerson.getName(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "number", oldPerson.getNumber(), newPerson.getNumber(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "personType", oldPerson.getPersonType(), newPerson.getPersonType(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "sex", oldPerson.getSex(), newPerson.getSex(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "idCard", oldPerson.getIdCard(), newPerson.getIdCard(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "mobile", oldPerson.getMobile(), newPerson.getMobile(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "cardNumber", oldPerson.getCardNumber(), newPerson.getCardNumber(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "address", oldPerson.getAddress(), newPerson.getAddress(), operator, now);
            recordIfChanged(changes, oldPerson.getId(), "nodeId", oldPerson.getNodeId(), newPerson.getNodeId(), operator, now);
        }

        return changes;
    }

    private void recordIfChanged(List<JsdPersonHistory> changes, Long personId, String fieldName,
                                 String oldValue, String newValue, String operator, Date now) {
        if (!Objects.equals(oldValue, newValue)) {
            recordFieldChange(changes, personId, fieldName, oldValue, newValue, "UPDATE", operator, now);
        }
    }

    private void recordFieldChange(List<JsdPersonHistory> changes, Long personId, String fieldName,
                                   String oldValue, String newValue, String changeType, String operator, Date now) {
        JsdPersonHistory history = new JsdPersonHistory();
        history.setJsdPersonId(personId);
        history.setFieldName(fieldName);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setChangeType(changeType);
        history.setOperator(operator);
        history.setChangeTime(now);
        changes.add(history);
    }

    /**
     * 查询指定人员ID列表中每人的最新一条变更记录
     */
    public List<JsdPersonHistory> getLatestHistoryByPersonIds(List<Long> personIds) {
        if (personIds == null || personIds.isEmpty()) {
            return new ArrayList<>();
        }

        return historyMapper.getLatestHistoryByPersonIds(personIds);
    }

}

