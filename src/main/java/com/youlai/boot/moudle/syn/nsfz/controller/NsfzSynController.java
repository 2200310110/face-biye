package com.youlai.boot.moudle.syn.nsfz.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.moudle.syn.jsd.model.request.DetailRequest;
import com.youlai.boot.moudle.syn.jsd.model.request.PersonSynRequest;
import com.youlai.boot.moudle.syn.jsd.model.request.SynRecordDetailRequest;
import com.youlai.boot.moudle.syn.nsfz.api.NsfzApi;
import com.youlai.boot.moudle.syn.nsfz.model.model.LeaveBo;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzTreeService;
import com.youlai.boot.moudle.syn.nsfz.service.impl.NsfzPersonHistoryService;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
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
@Tag(name = "南师附中人员同步讯飞")
@RestController
@RequestMapping("/api/v1/iflytek")
public class NsfzSynController {

    @Resource
    private NsfzPersonService nsfzPersonService;

    @Resource
    private NsfzPersonHistoryService nsfzPersonHistoryService;

    @Resource
    private NsfzTreeService nsfzTreeService;

    @Resource
    private NsfzApi nsfzApi;

    @Resource
    private Redisson redisson;


    /**
     * 人员同步
     * @param request
     * @return
     */
    @PostMapping("/syncRecord/page")
    public Result<Object> personSyn(@RequestBody PersonSynRequest request) {
        return Result.success(nsfzPersonService.personSyn(request));
    }

    @PostMapping("/abnormal/page")
    public Result<Object> abnormal(@RequestBody PersonSynRequest request) {
        return Result.success(nsfzPersonService.abnormal(request));
    }

    /**
     * 离校
     * @param request
     * @return
     */
    @PostMapping("/leave")
    public Result<Object> leave(@RequestBody LeaveBo request) {
        return Result.success(nsfzPersonService.leave(request));
    }

    /**
     * 同步记录
     * @param request
     * @return
     */
    @PostMapping("/synRecord")
    public Result<Object> synRecord(@RequestBody PersonSynRequest request) {
        return Result.success(nsfzPersonService.synRecord(request));
    }

    @PostMapping("/detail")
    public Result<Object> detail(@RequestBody DetailRequest request) {
        return Result.success(nsfzPersonService.detail(request));
    }

    @PostMapping("/syn")
    public Result<Object> syn() throws IOException {
        RLock lock = redisson.getLock("nsfz:syn_person3");
        String username= SecurityUtils.getUsername();
        try {
            // 设置锁超时时间为30秒，防止死锁
            if (lock.tryLock(10, 60, TimeUnit.SECONDS)) {
                CompletableFuture.runAsync(() -> {
                    try {
                        nsfzApi.test(username);
                    } catch (Exception e) {
                        log.error("异步同步人员信息失败", e);
                    } finally {
                        if (lock.isHeldByCurrentThread()) {
                            lock.unlock();
                        }
                        log.info("同步人员信息结束");
                    }
                });
            } else {
                return Result.failed("正在同步，请勿点击");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.failed("操作被中断");
        }
        return Result.success("正在同步，请稍等");
    }

    @PostMapping("/tree")
    public Result<Object> tree() {
        return Result.success(nsfzTreeService.tree());
    }

    @PostMapping("/synRecordDetail")
    public Result<Object> synRecordDetail(@RequestBody SynRecordDetailRequest request) {
        if (request == null) {
            return Result.failed("请求参数不能为空");
        }
        if (request.getPersonId() == null) {
            return Result.failed("人员ID不能为空");
        }
        return Result.success(nsfzPersonHistoryService.getChangeHistory(request.getPersonId()));
    }
}
