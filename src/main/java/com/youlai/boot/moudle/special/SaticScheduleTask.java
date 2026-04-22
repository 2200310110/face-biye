package com.youlai.boot.moudle.special;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.gson.reflect.TypeToken;
import com.youlai.boot.common.util.OkHttpUtil;
import com.youlai.boot.moudle.face.model.request.FaceListRequest;
import com.youlai.boot.moudle.face.service.impl.FaceService;
import com.youlai.boot.moudle.pangu.model.base.BaseResponse;
import com.youlai.boot.moudle.pangu.model.request.person.PersonListRequest;
import com.youlai.boot.moudle.pangu.model.request.person.UpdatePerson;
import com.youlai.boot.moudle.pangu.model.response.person.PersonListResponse;
import com.youlai.boot.moudle.syn.nsfz.mapper.NsfzPanguRollbackMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzPanguRollback;
import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.service.xz.impl.NsfzPersonService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.youlai.boot.moudle.pangu.model.head.InitHead.authHead;

@Configuration
@EnableScheduling
@Slf4j
public class SaticScheduleTask {

	@Resource
	private FaceService faceService;

	@Resource
	private NsfzPersonService nsfzPersonService;

	@Resource
	private NsfzPanguRollbackMapper nsfzPanguRollbackMapper;

	//3.添加定时任务
//	@Scheduled(cron = "0/5 * * * * ?")
//	@PostConstruct
	public void configureTasks() {
		List<String> list = new ArrayList<>();
		list.add("http://10.36.0.3");
		list.add("http://172.21.0.208");
		list.add("http://10.99.3.3");

		final List<NsfzPerson> sql = nsfzPersonService.sql("SELECT * from tb_nsfz_person where person_type='教职工' and number != id_card");

		for (String string : list) {
			for (NsfzPerson nsfzPerson : sql) {
				PersonListRequest query = new PersonListRequest();
				query.setName(nsfzPerson.getName());
				final BaseResponse<PersonListResponse> personListResponseBaseResponse = personList(query, string);
				final List<PersonListResponse.PersonItem> list1 = personListResponseBaseResponse.getData().getList();
				if (list1.size()==1){
					PersonListResponse.PersonItem personItem = list1.get(0);

					// 保存回滚记录
					saveRollbackRecord(personItem.getUuid(), personItem.getCode(),
							nsfzPerson.getIdCard(), nsfzPerson.getName(), string);

					UpdatePerson request = new UpdatePerson();
					request.setUuid(personItem.getUuid());
					request.setCode(nsfzPerson.getIdCard());
					updatePerson(request,string);
				}
			}

		}
	}

	/**
	 * 保存回滚记录
	 */
	private void saveRollbackRecord(String uuid, String originalCode, String newCode,
	                                String name, String serverUrl) {
		try {
			NsfzPanguRollback rollback = new NsfzPanguRollback();
			rollback.setUuid(uuid);
			rollback.setOriginalCode(originalCode);
			rollback.setNewCode(newCode);
			rollback.setName(name);
			rollback.setServerUrl(serverUrl);
			rollback.setIsRolledBack(0);
			rollback.setCreateTime(LocalDateTime.now());

			nsfzPanguRollbackMapper.insert(rollback);
			log.info("保存回滚记录：uuid={}, originalCode={}, newCode={}", uuid, originalCode, newCode);
		} catch (Exception e) {
			log.error("保存回滚记录失败", e);
		}
	}

// ... existing code ...


	public BaseResponse<PersonListResponse> personList(PersonListRequest basePersonRequests,String ip ) {
		BaseResponse<PersonListResponse> response;
		try {
			response = OkHttpUtil.sendPostJson(ip+"/v1/api/person/list",basePersonRequests,authHead(basePersonRequests, "/v1/api/person/list"),
					null,new TypeToken<BaseResponse<PersonListResponse>>() {}.getType());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		if (response.getCode()!=0){
			throw new RuntimeException(response.getMsg());
		}
		return response;
	}

	public BaseResponse<Object> updatePerson(UpdatePerson request,String ip ) {
		BaseResponse<Object> response;
		try {
			response = OkHttpUtil.sendPostJson(ip+"/v1/api/person/update", request, authHead(request, "/v1/api/person/update"),
					null, new TypeToken<BaseResponse<Object>>() {}.getType());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		return response;
	}

	/**
	 * 回滚盘古数据修改
	 * @param rollbackId 回滚记录 ID，为 null 时回滚所有未回滚的记录
	 * @return 回滚成功的数量
	 */
	@Transactional(rollbackFor = Exception.class)
	public Integer rollbackPanguData(Long rollbackId) {
		LambdaQueryWrapper<NsfzPanguRollback> queryWrapper = new LambdaQueryWrapper<NsfzPanguRollback>()
				.eq(NsfzPanguRollback::getIsRolledBack, 0);

		if (rollbackId != null) {
			queryWrapper.eq(NsfzPanguRollback::getId, rollbackId);
		}

		List<NsfzPanguRollback> rollbackList = nsfzPanguRollbackMapper.selectList(queryWrapper);

		if (rollbackList.isEmpty()) {
			log.warn("没有需要回滚的记录");
			return 0;
		}

		int successCount = 0;
		List<String> servers = Arrays.asList("http://10.36.0.3", "http://172.21.0.208", "http://10.99.3.3");

		for (NsfzPanguRollback rollback : rollbackList) {
			for (String server : servers) {
				try {
					// 调用盘古接口恢复原始卡号
					UpdatePerson request = new UpdatePerson();
					request.setUuid(rollback.getUuid());
					request.setCode(rollback.getOriginalCode());

					final BaseResponse<Object> response = updatePerson(request, server);

					if (response.getCode() == 0) {
						// 更新回滚记录状态
						rollback.setIsRolledBack(1);
						rollback.setRollbackTime(LocalDateTime.now());
						nsfzPanguRollbackMapper.updateById(rollback);
						successCount++;
						log.info("回滚成功：uuid={}, originalCode={}, server={}",
								rollback.getUuid(), rollback.getOriginalCode(), server);
					} else {
						log.error("回滚失败：uuid={}, msg={}", rollback.getUuid(), response.getMsg());
					}
				} catch (Exception e) {
					log.error("回滚异常：uuid={}, server={}", rollback.getUuid(), server, e);
				}
			}
		}

		log.info("回滚完成，成功数量：{}", successCount);
		return successCount;
	}

	/**
	 * 查询回滚记录
	 */
	public List<NsfzPanguRollback> getRollbackRecords(Integer isRolledBack) {
		LambdaQueryWrapper<NsfzPanguRollback> queryWrapper = new LambdaQueryWrapper<NsfzPanguRollback>();
		if (isRolledBack != null) {
			queryWrapper.eq(NsfzPanguRollback::getIsRolledBack, isRolledBack);
		}
		return nsfzPanguRollbackMapper.selectList(queryWrapper.orderByDesc(NsfzPanguRollback::getCreateTime));
	}
}
