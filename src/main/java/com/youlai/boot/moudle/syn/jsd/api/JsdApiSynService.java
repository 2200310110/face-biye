package com.youlai.boot.moudle.syn.jsd.api;

import com.google.gson.reflect.TypeToken;
import com.youlai.boot.common.util.OkHttpUtil;
import com.youlai.boot.moudle.syn.jsd.api.param.dto.MiddleDeptDto;
import com.youlai.boot.moudle.syn.jsd.api.param.request.ParentDeptRequest;
import com.youlai.boot.moudle.syn.jsd.api.param.request.SjzxRequest;
import com.youlai.boot.moudle.syn.jsd.api.param.response.*;
import com.youlai.boot.moudle.syn.jsd.model.PersonType;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPerson;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdTree;
import com.youlai.boot.moudle.syn.jsd.service.impl.JsdPersonService;
import com.youlai.boot.moudle.syn.jsd.service.impl.JsdTreeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.net.HttpURLConnection;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.io.InputStream;
import java.io.FileOutputStream;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JsdApiSynService {

    @Resource
    private JsdPersonService jsdPersonService;

    @Resource
    private JsdTreeService jsdTreeService;

    private static final String BASE_URL = "https://drm.jsnu.edu.cn:8888/openApi/API";

    private static final String v12 = BASE_URL +"/Service_q6CA27zdSTvyGds3Zg0zj";

    //教职工
    private static final String v1 = BASE_URL + "/Service_YYHmTcthze3wNtlBsw0xE";
    //研究生基本信息
    private static final String v2 = BASE_URL +"/Service_bS9XiAM3eTvvAtswlKvEU";
    //外协基本信息
    private static final String v3 = BASE_URL +"/Service_8wMxWobRRWfURiC34PB7";
    //本专科生基本信息
    private static final String v4 = BASE_URL +"/Service_2hfonePfGVS9E7NDFJ48S";
    //获取留学生信息
    private static final String v5 = BASE_URL +"/Service_lamWBL9EOrwRcnjxcNdIm";
    //获取预科班信息
    private static final String v6 = BASE_URL +"/Service_xA0aqOq1ZmZRbj1ssv5X";

    //部门基本信息
    private static final String v7 = BASE_URL +"/Service_Pptkycnit8ABSgPv65Atw";

    //本专科生基本信息
    private static final String v8 = BASE_URL +"/Service_2hfonePfGVS9E7NDFJ48S";

    //研究生部门基本信息
    private static final String v9 = BASE_URL +"/Service_Fn3iYulhlsLLdCQnTOyai";

    private static final String v33 ="http://223.2.152.8:8083/face/get/photo";

    private static final String v10="0000001";

    private static final String v11="江苏师范大学";

    private static final HashMap<String, String> head = new HashMap<>();
    private static final HashMap<String, String> head1 = new HashMap<>();
    static {
        head.put("applyId", "33242925717356544");
        head.put("secretKey", "9321cbbd6f364e4eae50576e460898f7");

        head1.put("applyId", "40030997319611392");
        head1.put("secretKey", "9ad817c4a78d45fe9a178724454fbe20");
    }


    public void synPerson(String username) throws IOException {
        List<JsdPerson> jsdPersonList=new ArrayList<>();
        List<JsdTree> jsdTreeList=new ArrayList<>();
        List<MiddleDeptDto> middleDeptDtoList = new ArrayList<>();
        JsdTree firstTree = new JsdTree();
        firstTree.setUid(v10);
        firstTree.setName(v11);
        firstTree.setType(v10);
        firstTree.setDeep(0);
        firstTree.setParentUid(null);
        jsdTreeList.add(firstTree);
        try {
            deptV1(middleDeptDtoList);
        } catch (Exception e) {
            log.error("部门基本信息", e);
        }
        parseDept(middleDeptDtoList);

        Map<String, MiddleDeptDto> middleDeptDtoMap = middleDeptDtoList.stream()
                .collect(Collectors.toMap(
                        MiddleDeptDto::getDwdm,
                        dto -> dto,
                        (existing, replacement) -> existing
                ));
        try {
            deptV2(middleDeptDtoList,middleDeptDtoMap);
        } catch (Exception e) {
            log.error("本专科生基本信息", e);
        }

        try {
            middleDeptDtoList = middleDeptDtoList.stream().distinct().collect(Collectors.toList());
            deptV3(middleDeptDtoList,middleDeptDtoMap);
        } catch (Exception e) {
            log.error("研究生部门基本信息", e);
        }
        for (MiddleDeptDto middleDeptDto : middleDeptDtoList) {
            JsdTree jsdTree = new JsdTree();
            String leadingSlash = removeLeadingSlash(middleDeptDto.getDeptCode());
            jsdTree.setName(middleDeptDto.getDeptName());
            jsdTree.setUid(middleDeptDto.getDwdm());
            int deep = calculateDeep(leadingSlash, middleDeptDto.getDwdm());
            jsdTree.setDeep(deep);
            String parentCode = getParentCode(leadingSlash);
            jsdTree.setParentUid(StringUtils.isEmpty(parentCode)?v10:parentCode);
            jsdTreeList.add(jsdTree);
        }

        jsdTreeService.insert(jsdTreeList);

        //同步人员类型和人员物理卡号
        Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap = new HashMap<>();
        try {
            stringRowsDTOMap = v7();
        } catch (Exception e) {
            log.error("同步教职工数据失败", e);
        }

        try {
            v1(jsdPersonList,stringRowsDTOMap);
        } catch (Exception e) {
            log.error("同步教职工数据失败", e);
        }

        try {
            v2(jsdPersonList,stringRowsDTOMap);
        } catch (Exception e) {
            log.error("同步研究生数据失败", e);
        }

        try {
            v3(jsdPersonList,stringRowsDTOMap);
        } catch (Exception e) {
            log.error("同步外协人员数据失败", e);
        }

        try {
            v4(jsdPersonList,stringRowsDTOMap);
        } catch (Exception e) {
            log.error("同步本科生数据失败", e);
        }

        try {
            v5(jsdPersonList,stringRowsDTOMap);
        } catch (Exception e) {
            log.error("同步留学生数据失败", e);
        }

        try {
            v6(jsdPersonList,stringRowsDTOMap);
        } catch (Exception e) {
            log.error("同步预科班数据失败", e);
        }

        log.info("开始同步人员照片");
        updateAvatarToPersonList(jsdPersonList);
        jsdPersonService.customSaveOrUpdateBatch(jsdPersonList,username);
    }

    private void deptV1(List<MiddleDeptDto> list) throws IOException {
        SjzxRequest request = new SjzxRequest();
        request.setPagesize(200);
        for (int page = 1; page <= 1000; page++) {
            request.setPage(page);
            Type type = new TypeToken<CommonResp<DeptResp>>() {}.getType();
            CommonResp<DeptResp> pageResp = OkHttpUtil.sendPostJson(v7, request, head, null, type);
            if (pageResp.getData().getRows().isEmpty()) {
                break;
            }
            List<DeptResp.RowsDTO> deptList = pageResp.getData().getRows();
            for (DeptResp.RowsDTO rowsDTO : deptList) {
                log.info("开始同步部门名称为{}", rowsDTO.getDwmc());
                final MiddleDeptDto middleDeptDto = new MiddleDeptDto();
                middleDeptDto.setDeptCode(rowsDTO.getDwdm());
                middleDeptDto.setDeptName(rowsDTO.getDwmc());
                middleDeptDto.setDwhid(rowsDTO.getDwhid());

                middleDeptDto.setDwdm(rowsDTO.getDwdm());
                middleDeptDto.setSource("部门");
                if ((rowsDTO.getFdwid() != null)) {
                    middleDeptDto.setFdwid(rowsDTO.getFdwid());
                }
                list.add(middleDeptDto);
            }
        }
    }

    private void deptV2(List<MiddleDeptDto> list ,Map<String, MiddleDeptDto> middleDeptDtoMap) throws IOException {
        SjzxRequest request = new SjzxRequest();
        request.setPagesize(200);
        for (int page = 1; page <= 1000; page++) {
            request.setPage(page);
            Type type = new TypeToken<CommonResp<UndergraduateResp>>() {}.getType();
            CommonResp<UndergraduateResp> pageResp = OkHttpUtil.sendPostJson(v8, request, head, null, type);
            log.info("resp:{}",pageResp);
            if (pageResp.getData().getRows().isEmpty()) {
                break;
            }
            List<UndergraduateResp.RowsDTO> studentList = pageResp.getData().getRows();
            for (UndergraduateResp.RowsDTO rowsDTO : studentList) {
                log.info("同步的信息是{}", rowsDTO);
                if (rowsDTO.getYkth() == null || rowsDTO.getYkth().equals("")) {
                    continue;
                }
                if (rowsDTO.getSfzx().equals("否") || rowsDTO.getSfzx().equals("") || rowsDTO.getSfzx().equals("0")) {
                    continue;
                }
                final MiddleDeptDto parentDept = middleDeptDtoMap.get(rowsDTO.getYxdm());
                if (parentDept == null) {
                    break;
                }
                final MiddleDeptDto middleDeptDto2 = new MiddleDeptDto();
                middleDeptDto2.setDeptCode((parentDept.getDeptCode() + "/" + rowsDTO.getZydm()));
                middleDeptDto2.setDwdm(rowsDTO.getZydm());
                middleDeptDto2.setSource("学生");
                middleDeptDto2.setDeptName(rowsDTO.getZymc() + getStudentType(rowsDTO.getYkth()));
                list.add(middleDeptDto2);
                final MiddleDeptDto middleDeptDto = new MiddleDeptDto();
                middleDeptDto.setDeptName(rowsDTO.getBjmc());
                middleDeptDto.setSource("学生");
                if (rowsDTO.getBjdm().equals("99ls")) {
                    middleDeptDto.setDeptCode((parentDept.getDeptCode() + "/" + rowsDTO.getZydm() + "/" + rowsDTO.getBjdm() + "s"));
                    middleDeptDto.setDwdm(rowsDTO.getBjdm() + "s");
                } else {
                    middleDeptDto.setDwdm(rowsDTO.getBjdm());
                    middleDeptDto.setDeptCode((parentDept.getDeptCode() + "/" + rowsDTO.getZydm() + "/" + rowsDTO.getBjdm()));
                }
                list.add(middleDeptDto);
                list = list.stream().distinct().collect(Collectors.toList());
            }
        }
    }

    private void deptV3(List<MiddleDeptDto> list,Map<String, MiddleDeptDto> middleDeptDtoMap) throws IOException {
        SjzxRequest request = new SjzxRequest();
        request.setPagesize(200);
        for (int page = 1; page <= 1000; page++) {
            request.setPage(page);
            Type type = new TypeToken<CommonResp<GraduateDeptResp>>() {}.getType();
            CommonResp<GraduateDeptResp> pageResp = OkHttpUtil.sendPostJson(v9, request, head, null, type);
            log.info("resp:{}",pageResp);
            if (pageResp.getData().getRows().isEmpty()) {
                break;
            }

            final List<GraduateDeptResp.RowsDTO> rows = pageResp.getData().getRows();
            for (GraduateDeptResp.RowsDTO rowsDTO : rows) {
                log.info("同步的信息是{}", rowsDTO);
                if (rowsDTO.getZydm() == null || rowsDTO.getDwdm().equals("")) {
                    continue;
                }

                final MiddleDeptDto parentDept = middleDeptDtoMap.get(rowsDTO.getDwdm());
                if (parentDept == null) {
                    break;
                }

                final MiddleDeptDto middleDeptDto = new MiddleDeptDto();
                middleDeptDto.setDeptName(rowsDTO.getZymc() + "(研究生)");
                middleDeptDto.setSource("研究生");
                if (rowsDTO.getZydm().equals("99ls")) {
                    middleDeptDto.setDeptCode((parentDept.getDeptCode() + "/" + rowsDTO.getZydm() + "s"));
                    middleDeptDto.setDwdm(rowsDTO.getZydm() + "s");
                } else {
                    middleDeptDto.setDwdm(rowsDTO.getZydm());
                    middleDeptDto.setDeptCode((parentDept.getDeptCode() + "/" + rowsDTO.getZydm()));
                }
                list.add(middleDeptDto);

                list = list.stream().distinct().collect(Collectors.toList());
            }
        }
    }


    public Map<String, PersonTypeResp.RowsDTO> v7() throws IOException {
        SjzxRequest requestV1 = new SjzxRequest();
        requestV1.setPagesize(200);
        List<PersonTypeResp.RowsDTO> list = new ArrayList<>();
        CommonResp<PersonTypeResp> pageResp;
        for (int page = 1; page <= 1000; page++) {
            requestV1.setPage(page);
            Type type = new TypeToken<CommonResp<PersonTypeResp>>() {}.getType();
            pageResp = OkHttpUtil.sendPostJson(v12, requestV1, head1, null, type);
            log.info("resp:{}", pageResp);
            if (pageResp == null ||
                    pageResp.getData() == null ||
                    pageResp.getData().getRows() == null ||
                    pageResp.getData().getRows().isEmpty()) {
                break;
            }

            list.addAll(pageResp.getData().getRows());
        }
        Map<String, PersonTypeResp.RowsDTO> result = new HashMap<>();
        for (PersonTypeResp.RowsDTO dto : list) {
            result.put(dto.getXykh(), dto);
        }
        return result;
    }


    public void v1(List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap) throws IOException {
        SjzxRequest requestV1 = new SjzxRequest();
        requestV1.setPagesize(200);

        for (int page = 1; page <= 1000; page++) {
            requestV1.setPage(page);
            Type type = new TypeToken<CommonResp<TeacherResp>>() {}.getType();
            CommonResp<TeacherResp> pageResp = OkHttpUtil.sendPostJson(v1, requestV1, head, null, type);
            log.info("resp:{}",pageResp);
            if (pageResp == null || pageResp.getData() == null || pageResp.getData().getRows() == null || pageResp.getData().getRows().isEmpty()) {
                break;
            }
            handleV1(pageResp,list,stringRowsDTOMap);
        }
    }

    public void v2(List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap) throws IOException {
        SjzxRequest requestV1 = new SjzxRequest();
        requestV1.setPagesize(200);

        for (int page = 1; page <= 1000; page++) {
            requestV1.setPage(page);
            Type type = new TypeToken<CommonResp<GraduateResp>>() {}.getType();
            CommonResp<GraduateResp> pageResp = OkHttpUtil.sendPostJson(v2, requestV1, head, null, type);
            log.info("resp:{}",pageResp);
            if (pageResp == null || pageResp.getData() == null || pageResp.getData().getRows() == null || pageResp.getData().getRows().isEmpty()) {
                break;
            }
            handleV2(pageResp,list,stringRowsDTOMap);
        }
    }

    public void v3(List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap) throws IOException {
        SjzxRequest requestV1 = new SjzxRequest();
        requestV1.setPagesize(200);

        for (int page = 1; page <= 1000; page++) {
            requestV1.setPage(page);
            Type type = new TypeToken<CommonResp<OutsourcingResp>>() {}.getType();
            CommonResp<OutsourcingResp> pageResp = OkHttpUtil.sendPostJson(v3, requestV1, head, null, type );
            log.info("resp:{}",pageResp);
            if (pageResp == null || pageResp.getData() == null || pageResp.getData().getRows() == null || pageResp.getData().getRows().isEmpty()) {
                break;
            }
            handleV3(pageResp,list,stringRowsDTOMap);
        }
    }

    public void v4(List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap) throws IOException {
        SjzxRequest requestV1 = new SjzxRequest();
        requestV1.setPagesize(200);

        for (int page = 1; page <= 1000; page++) {
            requestV1.setPage(page);
            Type type = new TypeToken<CommonResp<UndergraduateResp>>() {}.getType();
            CommonResp<UndergraduateResp> pageResp = OkHttpUtil.sendPostJson(v4, requestV1, head, null, type);
            log.info("resp:{}",pageResp);
            if (pageResp == null || pageResp.getData() == null || pageResp.getData().getRows() == null || pageResp.getData().getRows().isEmpty()) {
                break;
            }
            handleV4(pageResp,list,stringRowsDTOMap);
        }
    }

    public void v5(List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap) throws IOException {
        SjzxRequest requestV1 = new SjzxRequest();
        requestV1.setPagesize(200);

        for (int page = 1; page <= 1000; page++) {
            requestV1.setPage(page);
            Type type = new TypeToken<CommonResp<StudentResp>>() {}.getType();
            CommonResp<StudentResp> pageResp = OkHttpUtil.sendPostJson(v5, requestV1, head, null, type);
            log.info("resp:{}",pageResp);
            if (pageResp == null || pageResp.getData() == null || pageResp.getData().getRows() == null || pageResp.getData().getRows().isEmpty()) {
                break;
            }
            handleV5(pageResp,list,stringRowsDTOMap);
        }
    }

    public void v6(List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap) throws IOException {
        SjzxRequest requestV1 = new SjzxRequest();
        requestV1.setPagesize(200);

        for (int page = 1; page <= 1000; page++) {
            requestV1.setPage(page);
            Type type = new TypeToken<CommonResp<PreparatoryClassResp>>() {}.getType();
            CommonResp<PreparatoryClassResp> pageResp = OkHttpUtil.sendPostJson(v6, requestV1, head, null, type);
            log.info("resp:{}",pageResp);
            if (pageResp == null || pageResp.getData() == null || pageResp.getData().getRows() == null || pageResp.getData().getRows().isEmpty()) {
                break;
            }
            handleV6(pageResp,list,stringRowsDTOMap);
        }
    }
    public void handleV1(CommonResp<TeacherResp> resp,List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap){
        List<TeacherResp.RowsDTO> teacherList = resp.getData().getRows();
        for (TeacherResp.RowsDTO rowsDTO : teacherList) {
            log.info("同步教职工的信息是{}", rowsDTO);
            String number = rowsDTO.getZgh();
            JsdPerson jsdPerson = new JsdPerson();
            jsdPerson.setNumber(number);
            jsdPerson.setName(rowsDTO.getXm());
            jsdPerson.setSex(rowsDTO.getXbmc());
            PersonTypeResp.RowsDTO dto = stringRowsDTOMap.get(number);
            if (dto != null) {
                jsdPerson.setPersonType(dto.getType());
                jsdPerson.setCardNumber(dto.getWlkh());
            }
            jsdPerson.setNodeId(rowsDTO.getDwdm());
            if (rowsDTO.getDwdm() == null || rowsDTO.getDwdm().isEmpty()) {
                if (rowsDTO.getGh() != null) {
                    if(StringUtils.isNotBlank(jsdPerson.getPersonType()) && jsdPerson.getPersonType().equals(PersonType.RETIRED_TEACHER.getCode())){
                        jsdPerson.setIsDeleted(0);
                    }else {
                        jsdPerson.setIsDeleted(1);
                    }
                    list.add(jsdPerson);
                }
                continue;
            }
            if (rowsDTO.getSfzx().equals("否") || rowsDTO.getSfzx().equals("0")) {
                if (rowsDTO.getGh() != null) {
                    if(StringUtils.isNotBlank(jsdPerson.getPersonType()) && jsdPerson.getPersonType().equals(PersonType.RETIRED_TEACHER.getCode())){
                        jsdPerson.setIsDeleted(0);
                    }else {
                        jsdPerson.setIsDeleted(1);
                    }
                    list.add(jsdPerson);
                }
                continue;
            }
            list.add(jsdPerson);
        }
    }

    public void handleV2(CommonResp<GraduateResp> resp,List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap){
        List<GraduateResp.RowsDTO> teacherList = resp.getData().getRows();
        for (GraduateResp.RowsDTO rowsDTO : teacherList) {
            log.info("同步研究生的信息是{}", rowsDTO);
            String number = rowsDTO.getYkth();
            JsdPerson jsdPerson = new JsdPerson();
            jsdPerson.setNumber(number);
            jsdPerson.setName(rowsDTO.getXm());
            jsdPerson.setSex(rowsDTO.getXbmc());
            PersonTypeResp.RowsDTO dto = stringRowsDTOMap.get(number);
            if (dto != null) {
                jsdPerson.setPersonType(dto.getType());
                jsdPerson.setCardNumber(dto.getWlkh());
            }
            jsdPerson.setNodeId(rowsDTO.getZydm());
            if (rowsDTO.getYkth() == null || rowsDTO.getYkth().isEmpty()) {
                if (rowsDTO.getYkth() != null) {
                    if(StringUtils.isNotBlank(jsdPerson.getPersonType()) && jsdPerson.getPersonType().equals(PersonType.RETIRED_TEACHER.getCode())){
                        jsdPerson.setIsDeleted(0);
                    }else {
                        jsdPerson.setIsDeleted(1);
                    }
                    list.add(jsdPerson);
                }
                continue;
            }

            if (rowsDTO.getSfzx().equals("否") || rowsDTO.getSfzx().equals("0")) {
                if(StringUtils.isNotBlank(jsdPerson.getPersonType()) && jsdPerson.getPersonType().equals(PersonType.RETIRED_TEACHER.getCode())){
                    jsdPerson.setIsDeleted(0);
                }else {
                    jsdPerson.setIsDeleted(1);
                }
                list.add(jsdPerson);
                continue;
            }
            list.add(jsdPerson);
        }
    }

    public void handleV3(CommonResp<OutsourcingResp> resp, List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap){
        List<OutsourcingResp.RowsDTO> teacherList = resp.getData().getRows();
        for (OutsourcingResp.RowsDTO rowsDTO : teacherList) {
            log.info("同步临时人员的信息是{}", rowsDTO);
            String number = rowsDTO.getZgh();
            JsdPerson jsdPerson = new JsdPerson();
            jsdPerson.setName(rowsDTO.getXm());
            jsdPerson.setNumber(number);
            PersonTypeResp.RowsDTO dto = stringRowsDTOMap.get(number);
            if (dto != null) {
                jsdPerson.setPersonType(dto.getType());
                jsdPerson.setCardNumber(dto.getWlkh());
            }
            jsdPerson.setSex(rowsDTO.getXbmc());
            jsdPerson.setNodeId(rowsDTO.getDwdm());
            if (rowsDTO.getDwdm() == null || rowsDTO.getDwdm().isEmpty()) {
                if (rowsDTO.getGh() != null) {
                    if(StringUtils.isNotBlank(jsdPerson.getPersonType()) && jsdPerson.getPersonType().equals(PersonType.RETIRED_TEACHER.getCode())){
                        jsdPerson.setIsDeleted(0);
                    }else {
                        jsdPerson.setIsDeleted(1);
                    }
                    list.add(jsdPerson);
                }
                continue;
            }
            list.add(jsdPerson);
        }
    }

    public void handleV4(CommonResp<UndergraduateResp> resp, List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap){
        List<UndergraduateResp.RowsDTO> teacherList = resp.getData().getRows();
        for (UndergraduateResp.RowsDTO rowsDTO : teacherList) {
            log.info("同步本科生的信息是{}", rowsDTO);
            String number = rowsDTO.getYkth();
            JsdPerson jsdPerson = new JsdPerson();
            jsdPerson.setNumber(number);
            jsdPerson.setName(rowsDTO.getXm());
            jsdPerson.setIdCard(rowsDTO.getSfzjh());
            PersonTypeResp.RowsDTO dto = stringRowsDTOMap.get(number);
            if (dto != null) {
                jsdPerson.setPersonType(dto.getType());
                jsdPerson.setCardNumber(dto.getWlkh());
            }
            jsdPerson.setSex(rowsDTO.getXbmc());
            jsdPerson.setNodeId(rowsDTO.getYxdm());
            if (rowsDTO.getYkth() == null || rowsDTO.getYkth().isEmpty()) {
                if (rowsDTO.getYkth() != null) {
                    if(StringUtils.isNotBlank(jsdPerson.getPersonType()) && jsdPerson.getPersonType().equals(PersonType.RETIRED_TEACHER.getCode())){
                        jsdPerson.setIsDeleted(0);
                    }else {
                        jsdPerson.setIsDeleted(1);
                    }
                    list.add(jsdPerson);
                }
                continue;
            }
            if (rowsDTO.getSfzx().equals("否") || rowsDTO.getSfzx().equals("0")) {
                if(StringUtils.isNotBlank(jsdPerson.getPersonType()) && jsdPerson.getPersonType().equals(PersonType.RETIRED_TEACHER.getCode())){
                    jsdPerson.setIsDeleted(0);
                }else {
                    jsdPerson.setIsDeleted(1);
                }
                list.add(jsdPerson);
                continue;
            }
            list.add(jsdPerson);
        }
    }

    public void handleV5(CommonResp<StudentResp> resp, List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap){
        List<StudentResp.RowsDTO> teacherList = resp.getData().getRows();
        for (StudentResp.RowsDTO rowsDTO : teacherList) {
            log.info("同步留学生的信息是{}", rowsDTO);
            String number = rowsDTO.getYkth();
            JsdPerson jsdPerson = new JsdPerson();
            jsdPerson.setNumber(number);
            jsdPerson.setName(rowsDTO.getXm());
            jsdPerson.setIdCard(rowsDTO.getSfzjh());
            PersonTypeResp.RowsDTO dto = stringRowsDTOMap.get(number);
            if (dto != null) {
                jsdPerson.setPersonType(dto.getType());
                jsdPerson.setCardNumber(dto.getWlkh());
            }
            jsdPerson.setNodeId(rowsDTO.getYxdm());
            list.add(jsdPerson);
        }
    }

    public void handleV6(CommonResp<PreparatoryClassResp> resp, List<JsdPerson> list,Map<String, PersonTypeResp.RowsDTO> stringRowsDTOMap){
        List<PreparatoryClassResp.RowsDTO> teacherList = resp.getData().getRows();
        for (PreparatoryClassResp.RowsDTO rowsDTO : teacherList) {
            log.info("同步预科班的信息是{}", rowsDTO);
            String number = rowsDTO.getYkth();
            JsdPerson jsdPerson = new JsdPerson();
            jsdPerson.setNumber(number);
            jsdPerson.setName(rowsDTO.getXm());
            jsdPerson.setSex(rowsDTO.getXbmc());
            jsdPerson.setIdCard(rowsDTO.getZjh());
            jsdPerson.setNodeId(rowsDTO.getYxdm());
            PersonTypeResp.RowsDTO dto = stringRowsDTOMap.get(number);
            if (dto != null) {
                jsdPerson.setPersonType(dto.getType());
                jsdPerson.setCardNumber(dto.getWlkh());
            }
            list.add(jsdPerson);
        }
    }

    private void parseDept(List<MiddleDeptDto> middleDeptDtoList) throws IOException {

        for (MiddleDeptDto middleDeptDto : middleDeptDtoList) {
            log.info("开始处理{}", middleDeptDto);
            StringBuffer sb = new StringBuffer();
            sb.append(middleDeptDto.getDwdm());
            getParent(middleDeptDto.getFdwid(), sb);
            middleDeptDto.setDeptCode(sb.toString());
        }
    }

    private void getParent(String fdwid, StringBuffer sb) throws IOException {
        ParentDeptRequest sjzxParam = new ParentDeptRequest();
        sjzxParam.setPage(1);
        sjzxParam.setPagesize(1);
        final ParentDeptRequest.ParamsDTO.FieldDTO fieldDTO = new ParentDeptRequest.ParamsDTO.FieldDTO();
        fieldDTO.setLogic("=");
        fieldDTO.setRelation("and");
        fieldDTO.setValue(fdwid);
        final ParentDeptRequest.ParamsDTO paramsDTO = new ParentDeptRequest.ParamsDTO();
        final ArrayList<ParentDeptRequest.ParamsDTO.FieldDTO> fieldDTOS = new ArrayList<>();
        fieldDTOS.add(fieldDTO);
        paramsDTO.setDwhid(fieldDTOS);
        sjzxParam.setParams(paramsDTO);

        Type type = new TypeToken<CommonResp<DeptResp>>() {}.getType();
        CommonResp<DeptResp> pageResp = OkHttpUtil.sendPostJson(v7, sjzxParam, head, null, type);
        log.info("获取部门信息成功: {}", pageResp);
        List<DeptResp.RowsDTO> deptList = pageResp.getData().getRows();
        if (deptList.isEmpty()) {
            return;
        }
        sb.insert(0, deptList.get(0).getDwdm() + "/");
        if (deptList.get(0).getFdwid() != null || !"".equals(deptList.get(0).getFdwid())) {
            getParent(deptList.get(0).getFdwid(), sb);
        }
    }

    private int calculateDeep(String code, String dwdm) {
        String[] parts = code.split("/");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals(dwdm)) {
                return i + 1; // 层级从1开始
            }
        }
        return 0; // 未找到
    }

    private String getParentCode(String code) {
        String[] parts = code.split("/");
        if (parts.length <= 1) {
            return null;
        }
        return parts[parts.length - 2];
    }

    public static String removeLeadingSlash(String input) {
        if (input != null && input.startsWith("/")) {
            return input.substring(1);
        }
        return input;
    }

    public static String getStudentType(String number) {
        log.info("即将处理的人员工号是{}", number);
        final String substring = number.substring(0, 1);
        return switch (substring) {
            case "2" -> "(研究生)";
            case "3" -> "(本科生)";
            default -> "";
        };
    }

    /**
     * 批量根据学号/工号查询头像信息并更新到JsdPerson对象
     * 每次最多处理200个号码，避免请求过大
     *
     * @param jsdPersonList 包含人员信息的列表，其中number字段必须有值
     * @throws IOException 网络请求异常
     */
    public void updateAvatarToPersonList(List<JsdPerson> jsdPersonList) throws IOException {
        if (jsdPersonList == null || jsdPersonList.isEmpty()) {
            log.warn("人员列表为空，跳过头像更新");
            return;
        }

        // 过滤掉number为空的对象
        List<JsdPerson> validPersons = jsdPersonList.stream()
                .filter(person -> person.getNumber() != null && !person.getNumber().trim().isEmpty())
                .toList();

        if (validPersons.isEmpty()) {
            log.warn("没有有效的人员信息（number字段不为空）");
            return;
        }

        // 按200个一批进行分批处理
        int batchSize = 200;
        for (int i = 0; i < validPersons.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, validPersons.size());
            List<JsdPerson> batch = validPersons.subList(i, endIndex);

            // 提取number字段
            List<String> numberList = batch.stream()
                    .map(JsdPerson::getNumber)
                    .collect(Collectors.toList());

            // 调用API查询头像信息
            List<PhotoResponse> photoResponses = queryPhotosByNumbers(numberList);
            log.info("查询头像信息成功: {}", photoResponses);


            // 创建映射以便快速查找，增加更严格的空值检查
            Map<String, String> photoMap = photoResponses.stream()
                    .filter(Objects::nonNull)
                    .filter(photo -> photo.getNumber() != null && !photo.getNumber().trim().isEmpty())
                    .filter(photo -> photo.getAvatar() != null)
                    .collect(Collectors.toMap(
                            PhotoResponse::getNumber,
                            PhotoResponse::getAvatar,
                            (existing, replacement) -> existing
                    ));



            // 更新JsdPerson对象的头像字段
            for (JsdPerson person : batch) {
                String avatarUrl = photoMap.get(person.getNumber());
                if (avatarUrl != null) {
                    try {
                        String fullImageUrl = "http://223.2.152.8:8083/" + avatarUrl;
                        String localImagePath = downloadImageToLocal(fullImageUrl,
                                "/home/project/images/face/" + person.getNumber() + ".jpg");
                        if (localImagePath != null) {
                            person.setAvatar("http://202.195.72.123/prod-api"+localImagePath);
                            log.info("为人员 {} 设置本地头像: {}", person.getNumber(), localImagePath);
                        } else {
                            log.info("为人员 {} 下载头像失败，使用远程URL: {}", person.getNumber(), fullImageUrl);
                        }
                    }catch (Exception e) {
                        e.printStackTrace();
                    }
                    log.info("为人员 {} 设置头像: {}", person.getNumber(), avatarUrl);
                } else {
                    log.info("未找到人员 {} 的头像信息", person.getNumber());
                }
            }
        }

        log.info("完成 {} 个人员的头像更新", validPersons.size());
    }

    /**
     * 批量查询头像信息
     *
     * @param numbers 学号/工号列表
     * @return 头像响应列表
     * @throws IOException 网络请求异常
     */
    private List<PhotoResponse> queryPhotosByNumbers(List<String> numbers) throws IOException {
        Type type = new TypeToken<CommonResp<List<PhotoResponse>>>() {}.getType();
        CommonResp<List<PhotoResponse>> pageResp = OkHttpUtil.sendPostJson(v33, numbers, null, null, type);

        if (pageResp == null) {
            log.error("头像查询API响应为空，请求参数: {}", numbers);
            throw new IOException("API响应为空");
        }

        List<PhotoResponse> data = pageResp.getData();
        if (data == null) {
            log.warn("头像查询API响应数据为空，响应对象: {}", pageResp);
            return new ArrayList<>();
        }

        log.info("头像查询成功，返回 {} 条数据，请求参数数量: {}", data.size(), numbers.size());
        return data;
    }

    /**
     * 下载图片到本地
     *
     * @param imageUrl 远程图片URL
     * @param localPath 本地保存路径
     * @return 本地文件路径，下载失败返回null
     */
    private String downloadImageToLocal(String imageUrl, String localPath) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                Path path = Paths.get(localPath);
                Files.createDirectories(path.getParent());

                try (InputStream inputStream = connection.getInputStream();
                     FileOutputStream outputStream = new FileOutputStream(localPath)) {

                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }

                    log.info("图片下载成功: {}", localPath);
                    return localPath;
                }
            } else {
                log.error("下载图片失败，HTTP状态码: {}", responseCode);
                return null;
            }
        } catch (IOException e) {
            log.error("下载图片异常: {}", e.getMessage());
            return null;
        }
    }


}
