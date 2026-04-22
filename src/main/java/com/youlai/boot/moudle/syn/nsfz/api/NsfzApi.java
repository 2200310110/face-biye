package com.youlai.boot.moudle.syn.nsfz.api;

import com.alibaba.fastjson.JSON;
import com.youlai.boot.moudle.syn.nsfz.api.param.*;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.model.model.NsfzTreeDto;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzPhotoService;
import com.youlai.boot.moudle.syn.nsfz.service.NsfzTreeService;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2026/2/17 23:56
 */
@Component
public class NsfzApi {

    @Resource
    ShieldSyncApp shieldSyncApp;

    @Resource
    NsfzTreeService nsfzTreeService;

    @Resource
    private NsfzPersonService nsfzPersonService;

    @Resource
    private NsfzPhotoService nsfzPhotoService;


    protected List<FlyStudent> listOrgTeacherInSchool() {
        List<FlyStudent> flyClassList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Page page = new Page();
            page.setPageIndex(i + 1);
            //获取行政班级
            FlyListResp<FlyStudent> objectFlyListResp = shieldSyncApp.parseObjectArray(shieldSyncApp.listOrgTeacherInSchool(ShieldSyncApp.FLAY_ID, JSON.toJSONString(page)), FlyStudent.class);
            List<FlyStudent> data = objectFlyListResp.getData();
            if (data != null && !data.isEmpty()) {
                flyClassList.addAll(data);
                continue;
            }
            break;
        }
        return flyClassList;
    }

    protected List<FlyStudent> getStudent(String classId) {
        List<FlyStudent> flyClassList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Page page = new Page();
            page.setPageIndex(i + 1);
            FlyListResp<FlyStudent> flyStudentFlyListResp = shieldSyncApp.parseObjectArray(shieldSyncApp.listOrgStudentInOrgClass(classId, JSON.toJSONString(page)), FlyStudent.class);
            List<FlyStudent> data = flyStudentFlyListResp.getData();
            if (data != null && !data.isEmpty()) {
                flyClassList.addAll(data);
            } else {
                break;
            }
        }
        return flyClassList;
    }

    protected List<FlyDept> getDepartmentLevelOneInSchool() {
        List<FlyDept> flyClassList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Page page = new Page();
            page.setPageIndex(i + 1);
            //获取行政班级
            FlyListResp<FlyDept> objectFlyListResp = shieldSyncApp.parseObjectArray(shieldSyncApp.listDepartmentLevelOneInSchool(ShieldSyncApp.FLAY_ID, JSON.toJSONString(page)), FlyDept.class);
            List<FlyDept> data = objectFlyListResp.getData();
            if (data != null && data.size() > 0) {
                flyClassList.addAll(data);
                continue;
            }
            break;
        }
        return flyClassList;
    }

    public void test(String username) throws IOException {
        List<NsfzTreeDto> list = nsfzTreeService.list().stream().map(nsfzTree ->
                new NsfzTreeDto(nsfzTree.getUid(), nsfzTree.getIssue1(), nsfzTree.getIssue2(), nsfzTree.getIssue3())).toList();
        Map<String,NsfzTreeDto> map=list.stream().collect(Collectors.toMap(NsfzTreeDto::getUid, nsfzTreeDto -> nsfzTreeDto));
        nsfzTreeService.init(map);
        List<FlyDept> flyDeptList = getDepartmentLevelOneInSchool();
        flyDeptList.forEach(flyDept -> {
            //根据顶级部门获取下级部门
            FlyResp<FlyDept> objectFlyListResp = shieldSyncApp.parseObject(shieldSyncApp.getChildDepartmentTreeByParent(flyDept.getId()), FlyDept.class);
            //获取本部门
            FlyDept flyTop = objectFlyListResp.getData();
            //获取本部门下一个层级部门
            Long initedV2 = nsfzTreeService.initV2(flyDept,map);
            List<FlyDept> subDepartments = flyTop.getSubDepartments();
            nsfzTreeService.initV1(subDepartments,initedV2,flyDept.getId(),map);
        });
        List<NsfzPerson> nsfzPeople=nsfzPersonService.all();
        List<FlyStudent> teachers = listOrgTeacherInSchool();
        nsfzPersonService.initV2(teachers, nsfzPeople,username);

        String[] grades = new String[]{"10", "11", "12"};
        Map<String, String> gradeMapping = new HashMap<>();
        gradeMapping.put("10", "111-1");
        gradeMapping.put("11", "111-2");
        gradeMapping.put("12", "111-3");

        ExecutorService executorService = Executors.newFixedThreadPool(grades.length);
        try {
            // 使用CompletableFuture并行处理每个年级
            List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (String grade : grades) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    processGradeData(grade, gradeMapping.get(grade), nsfzPeople,username,map);
                }, executorService);
                futures.add(future);
            }
            // 等待所有任务完成
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } finally {
            // 关闭线程池
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        nsfzPhotoService.synPhotoToPersonList();
    }

    private void processGradeData(String grade, String codeCode, List<NsfzPerson> nsfzPeople,String username,Map<String,NsfzTreeDto> map) {
        List<FlyClass> flyClassList = getFlyClass("05", grade);
        for (FlyClass flyClass : flyClassList) {
            String string = nsfzTreeService.initV4(flyClass, codeCode,map);
            final List<FlyStudent> studentList = getStudent(flyClass.getId());
            nsfzPersonService.initV1(studentList, string, nsfzPeople,username);
        }
    }

    protected List<FlyClass> getFlyClass(String phaseCode, String gradeCode) {
        List<FlyClass> flyClassList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Page page = new Page();
            page.setPageIndex(i + 1);
            //获取行政班级
            FlyListResp<FlyClass> flyClassFlyListResp = shieldSyncApp.parseObjectArray(shieldSyncApp.listOrgClassByPhaseGradeInSchool(ShieldSyncApp.FLAY_ID, phaseCode, gradeCode, JSON.toJSONString(page)), FlyClass.class);
            List<FlyClass> data = flyClassFlyListResp.getData();
            if (data != null && !data.isEmpty()) {
                flyClassList.addAll(data);
                continue;
            }
            break;
        }
        return flyClassList;
    }

    public List<FlyDept> listDepartmentByUserId(String userId) {
        List<FlyDept> flyClassList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Page page = new Page();
            page.setPageIndex(i + 1);
            //获取行政班级
            FlyListResp<FlyDept> objectFlyListResp = shieldSyncApp.parseObjectArray(shieldSyncApp.listDepartmentByUserId(userId, JSON.toJSONString(page)), FlyDept.class);
            List<FlyDept> data = objectFlyListResp.getData();
            if (data != null && data.size() > 0) {
                flyClassList.addAll(data);
                continue;
            }
            break;
        }
        return flyClassList;
    }
}
