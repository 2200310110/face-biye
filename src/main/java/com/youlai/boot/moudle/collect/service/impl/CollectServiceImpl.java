package com.youlai.boot.moudle.collect.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.moudle.collect.mapper.CollectMapper;
import com.youlai.boot.moudle.collect.model.CollectResponse;
import com.youlai.boot.moudle.collect.model.CollectType;
import com.youlai.boot.moudle.collect.model.entity.Collect;
import com.youlai.boot.moudle.collect.model.request.CollectListRequest;
import com.youlai.boot.moudle.collect.model.request.DeleteCollectRequest;
import com.youlai.boot.moudle.collect.service.CollectService;
import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.ws.model.BatchVo;
import com.youlai.boot.security.util.SecurityUtils;
import com.youlai.boot.system.service.UserService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CollectServiceImpl implements CollectService {

    @Resource
    private CollectMapper collectMapper;

    @Resource
    private UserService userService;

    @Override
    public Object page(CollectListRequest request) {
        if (StringUtils.isNotBlank(request.getUsername())){
            List<Long> userIdList=userService.getUserList(request.getUsername());
            request.setUserIdList(userIdList);
            if (userIdList.isEmpty()){
                return new Page<>();
            }
        }


        Page<Collect> collectPage = collectMapper.selectPage(new Page<>(request.getPageNum(), request.getPageSize()),
                getQueryWrapper(request)
               );
        final List<Long> collect = collectPage.getRecords().stream().map(Collect::getUserId).collect(Collectors.toList());
        Map<Long, String> userIdList=new HashMap<>();
        if (!collect.isEmpty()){
            userIdList=userService.getUserList(collect);
        }
        return convertToResponsePage(collectPage,userIdList);
    }

    public LambdaQueryWrapper<Collect> getQueryWrapper(CollectListRequest request) {
        return new QueryWrapper<Collect>()
                .lambda()
                .like(StringUtils.isNotBlank(request.getName()), Collect::getName, request.getName())
                .like(StringUtils.isNotBlank(request.getNumber()), Collect::getNumber, request.getNumber())
                .in(request.getUserIdList() != null, Collect::getUserId, request.getUserIdList())
                .like(StringUtils.isNotBlank(request.getCollectType()), Collect::getCollectType, request.getCollectType())
                .like(StringUtils.isNotBlank(request.getType()), Collect::getType, request.getType())
                .like(StringUtils.isNotBlank(request.getIdCard()), Collect::getIdCard, request.getIdCard())
                .like(StringUtils.isNotBlank(request.getStudentId()), Collect::getStudentId, request.getStudentId())
                .between(request.getStartTime() != null && request.getEndTime() != null, Collect::getCreateTime, request.getStartTime(), request.getEndTime())
                .orderByAsc(Collect::getCreateTime);
    }

    /**
     * 将Page<Collect>转换为Page<CollectResponse>
     */
    private Page<CollectResponse> convertToResponsePage(Page<Collect> sourcePage,Map<Long, String> map) {
        Page<CollectResponse> targetPage = new Page<>();
        BeanUtils.copyProperties(sourcePage, targetPage);

        List<CollectResponse> responseList = sourcePage.getRecords().stream()
                .map(collect -> convertToCollectResponse(collect,map))
                .collect(Collectors.toList());

        targetPage.setRecords(responseList);
        return targetPage;
    }

    /**
     * 将Collect实体转换为CollectResponse DTO
     */
    private CollectResponse convertToCollectResponse(Collect collect,Map<Long, String> map) {
        CollectResponse response = new CollectResponse();
        BeanUtils.copyProperties(collect, response);

        // 处理特殊字段转换
        response.setCollectType(CollectType.fromCode(collect.getCollectType()));
        response.setUserName(map.get(collect.getUserId()));
        // 如果需要设置用户名
        if (collect.getUserId() != null) {
            // 这里可以根据需要设置用户名
            // response.setUserName(userName);
        }

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object delete(DeleteCollectRequest request) {
        return collectMapper.deleteBatchIds(request.getIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertCollect(BatchVo batchVo) {
        Collect collect = new Collect();
        BeanUtils.copyProperties(batchVo,collect);
        collect.setCollectType(CollectType.BACKEND_UPLOAD.getCode());
        collect.setId(null);
        collect.setAvatar(batchVo.getUrl());
        collect.setUserId(SecurityUtils.getUserId());
        collectMapper.insert(collect);
    }

    @Override
    public Object insertCollectRecord(Face face,String code) {
        Collect collect = new Collect();
        BeanUtils.copyProperties(face,collect);
        collect.setId(null);
        collect.setCollectType(code);
        collect.setUserId(SecurityUtils.getUserId());
        return collectMapper.insert(collect);
    }

    @Override
    public Object insertCollectRecord(NsfzPerson face, String code) {
        String username= SecurityUtils.getUsername();
        Collect collect = new Collect();
        BeanUtils.copyProperties(face,collect);
        collect.setId(null);
        collect.setCollectType(code);
        collect.setUserId(SecurityUtils.getUserId());
        return collectMapper.insert(collect);
    }

    @Override
    public Object statistics(CollectListRequest request) {
        List<Collect> selectList = collectMapper.selectList(getQueryWrapper(request));

        // 按天分组统计
        Map<String, Map<String, Object>> dailyStatistics = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 按日期分组，过滤掉 createTime 为 null 的记录
        Map<String, List<Collect>> collectByDate = selectList.stream()
                .filter(collect -> collect.getCreateTime() != null)
                .collect(Collectors.groupingBy(collect ->
                        collect.getCreateTime().format(formatter)
                ));

        // 对每一天的数据进行详细统计
        collectByDate.forEach((date, collects) -> {
            Map<String, Object> dayStats = new HashMap<>();
            dayStats.put("total", collects.size());

            // 过滤 collectType 为 null 的记录
            Map<String, Long> collectTypeStats = collects.stream()
                    .filter(c -> c.getCollectType() != null)
                    .collect(Collectors.groupingBy(Collect::getCollectType, Collectors.counting()));
            dayStats.put("collectTypeStats", collectTypeStats);

            // 过滤 type 为 null 的记录
            Map<String, Long> typeStats = collects.stream()
                    .filter(c -> c.getType() != null)
                    .collect(Collectors.groupingBy(Collect::getType, Collectors.counting()));
            dayStats.put("typeStats", typeStats);

            dailyStatistics.put(date, dayStats);
        });

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("totalStats", selectList.size());

        long uniqueCount = selectList.stream()
                .map(Collect::getNumber)
                .filter(Objects::nonNull)
                .distinct()
                .count();
        result.put("size", uniqueCount);
        // 过滤 null 值
        Map<String, Long> collectTypeCount = selectList.stream()
                .filter(c -> c.getCollectType() != null)
                .collect(Collectors.groupingBy(Collect::getCollectType, Collectors.counting()));
        result.put("collectTypeCount", collectTypeCount);

        Map<String, Long> typeCount = selectList.stream()
                .filter(c -> c.getType() != null)
                .collect(Collectors.groupingBy(Collect::getType, Collectors.counting()));
        result.put("typeCount", typeCount);

        result.put("dailyStatistics", dailyStatistics);

        return result;
    }
}
