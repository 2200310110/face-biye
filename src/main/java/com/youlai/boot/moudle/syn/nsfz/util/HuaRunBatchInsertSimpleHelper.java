package com.youlai.boot.moudle.syn.nsfz.util;

import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzPersonHistory;
import com.youlai.boot.moudle.syn.nsfz.service.impl.NsfzPersonHistoryService;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

/**
 * 华润数据批量插入助手类（基础版）
 * 实现了基本的多线程批量插入逻辑，但未处理日志TraceId透传，业务逻辑耦合在内部
 */
@Slf4j
@Component
public class HuaRunBatchInsertSimpleHelper {


    @Resource
    private NsfzPersonHistoryService nsfzPersonHistoryService;

    /**
     * 核心线程数
     */
    private static final int CORE_POOL_SIZE = 5;
    /**
     * 最大线程数
     */
    private static final int MAX_POOL_SIZE = 10;
    /**
     * 队列容量
     */
    private static final int QUEUE_CAPACITY = 1000;
    /**
     * 线程空闲存活时间
     */
    private static final long KEEP_ALIVE_TIME = 60L;

    /**
     * 自定义线程池
     * 使用CallerRunsPolicy拒绝策略，防止任务丢失
     */
    private final ExecutorService executorService = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_TIME,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(QUEUE_CAPACITY),
            new ThreadFactory() {
                private int count = 0;
                @Override
                public Thread newThread(Runnable r) {
                    return new Thread(r, "huarun-batch-insert-simple-" + (++count));
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    /**
     * 处理批量插入
     *
     * @param dataList 数据列表
     * @param batchSize 每批次大小
     * @param <T> 数据类型
     * @return 插入结果汇总
     */
    public <T> BatchInsertResult processBatchInsert(List<NsfzPersonHistory> dataList, int batchSize) {
        if (CollectionUtils.isEmpty(dataList)) {
            return new BatchInsertResult(0, 0, Collections.emptyList());
        }

        // 1. 数据切分
        List<List<NsfzPersonHistory>> partitions = partition(dataList, batchSize);
        List<CompletableFuture<BatchInsertResult>> futures = new ArrayList<>();

        // 2. 提交多线程任务
        for (List<NsfzPersonHistory> batch : partitions) {
            CompletableFuture<BatchInsertResult> future = CompletableFuture.supplyAsync(
                    () -> doInsert(batch),
                    executorService
            );
            futures.add(future);
        }

        // 3. 等待所有任务完成
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        try {
            // 设置超时时间，避免无限等待
            allFutures.get(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            log.error("批量插入任务被中断", e);
            Thread.currentThread().interrupt();
            return new BatchInsertResult(0, dataList.size(), Collections.singletonList("Task Interrupted"));
        } catch (ExecutionException | TimeoutException e) {
            log.error("批量插入任务执行异常或超时", e);
            // 继续向下执行，收集已完成的结果
        }

        // 4. 汇总结果
        return collectResults(futures);
    }

    /**
     * 执行具体的插入逻辑
     */
    private <T> BatchInsertResult doInsert(List<NsfzPersonHistory> batch) {
        int success = 0;
        int fail = 0;
        List<String> errors = new ArrayList<>();

        try {
            nsfzPersonHistoryService.saveBatch(batch);
        } catch (Exception e) {
            log.error("本批次插入异常, size: {}", batch.size(), e);
            fail = batch.size();
            errors.add("Batch insert failed: " + e.getMessage());
        }

        return new BatchInsertResult(success, fail, errors);
    }

    /**
     * 汇总多线程执行结果
     */
    private BatchInsertResult collectResults(List<CompletableFuture<BatchInsertResult>> futures) {
        int totalSuccess = 0;
        int totalFail = 0;
        List<String> totalErrors = new ArrayList<>();

        for (CompletableFuture<BatchInsertResult> future : futures) {
            try {
                if (future.isDone() && !future.isCompletedExceptionally()) {
                    BatchInsertResult result = future.get();
                    totalSuccess += result.getSuccessCount();
                    totalFail += result.getFailCount();
                    if (!CollectionUtils.isEmpty(result.getErrorMessages())) {
                        totalErrors.addAll(result.getErrorMessages());
                    }
                } else {
                    // 对于异常或取消的任务，统计为失败
                    totalErrors.add("Task failed or was cancelled unexpectedly");
                }
            } catch (Exception e) {
                log.error("获取子任务结果异常", e);
                totalErrors.add("Get result exception: " + e.getMessage());
            }
        }
        return new BatchInsertResult(totalSuccess, totalFail, totalErrors);
    }

    /**
     * 辅助方法：切分List
     */
    private <T> List<List<T>> partition(List<T> list, int size) {
        if (list == null) return Collections.emptyList();
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            partitions.add(new ArrayList<>(list.subList(i, Math.min(i + size, list.size()))));
        }
        return partitions;
    }

    /**
     * 容器销毁时优雅关闭线程池
     */
    public void destroy() {
        if (!executorService.isShutdown()) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
            }
        }
    }

    /**
     * 批量插入结果封装
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BatchInsertResult {
        /**
         * 成功插入条数
         */
        private int successCount;
        /**
         * 失败条数
         */
        private int failCount;
        /**
         * 错误信息列表
         */
        private List<String> errorMessages;
    }
}
