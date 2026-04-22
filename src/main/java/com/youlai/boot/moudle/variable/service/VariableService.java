package com.youlai.boot.moudle.variable.service;

import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.model.request.UpdateVariableRequest;
import com.youlai.boot.moudle.variable.model.request.VariableRequest;

import java.util.List;

public interface VariableService {

    Object list(VariableRequest request);

    List<Variable> findByDataId(String issuanceType);

    Object update(UpdateVariableRequest request);
}
