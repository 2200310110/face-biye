package com.youlai.boot.moudle.syn.nsfz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.syn.jsd.util.HistoryUtil;
import com.youlai.boot.moudle.syn.nsfz.mapper.NsfzPersonHistoryMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzPersonHistory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class NsfzPersonHistoryService extends ServiceImpl<NsfzPersonHistoryMapper, NsfzPersonHistory> {

    @Autowired
    private NsfzPersonHistoryMapper historyMapper;

    /**
     * 记录字段变更
     */
    @Transactional(rollbackFor = Exception.class)
    public void recordChange(NsfzPerson oldPerson, NsfzPerson newPerson, String operator) {
        List<NsfzPersonHistory> changes = compareAndRecord(oldPerson, newPerson, operator);
        if (!changes.isEmpty()) {
            saveBatch(changes);
        }
    }

    public List<NsfzPersonHistory> recordChangeV1(NsfzPerson oldPerson, NsfzPerson newPerson, String operator) {
        return compareAndRecord(oldPerson, newPerson, operator);
    }

    public List<NsfzPersonHistory> recordChangeList(NsfzPerson oldPerson, NsfzPerson newPerson, String operator) {
        return compareAndRecord(oldPerson, newPerson, operator);
    }

    /**
     * 获取指定人员的变更记录
     */
    public List<NsfzPersonHistory> getChangeHistory(Long personId) {
        LambdaQueryWrapper<NsfzPersonHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NsfzPersonHistory::getNsfzPersonId, personId)
                .orderByDesc(NsfzPersonHistory::getCreateTime);
        List<NsfzPersonHistory> jsdPersonHistories = historyMapper.selectList(wrapper);
        for (NsfzPersonHistory jsdPersonHistory : jsdPersonHistories) {
            jsdPersonHistory.setFieldName(HistoryUtil.getFieldDescription(jsdPersonHistory.getFieldName()));
        }
        return jsdPersonHistories;
    }

    private List<NsfzPersonHistory> compareAndRecord(NsfzPerson oldPerson, NsfzPerson newPerson, String operator) {
        List<NsfzPersonHistory> changes = new ArrayList<>();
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

    private void recordIfChanged(List<NsfzPersonHistory> changes, Long personId, String fieldName,
                                 String oldValue, String newValue, String operator, Date now) {
        if (!Objects.equals(oldValue, newValue)) {
            recordFieldChange(changes, personId, fieldName, oldValue, newValue, "UPDATE", operator, now);
        }
    }

    private void recordFieldChange(List<NsfzPersonHistory> changes, Long personId, String fieldName,
                                   String oldValue, String newValue, String changeType, String operator, Date now) {
        NsfzPersonHistory history = new NsfzPersonHistory();
        history.setNsfzPersonId(personId);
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
    public List<NsfzPersonHistory> getLatestHistoryByPersonIds(List<Long> personIds) {
        if (personIds == null || personIds.isEmpty()) {
            return new ArrayList<>();
        }

        return historyMapper.getLatestHistoryByPersonIds(personIds);
    }

}

