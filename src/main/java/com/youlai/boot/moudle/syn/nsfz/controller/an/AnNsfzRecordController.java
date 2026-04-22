package com.youlai.boot.moudle.syn.nsfz.controller.an;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.face.model.request.RecordRequest;
import com.youlai.boot.moudle.face.model.response.StatisticsResponse;
import com.youlai.boot.moudle.syn.nsfz.service.an.AnNsfzRecordService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "下发记录")
@RestController
@RequestMapping("/api/v1/an/nsfz/record")
public class AnNsfzRecordController {

    @Resource
    private AnNsfzRecordService anNsfzRecordService;

    @PostMapping("/list")
    public Result<Object> list(@RequestBody RecordRequest request) {
        return Result.success(anNsfzRecordService.page(request));
    }

    @PostMapping("/statistics")
    public Result<Object> statistics() {
        Map<Integer, StatisticsResponse> map = new HashMap<>();
        Map<String, Map<Integer, Integer>> statistics = anNsfzRecordService.statisticsByBoth();

        // 安全获取嵌套Map值的辅助方法
        Long value1_2 = getNestedValue(statistics, "1", 2);
        Long value1_1 = getNestedValue(statistics, "1", 1);
        Long value2_2 = getNestedValue(statistics, "2", 2);
        Long value3_2 = getNestedValue(statistics, "3", 2);
        Long value2_1 = getNestedValue(statistics, "2", 1);
        Long value3_1 = getNestedValue(statistics, "3", 1);

        map.put(1, new StatisticsResponse(value1_2 != null ? value1_2 : 0L, "下发人次"));
        map.put(3, new StatisticsResponse(value1_1 != null ? value1_1 : 0L, "下发脸次"));
        map.put(5, new StatisticsResponse(value1_2 != null ? value1_2 : 0L, "新增人次"));
        map.put(7, new StatisticsResponse(value2_2 != null ? value2_2 : 0L, "删除人次"));
        map.put(9, new StatisticsResponse(value3_2 != null ? value3_2 : 0L, "更新人次"));
        map.put(11, new StatisticsResponse(value1_1 != null ? value1_1 : 0L, "新增脸次"));
        map.put(13, new StatisticsResponse(value2_1 != null ? value2_1 : 0L, "删除脸次"));
        map.put(15, new StatisticsResponse(value3_1 != null ? value3_1 : 0L, "更新脸次"));

        return Result.success(map);
    }

    private Long getNestedValue(Map<String, Map<Integer, Integer>> outerMap, String key1, Integer key2) {
        if (outerMap == null) {
            return null;
        }
        Map<Integer, Integer> innerMap = outerMap.get(key1);
        if (innerMap == null) {
            return null;
        }
        Integer value = innerMap.get(key2);
        return value != null ? value.longValue() : null;
    }

}
