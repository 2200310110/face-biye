package com.youlai.boot.moudle.syn.jsd.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.syn.jsd.api.JsdApiSynService;
import com.youlai.boot.moudle.syn.jsd.model.request.DetailRequest;
import com.youlai.boot.moudle.syn.jsd.model.request.JsdSynRequest;
import com.youlai.boot.moudle.syn.jsd.model.request.PersonSynRequest;
import com.youlai.boot.moudle.syn.jsd.model.request.SynRecordDetailRequest;
import com.youlai.boot.moudle.syn.jsd.service.impl.JsdPersonHistoryService;
import com.youlai.boot.moudle.syn.jsd.service.impl.JsdPersonService;
import com.youlai.boot.moudle.syn.jsd.service.impl.JsdTreeService;
import com.youlai.boot.security.util.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;


@Slf4j
@Tag(name = "江师大模块管理")
@RestController
@RequestMapping("/api/v1/jsd")
public class JsdV1Controller {

    @Resource
    private JsdPersonService jsdPersonService;

    @Resource
    private JsdPersonHistoryService jsdPersonHistoryService;

    @Resource
    private JsdTreeService jsdTreeService;

    @Resource
    private JsdApiSynService jsdApiSynService;

    @Resource
    private Redisson redisson;


    /**
     * 人员同步
     * @param request
     * @return
     */
    @PostMapping("/personSyn")
    public Result<Object> personSyn(@RequestBody PersonSynRequest request) {
        return Result.success(jsdPersonService.personSyn(request));
    }

    @PostMapping("/detail")
    public Result<Object> detail(@RequestBody DetailRequest request) {
        return Result.success(jsdPersonService.detail(request));
    }

    @PostMapping("/syn")
    public Result<Object> syn(@RequestBody JsdSynRequest request) throws IOException {
        String username = SecurityUtils.getUsername();
        RLock lock = redisson.getLock("jsd:syn_person");
        try {
            // 设置锁超时时间为30秒，防止死锁
            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                if (request.getIsAll()) {
                    CompletableFuture.runAsync(() -> {
                        try {

                            jsdApiSynService.synPerson(username);
                        } catch (IOException e) {
                            log.error("异步同步人员信息失败", e);
                        } finally {
                            if (lock.isHeldByCurrentThread()) {
                                lock.unlock();
                            }
                        }
                    });
                }
            } else {
                return Result.failed("正在同步，请勿点击");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.failed("操作被中断");
        }
        return Result.success();
    }


    @PostMapping("/synRecord")
    public Result<Object> synRecord(@RequestBody PersonSynRequest request) {
        return Result.success(jsdPersonService.synRecord(request));
    }

    @PostMapping("/tree")
    public Result<Object> tree() {
        return Result.success(jsdTreeService.tree());
    }

    @PostMapping("/synRecordDetail")
    public Result<Object> synRecordDetail(@RequestBody SynRecordDetailRequest request) {
        if (request == null) {
            return Result.failed("请求参数不能为空");
        }
        if (request.getPersonId() == null) {
            return Result.failed("人员ID不能为空");
        }
        return Result.success(jsdPersonHistoryService.getChangeHistory(request.getPersonId()));
    }
}
