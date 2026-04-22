package com.youlai.boot.moudle.pangu.model.request.person;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PersonBatchAddRequest {

    private List<PersonRequest> personList;
}
