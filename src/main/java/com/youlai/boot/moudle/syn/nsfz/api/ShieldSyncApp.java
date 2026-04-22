package com.youlai.boot.moudle.syn.nsfz.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.iflytek.fsp.shield.java.sdk.constant.HttpConstant;
import com.iflytek.fsp.shield.java.sdk.constant.SdkConstant;
import com.iflytek.fsp.shield.java.sdk.enums.Method;
import com.iflytek.fsp.shield.java.sdk.enums.ParamPosition;
import com.iflytek.fsp.shield.java.sdk.http.ApiClient;
import com.iflytek.fsp.shield.java.sdk.http.BaseApp;
import com.iflytek.fsp.shield.java.sdk.model.ApiRequest;
import com.iflytek.fsp.shield.java.sdk.model.ApiResponse;
import com.iflytek.fsp.shield.java.sdk.model.ApiSignStrategy;
import com.iflytek.fsp.shield.java.sdk.model.ResultInfo;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyListResp;
import com.youlai.boot.moudle.syn.nsfz.api.param.FlyResp;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ShieldSyncApp extends BaseApp {
    public static final String FLAY_ID="9c5e8fc2cc6e5a19abaa83bcece1b713572a810aefc579d225bfdc0d6a0fbfdcf4c900d52bf6aba717328d1d25b73a3f65aed0e59f239291";


    public ShieldSyncApp() {
        this.apiClient = new ApiClient();
        this.apiClient.init();
        this.appId = "dc72942d3e7f43be83bb2aeebd2572a2";
        this.appSecret = "e349403eceb4fcdfbb53c9e3cb3428e0";
        this.host = "open.edu.nsfz.net";
        this.httpPort = 80;
        this.httpsPort = 443;
        this.stage = "RELEASE";
        this.equipmentNo = "XXX";
        this.signStrategyUrl = "/getSignStrategy";
        this.tokenUrl = "/getTokenUrl";
        this.publicKey = "305C300D06092A864886F70D0101010500034B003048024100BB25128F563A8A45C282DA91B89599749624DADEEDBAB8802DA374A0700C034E295C8A0B9C7BD3E4CC407ADF23C815A13F1CB57AD1BC8D3F9BE2A49C066C27310203010001";
        this.icloudlockEnabled = false;//关闭云锁验证
    }

    public ShieldSyncApp(String appId,String appSecret,String publicKey,String schoolId) {
        this.apiClient = new ApiClient();
        this.apiClient.init();
        this.appId = appId;
        this.appSecret = appSecret;
        this.host = "open.edu.nsfz.net";
        this.httpPort = 80;
        this.httpsPort = 443;
        this.stage = "RELEASE";
        this.equipmentNo = "XXX";
        this.signStrategyUrl = "/getSignStrategy";
        this.tokenUrl = "/getTokenUrl";
        this.publicKey = publicKey;
        this.icloudlockEnabled = false;//关闭云锁验证
        //  FLAY_ID=schoolId;
    }

    @Override
    public String getAppSecret() {
        return appSecret;
    }

    @Override
    public String getAppId() {
        return appId;
    }

    public <T> FlyResp<T> parseObject(ApiResponse apiResponse, Class<T> t) {
        byte[] bytes = apiResponse.getBody();
        String result = new String(bytes);
        System.out.println("result==========" + result);
        FlyResp<T> obj = JSON.parseObject(result, new TypeReference<FlyResp<T>>() {
        });
        T data = obj.getData();
        if (null != data) {
            obj.setData(JSON.parseObject(JSON.toJSONString(data), t));
        }
        return obj;
    }

    public <T> FlyListResp<T> parseObjectArray(ApiResponse apiResponse, Class<T> t) {
        byte[] bytes = apiResponse.getBody();
        String result = new String(bytes);
        FlyListResp<T> obj = JSON.parseObject(result, new TypeReference<FlyListResp<T>>() {
        });
        List<T> data = obj.getData();
        if (null != data && !data.isEmpty()) {
            obj.setData(JSON.parseArray(JSON.toJSONString(data), t));
        } else {
            data = new ArrayList<>();
            obj.setData(data);
        }
        return obj;
    }

    /**
     * Version:202207131051376942
     */
    public ApiResponse batchListOneCardNumberInSchool(String userIds, String schoolId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/batchListOneCardNumberInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "2f51ef9cba2f43d88f42b0435f1ccd47");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userIds", userIds, ParamPosition.FORM, false);

        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202107091108388476
     */
    public ApiResponse getCardId(String schoolId, String userId, String userType) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.GET, "/card/getCardId", SdkConstant.AUTH_TYPE_DEFAULT, "94ad07578099436ea270df0f2bc2a9d9");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.QUERY, false);

        apiRequest.addParam("userId", userId, ParamPosition.QUERY, false);

        apiRequest.addParam("userType", userType, ParamPosition.QUERY, false);

        return syncInvoke(apiRequest);
    }

    /**
     * 初始化，获取服务签名策略
     */
    private void initSignStrategy(ApiRequest apiRequest) {
        //获取服务安全策略信息
        ApiSignStrategy signStrategy = super.getSignStrategy(apiRequest.getPath());
        //判断是否需要token校验
        if (null != signStrategy && "token".equals(signStrategy.getSignType())) {
            //从本地缓存获取token信息,如果本地缓存存在token信息，验证本地缓存token的有效次数，
            //1.如果验证通过，token次数-1，回写到本地缓存；
            //2.如果验证不通过，从新获取token信息，并写到本地缓存。

            //从token服务获取token信息
            ResultInfo resultInfo = super.getTokenInfo(signStrategy);
            if (null != resultInfo && SdkConstant.SUCCESS.equals(resultInfo.getCode())) {
                apiRequest.setTokenValue(resultInfo.getData().getTokenValue());
                //apiRequest.getHeaders().put(SdkConstant.AUTH_EQUIPMENTNO,equipmentNo);
            } else {
                System.err.println("获取token信息失败");
            }
        }
    }

    /**
     * Version:202005210726321837
     */
    public ApiResponse listRoleByUserId(String userId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listRoleByUserId", SdkConstant.AUTH_TYPE_DEFAULT, "c8226864616a4261b85e4f45b21bb549");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userId", userId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732195132
     */
    public ApiResponse getSchoolNoByStudentInSchool(String userId, String schoolId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getSchoolNoByStudentInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "2f51ef9cba2f43d88f42b0435f1ccd47");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userId", userId, ParamPosition.FORM, true);

        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }


    /**
     * Version:202107191703062310
     */
    public ApiResponse selUserRoomBedInfoForKuangShi() {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/selUserRoomBedInfoForKuangShi", SdkConstant.AUTH_TYPE_DEFAULT, "fae132f58ba6424398327ffd896d5d6b");
        //initSignStrategy(apiRequest);


        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729275302
     */
    public ApiResponse listEduSystem() {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listEduSystem", SdkConstant.AUTH_TYPE_DEFAULT, "81d357851d6b4cef8c18f461cea88b3d");
        //initSignStrategy(apiRequest);


        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729229991
     */
    public ApiResponse listSystemGrade() {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listSystemGrade", SdkConstant.AUTH_TYPE_DEFAULT, "81d357851d6b4cef8c18f461cea88b3d");
        //initSignStrategy(apiRequest);


        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729184054
     */
    public ApiResponse listSystemSubject() {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listSystemSubject", SdkConstant.AUTH_TYPE_DEFAULT, "81d357851d6b4cef8c18f461cea88b3d");
        //initSignStrategy(apiRequest);


        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729354539
     */
    public ApiResponse listSystemPhase() {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listSystemPhase", SdkConstant.AUTH_TYPE_DEFAULT, "81d357851d6b4cef8c18f461cea88b3d");
        //initSignStrategy(apiRequest);


        return syncInvoke(apiRequest);
    }

    /**
     * Version:202103011438271133
     */
    public ApiResponse listDepartmentInSchool(String schoolId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listDepartmentInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "1be66879dfd44fc8b4195fe92e1ced4e");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210730596407
     */
    public ApiResponse batchListOrgClassroomByTermIdsAndClassIds(String termIds, String classIds) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/batchListOrgClassroomByTermIdsAndClassIds", SdkConstant.AUTH_TYPE_DEFAULT, "c97f53b5a8414e169ed752b1652f6524");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("termIds", termIds, ParamPosition.FORM, false);

        apiRequest.addParam("classIds", classIds, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729219483
     */
    public ApiResponse batchListParentByChildren(String childIds) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/batchListParentByChildren", SdkConstant.AUTH_TYPE_DEFAULT, "42961ecbd618415b83cb9123b942530d");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("childIds", childIds, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210728504082
     */
    public ApiResponse getOrgStudentById(String userId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getOrgStudentById", SdkConstant.AUTH_TYPE_DEFAULT, "f467f4d6806843b48ecc9394217ff110");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userId", userId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732341139
     */
    public ApiResponse getParentById(String parentId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getParentById", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("parentId", parentId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729499619
     */
    public ApiResponse getClassBaseById(String id) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getClassBaseById", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("id", id, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210730174693
     */
    public ApiResponse listDepartmentByUserId(String userId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listDepartmentByUserId", SdkConstant.AUTH_TYPE_DEFAULT, "1be66879dfd44fc8b4195fe92e1ced4e");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userId", userId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210730289237
     */
    public ApiResponse listCampusInSchool(String schoolId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listCampusInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "68cb6c36cccc4a489676812914728af9");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210728534521
     */
    public ApiResponse listOrgClassBySchool(String schoolId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgClassBySchool", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732156408
     */
    public ApiResponse getOrgStudentBySchoolNoInSchool(String schoolId, String schoolNo) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getOrgStudentBySchoolNoInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("schoolNo", schoolNo, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729442791
     */
    public ApiResponse listOrgClassByStudent(String studentId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgClassByStudent", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("studentId", studentId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202006050458031691
     */
    public ApiResponse getUserByUserId(String userId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getUserByUserId", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userId", userId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732212890
     */
    public ApiResponse listUserInDepartment(String departmentId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listUserInDepartment", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("departmentId", departmentId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }
    /**
     * Version:202005210728205053
     */
    public ApiResponse listOrgStudentInOrgClass(String classId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgStudentInOrgClass", SdkConstant.AUTH_TYPE_DEFAULT, "f467f4d6806843b48ecc9394217ff110");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("classId", classId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }
    /**
     * Version:202005210731048302
     */
    public ApiResponse listOrgClassByPhaseGradeInSchool(String schoolId, String phaseCode, String gradeCode, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgClassByPhaseGradeInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("phaseCode", phaseCode, ParamPosition.FORM, true);

        apiRequest.addParam("gradeCode", gradeCode, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210730027712
     */
    public ApiResponse getChildDepartmentTreeByParent(String departmentId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getChildDepartmentTreeByParent", SdkConstant.AUTH_TYPE_DEFAULT, "1be66879dfd44fc8b4195fe92e1ced4e");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("departmentId", departmentId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210727427335
     */
    public ApiResponse listStudentParentInOrgClassByName(String classId, String name, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listStudentParentInOrgClassByName", SdkConstant.AUTH_TYPE_DEFAULT, "fae132f58ba6424398327ffd896d5d6b");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("classId", classId, ParamPosition.FORM, true);

        apiRequest.addParam("name", name, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210730587346
     */
    public ApiResponse listOrgClassInCampus(String campusId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgClassInCampus", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("campusId", campusId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210731211818
     */
    public ApiResponse listClassroom(String schoolId, String classroomNoOrTypeCodeName, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listClassroom", SdkConstant.AUTH_TYPE_DEFAULT, "0071a7311cbd40ecb3b923653f01394b");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, false);

        apiRequest.addParam("classroomNoOrTypeCodeName", classroomNoOrTypeCodeName, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202312041028055104
     */
    public ApiResponse listClassroomForInterflow(String schoolId, String classroomNoOrTypeCodeName, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listClassroomForInterflow", SdkConstant.AUTH_TYPE_DEFAULT, "0071a7311cbd40ecb3b923653f01394b");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, false);

        apiRequest.addParam("classroomNoOrTypeCodeName", classroomNoOrTypeCodeName, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732195772
     */
    public ApiResponse listSchoolByUser(String userId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listSchoolByUser", SdkConstant.AUTH_TYPE_DEFAULT, "6656e651811c40daa377fc3997af5ac9");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userId", userId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732331235
     */
    public ApiResponse listOrgTeacherInSchool(String schoolId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgTeacherInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210728582693
     */
    public ApiResponse listStratifiedClassInSchool(String schoolId, String teachingCycleId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listStratifiedClassInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, false);

        apiRequest.addParam("teachingCycleId", teachingCycleId, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732173846
     */
    public ApiResponse listOrgTeacherByUserNameInSchool(String schoolId, String userName, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgTeacherByUserNameInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("userName", userName, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202009172047109547
     */
    public ApiResponse listUserByIdCardTypeAndNo(String idCardType, String idCardNo, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listUserByIdCardTypeAndNo", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("idCardType", idCardType, ParamPosition.FORM, true);

        apiRequest.addParam("idCardNo", idCardNo, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210731552529
     */
    public ApiResponse listOrgTeacherInStratifiedClass(String classId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgTeacherInStratifiedClass", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("classId", classId, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732341372
     */
    public ApiResponse listUserOrgClassSubjectByUserId(String schoolId, String userId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listUserOrgClassSubjectByUserId", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("userId", userId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202103111026107254
     */
    public ApiResponse listClassLabelInSchool(String schoolId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listClassLabelInSchool", SdkConstant.AUTH_TYPE_ENCRYPT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210731302767
     */
    public ApiResponse batchUserJobByTeacherIds(String teacherIds) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/batchUserJobByTeacherIds", SdkConstant.AUTH_TYPE_DEFAULT, "2fc6592e3f0e48d5b33ab13cff69d9a3");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("teacherIds", teacherIds, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729591225
     */
    public ApiResponse listStratifiedClassInSchoolAndGrade(String schoolId, String gradeCode, String teachingCycleId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listStratifiedClassInSchoolAndGrade", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, false);

        apiRequest.addParam("gradeCode", gradeCode, ParamPosition.FORM, false);

        apiRequest.addParam("teachingCycleId", teachingCycleId, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210729082121
     */
    public ApiResponse listStratifiedClassInCampus(String campusId, String teachingCycleId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listStratifiedClassInCampus", SdkConstant.AUTH_TYPE_DEFAULT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("campusId", campusId, ParamPosition.FORM, false);

        apiRequest.addParam("teachingCycleId", teachingCycleId, ParamPosition.FORM, false);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202103111118031927
     */
    public ApiResponse batchListClassLabelByClassIds(String classIds) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/batchListClassLabelByClassIds", SdkConstant.AUTH_TYPE_ENCRYPT, "cd89ff99e0d542d8ba117b1b66b66526");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("classIds", classIds, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732274470
     */
    public ApiResponse listUserByCycleRoleInOrgClass(String classId, String roleEnName, String teachingCycleId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listUserByCycleRoleInOrgClass", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("classId", classId, ParamPosition.FORM, true);

        apiRequest.addParam("roleEnName", roleEnName, ParamPosition.FORM, true);

        apiRequest.addParam("teachingCycleId", teachingCycleId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732238177
     */
    public ApiResponse getTeacherStaffNoInSchool(String schoolId, String teacherId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getTeacherStaffNoInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "2f51ef9cba2f43d88f42b0435f1ccd47");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("teacherId", teacherId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210731585471
     */
    public ApiResponse getSchool(String schoolId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getSchool", SdkConstant.AUTH_TYPE_DEFAULT, "6656e651811c40daa377fc3997af5ac9");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732242843
     */
    public ApiResponse listOrgClassByIds(String ids) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listOrgClassByIds", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("ids", ids, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210730076794
     */
    public ApiResponse listDepartmentLevelOneInSchool(String schoolId, String param) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/listDepartmentLevelOneInSchool", SdkConstant.AUTH_TYPE_DEFAULT, "1be66879dfd44fc8b4195fe92e1ced4e");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("schoolId", schoolId, ParamPosition.FORM, true);

        apiRequest.addParam("param", param, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202006050456035705
     */
    public ApiResponse getUserByUniqueInfo(String key, String value) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/getUserByUniqueInfo", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("key", key, ParamPosition.FORM, true);

        apiRequest.addParam("value", value, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202005210732316107
     */
    public ApiResponse existIdCardNo(String idCardNo, String idCardTypeCode) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/existIdCardNo", SdkConstant.AUTH_TYPE_DEFAULT, "5eca0ae6176d451c8491cee5768f3e1f");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("idCardNo", idCardNo, ParamPosition.FORM, true);

        apiRequest.addParam("idCardTypeCode", idCardTypeCode, ParamPosition.FORM, true);

        return syncInvoke(apiRequest);
    }
    /**
     * Version:202209061736235618
     */
    public ApiResponse getSucOneCardByUserId(String userId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.GET, "/card/getSucOneCardByUserId", SdkConstant.AUTH_TYPE_DEFAULT, "2f51ef9cba2f43d88f42b0435f1ccd47");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("userId", userId, ParamPosition.QUERY, true);

        return syncInvoke(apiRequest);
    }

    /**
     * Version:202302241801533263
     * @param sendType : 消息发布渠道 "01:云平台Web消息" | "02：微信服务号模板消息" | "03:手机短信" （当前支持传入 02、03）
     * @param content : 消息内容 （sendType为02，即微信订阅号渠道时需传入JSON字符串示例：建议所有value的总长度不超过200字符） { "first":{ "value":"x" }, "keyword1":{ "value":"x" }, "remark":{ "value":"x" } }
     * @param receivers "云平台userId" | "微信公众号openId" | "手机号" (当前仅支持传入 手机号,微信公众号openId)
     * @param messageDetailLink 消息详情url
     * @param wechatTemplateId 微信公众号模板id（sendType为02，即微信订阅号渠道时） 需与消息内容JSON字符串中key对应的模板id 微信模板示例：（在微信公众号平台配置,新增模板后需与讯飞方沟通加入模板配置信息） {{first.DATA}} 会议主题： {{keyword1.DATA}} 会议内容： {{keyword2.DATA}} {{remark
     */
    public ApiResponse sendMessage(String sendType, String receivers, String content,String messageDetailLink, String wechatTemplateId) {
        ApiRequest apiRequest = new ApiRequest(HttpConstant.SCHEME_HTTP, Method.POST, "/sendMessage", SdkConstant.AUTH_TYPE_DEFAULT, "05c6e94eedd14ef89c21165449b4fa83");
        //initSignStrategy(apiRequest);


        apiRequest.addParam("sendType", sendType, ParamPosition.FORM, true);

        apiRequest.addParam("receivers", receivers, ParamPosition.FORM, true);

        apiRequest.addParam("content", content, ParamPosition.FORM, true);

        apiRequest.addParam("appId", appId, ParamPosition.FORM, true);

        apiRequest.addParam("messageDetailLink", messageDetailLink, ParamPosition.FORM, false);

        apiRequest.addParam("wechatTemplateId", wechatTemplateId, ParamPosition.FORM, false);

        return syncInvoke(apiRequest);
    }
}
