package com.youlai.boot.moudle.face.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.moudle.collect.model.CollectType;
import com.youlai.boot.moudle.collect.service.CollectService;
import com.youlai.boot.moudle.face.mapper.FaceMapper;
import com.youlai.boot.moudle.face.model.entity.Face;
import com.youlai.boot.moudle.face.model.request.*;
import com.youlai.boot.moudle.face.model.response.UserResponse;
import com.youlai.boot.moudle.face.service.impl.FaceService;
import com.youlai.boot.moudle.face.model.response.FaceListResponse;
import com.youlai.boot.moudle.pangu.service.PersonService;
import com.youlai.boot.moudle.tree.service.impl.TreeService;
import com.youlai.boot.moudle.variable.model.entity.Variable;
import com.youlai.boot.moudle.variable.service.VariableService;
import com.youlai.boot.moudle.ws.model.BatchVo;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/25 13:11
 */
@Service
public class FaceServiceImpl extends ServiceImpl<FaceMapper, Face> implements FaceService {

    @Resource
    private FaceMapper faceMapper;

    @Resource
    private TreeService treeService;

    @Resource
    private CollectService collectService;

    @Resource
    private VariableService variableService;

    @Resource
    private PersonService personService;

    @Value("${oss.local.storage-path}")
    private String storagePath;

    public LambdaQueryWrapper<Face> queryWrapper(FaceListRequest query) {
        return new QueryWrapper<Face>().lambda()
                .like(StringUtils.isNotBlank(query.getName()),Face::getName, query.getName())
                .like(StringUtils.isNotBlank(query.getNumber()),Face::getNumber, query.getNumber())
                .like(StringUtils.isNotBlank(query.getMobile()),Face::getMobile, query.getMobile())
                .like(StringUtils.isNotBlank(query.getIdCard()),Face::getIdCard, query.getIdCard())
                .like(query.getType()!=null,Face::getType, query.getType())
                .in(query.getNodeIdList()!=null && !query.getNodeIdList().isEmpty(),Face::getNodeId, query.getNodeIdList())
                .between(StringUtils.isNotBlank(query.getStartTime()) && StringUtils.isNotBlank(query.getEndTime()),
                        Face::getUpdateTime,query.getStartTime(), query.getEndTime())
                .like(StringUtils.isNotBlank(query.getStudentId()),Face::getStudentId, query.getStudentId()
               );
    }

