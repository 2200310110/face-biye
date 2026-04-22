package com.youlai.boot.moudle.syn.nsfz.util;


import com.alibaba.fastjson.JSON;
import com.youlai.boot.core.netty.SendMessage;
import lombok.extern.slf4j.Slf4j;

/**
 * @author 冯运朋
 */
@Slf4j
public class SendMessageUtils {

	public static void getMessage(Object message, String uid) {
		if (message == null || uid == null) {
			log.info("getMessage方法收到空参数，message: {}, uid: {}", message, uid);
			return;
		}
		try {
			String messageJson = JSON.toJSONString(message);
			log.info("发送消息=========={}给用户{}", messageJson, uid);
			SendMessage.sendMessage(messageJson, uid);
		} catch (Exception e) {
			log.info("发送消息失败，uid: {}", uid, e);
		}
	}
}