    @Override
    public Page<Face> page(FaceListRequest query) {
        if (StringUtils.isNotBlank(query.getNodeId())) {
            String nodeId = query.getNodeId();
            List<String> nodeList =treeService.findNodeList(nodeId);
            if (nodeList.isEmpty()){
                return new Page<>();
            }
            query.setNodeIdList(nodeList);
        }
        return faceMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()),
                queryWrapper(query));
    }

    @Override
    public List<FaceListResponse> list(FaceListRequest query) {
        List<Face> faceList = faceMapper.selectList(queryWrapper(query));
        return List.of();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object add(AddFaceRequest add) {
        verify(add.getNumber(),null);
        Face face = new Face();
        BeanUtils.copyProperties(add, face);
        return faceMapper.insert(face);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object update(UpdateFaceRequest update) {
        verify(update.getNumber(),update.getId());
        Face face = new Face();
        BeanUtils.copyProperties(update, face);
        return faceMapper.updateById(face);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object delete(DeleteFaceRequest delete) {
        return faceMapper.deleteBatchIds(delete.getIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object deleteFace(DeleteFaceRequest delete) {
        List<Long> ids = delete.getIds();
        if (ids.isEmpty()){
            return 0;
        }else {
            return faceMapper.update(new UpdateWrapper<Face>()
                    .lambda()
                    .set(Face::getAvatar,null)
                    .in(Face::getId, ids));
        }
    }

    @Override
    public Object updateFace(UpdateFaceRequest update) {
        return faceMapper.update(new UpdateWrapper<Face>()
                .lambda()
                .set(Face::getAvatar,update.getAvatar())
                .eq(Face::getId, update.getId()));
    }

    @Override
    public Object detail(UserDetailRequest request) {
        if (request == null || request.getId() == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        Face face = faceMapper.selectById(request.getId());
        if (face == null) {
            throw new RuntimeException("未找到ID为" + request.getId() + "的用户信息");
        }
        UserResponse userResponse = new UserResponse();
        BeanUtils.copyProperties(face, userResponse);
        Map<Long, String> map = treeService.treeMap(1);
        if (map != null && !map.isEmpty()) {
            String treeName = map.get(userResponse.getNodeId());
            userResponse.setTree(treeName != null ? treeName : "");
        } else {
            userResponse.setTree("");
        }
        return userResponse;
    }


    @Override
    public Object updatePerson(UpdatePersonRequest update) {
        return faceMapper.update(new UpdateWrapper<Face>()
                .lambda()
                .set(update.getNodeId()!=null,Face::getNodeId,update.getNodeId())
                .set(StringUtils.isNotBlank(update.getIdCard()),Face::getIdCard,update.getIdCard())
                .set(StringUtils.isNotBlank(update.getMobile()),Face::getMobile,update.getMobile())
                .eq(Face::getId, update.getId()));
    }

    @Override
    public Page<UserResponse> userInfo(UserRequest request) {
        FaceListRequest query = new FaceListRequest();
        BeanUtils.copyProperties(request, query);

        Page<Face> facePage = faceMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                queryWrapper(query)
        );
        Page<UserResponse> response = new Page<>(query.getPageNum(), query.getPageSize());
        response.setTotal(facePage.getTotal());
        Map<Long, String> map = treeService.treeMap(1);
        response.setRecords(facePage.getRecords().stream().map(item -> {
            UserResponse userResponse = new UserResponse();
            BeanUtils.copyProperties(item, userResponse);
            String treeName = map.get(item.getNodeId());
            userResponse.setTree(treeName != null ? treeName : "");
            return userResponse;
        }).toList());
        return response;
    }

    public void verify (String number, Long id){
        List<Face> faces;
        if (id == null){
            faces = faceMapper.selectList(new LambdaQueryWrapper<Face>()
                    .eq(Face::getNumber, number)
            );
        }else {
            faces = faceMapper.selectList(new LambdaQueryWrapper<Face>()
                    .eq(Face::getNumber, number)
                    .ne(Face::getId, id)
            );
        }
        if (!faces.isEmpty()){
            throw new RuntimeException("编号已存在");
        }
    }

    @Override
    public List<Face> numbers(List<String> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            return new ArrayList<>();
        }
        return faceMapper.selectList(new LambdaQueryWrapper<Face>()
                .in(Face::getNumber, numbers));
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer updateFaceByNumber(BatchVo batchVo) {
        return faceMapper.update(new UpdateWrapper<Face>()
                .lambda()
                .set(Face::getAvatar, batchVo.getUrl())
                .eq(Face::getId, batchVo.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object updateFaceV1(String url, Long id) {
        int update = faceMapper.update(new UpdateWrapper<Face>()
                .lambda()
                .set(Face::getAvatar, url.replace(storagePath, "imgs/"))
                .eq(Face::getId, id));
        if (update <= 0) {
            throw new RuntimeException("更新人脸记录失败");
        }
        Face face = faceMapper.selectById(id);
        return collectService.insertCollectRecord(face, CollectType.BACKEND_REPLACE.getCode());
    }

    @Override
    public Face selectByNumber(String number) {
        return faceMapper.selectOne(new LambdaQueryWrapper<Face>()
                .eq(Face::getNumber, number));
    }

    @Override
    public List<Face> All() {
        List<String> issueTypeList = Collections.emptyList();
        List<Variable> variables = variableService.findByDataId("issueType1");
        if (variables != null && !variables.isEmpty()) {
            issueTypeList = variables.stream()
                    .filter(item -> item.getParamCode2() != null && item.getParamCode2().equals("1"))
                    .map(Variable::getCode)
                    .filter(Objects::nonNull)
                    .toList();
        }
        if (issueTypeList.isEmpty()) {
            return Collections.emptyList();
        }
        return faceMapper.selectList(new QueryWrapper<Face>().lambda()
                .in(Face::getState, issueTypeList));
    }

    @Override
    public void handle(List<Face> add, List<Face> update, List<Face> delete) {
        List<Face> all=new ArrayList<>();



        // 批量新增
        if (add != null && !add.isEmpty()) {
            all.addAll(add);
            saveBatch(add);
        }

        // 批量更新
        if (update != null && !update.isEmpty()) {
            all.addAll(update);
            updateBatchById(update);
        }


        // 批量删除
        if (delete != null && !delete.isEmpty()) {
            all.addAll(delete);
            List<Long> deleteIds = delete.stream().map(Face::getId).collect(Collectors.toList());
            faceMapper.deleteBatchIds(deleteIds);
        }
        // 同步人员信息
        List<String> allNumber = faceMapper.selectList(new QueryWrapper<Face>()).stream().map(Face::getNumber).collect(Collectors.toList());
        personService.handle(allNumber,all);
    }

    @Override
    public List<Face> AllUser() {
        return faceMapper.selectList(new QueryWrapper<Face>().lambda());
    }

    @Override
    public Long statistics(List<String> jsdTreeType) {
        return faceMapper.selectCount(new QueryWrapper<Face>().lambda().in(Face::getType, jsdTreeType));
    }

    @Override
    public Long statisticsFace(List<String> jsdTreeType) {
        return faceMapper.selectCount(new QueryWrapper<Face>().lambda().isNotNull(Face::getAvatar).in(Face::getType, jsdTreeType));
    }

    @Override
    public Long statisticsCardNumber(List<String> jsdTreeType) {
        return faceMapper.selectCount(new QueryWrapper<Face>().lambda().isNotNull(Face::getCardNumber).in(Face::getType, jsdTreeType));
    }
}
