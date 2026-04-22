package com.youlai.boot.moudle.syn.nsfz.util;

import com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson;
import com.youlai.boot.moudle.syn.nsfz.model.model.AvatarProgressMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 人员头像打包工具类
 */
@Slf4j
public class PersonAvatarZipUtil {

	/**
	 * 命名规则枚举
	 */
	public enum NameRule {
		NUMBER,      // 人员编号
		ID_CARD,     // 身份证号
		NUMBER_NAME, // 编号_姓名
		ID_CARD_NAME // 身份证号_姓名
	}

	/**
	 * 将人员头像图片打包成 ZIP 文件（默认使用编号_姓名规则）
	 *
	 * @param persons 人员列表
	 * @param zipFilePath ZIP 文件保存路径
	 * @param storagePath 存储根路径
	 * @return ZIP 文件绝对路径，失败返回 null
	 */
	public static String zipPersonAvatars(List<NsfzPerson> persons,
	                                      String zipFilePath, String storagePath) {
		return zipPersonAvatars(persons, zipFilePath, storagePath, NameRule.NUMBER_NAME, null);
	}

	/**
	 * 将人员头像图片打包成 ZIP 文件（带进度推送）
	 *
	 * @param persons 人员列表
	 * @param zipFilePath ZIP 文件保存路径
	 * @param storagePath 存储根路径
	 * @param nameRule 文件命名规则
	 * @param uid 用户 ID（接收进度消息）
	 * @return ZIP 文件绝对路径，失败返回 null
	 */
	public static String zipPersonAvatars(List<NsfzPerson> persons,
	                                      String zipFilePath, String storagePath,
	                                      NameRule nameRule,  String uid) {
		if (persons == null || persons.isEmpty()) {
			log.warn("人员列表为空，无法打包头像");
			sendProgressMessage( uid, "错误", 0, 0, 0, 0, 0.0,
					null, "COMPLETE", "人员列表为空",null);
			return null;
		}

		// 过滤出有头像的人员
		List<com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson> validPersons = persons.stream()
				.filter(person -> StringUtils.isNotBlank(person.getAvatar()))
				.toList();

		if (validPersons.isEmpty()) {
			log.warn("没有有效的头像数据，跳过头像打包");
			sendProgressMessage( uid, "警告", 0, 0, 0, 0, 0.0,
					null, "COMPLETE", "没有有效的头像数据",null);
			return null;
		}

		File zipFile = new File(zipFilePath);

		// 确保父目录存在
		if (!zipFile.getParentFile().exists()) {
			zipFile.getParentFile().mkdirs();
		}

		int successCount = 0;
		int failCount = 0;
		int totalValid = validPersons.size();

		try (FileOutputStream fos = new FileOutputStream(zipFile);
		     ZipOutputStream zos = new ZipOutputStream(fos)) {

			for (int i = 0; i < validPersons.size(); i++) {
				com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson person = validPersons.get(i);
				try {
					String fileName = generateFileName(person, nameRule);
					byte[] imageBytes = readLocalImage(person.getAvatar().replace("imgs/", storagePath));

					if (imageBytes != null && imageBytes.length > 0) {
						ZipEntry zipEntry = new ZipEntry(fileName);
						zos.putNextEntry(zipEntry);
						zos.write(imageBytes);
						zos.closeEntry();
						successCount++;

						log.debug("成功添加头像到 ZIP: {} - {}", person.getNumber(), fileName);

						// 发送成功进度消息
						sendProgressMessage(uid, "进度",
								i + 1, totalValid, successCount, failCount,
								((i + 1) * 100.0 / totalValid), person.getNumber(),
								"SUCCESS", String.format("已处理：%s (%s)",
										person.getName(), person.getNumber()),null);
					} else {
						failCount++;
						log.warn("读取头像文件失败或内容为空：{}", person.getAvatar());

						// 发送失败进度消息
						sendProgressMessage( uid, "进度",
								i + 1, totalValid, successCount, failCount,
								((i + 1) * 100.0 / totalValid), person.getNumber(),
								"FAIL", String.format("读取失败：%s (%s)",
										person.getName(), person.getNumber()),null);
					}
				} catch (Exception e) {
					failCount++;
					log.error("处理人员 [{}] 头像时发生错误：{}",
							person.getNumber(), e.getMessage());

					// 发送异常进度消息
					sendProgressMessage(uid, "错误",
							i + 1, totalValid, successCount, failCount,
							((i + 1) * 100.0 / totalValid), person.getNumber(),
							"FAIL", String.format("处理异常：%s - %s",
									person.getNumber(), e.getMessage()),null);
				}

				// 每处理 10 个人发送一次详细进度
				if ((i + 1) % 10 == 0 || i == validPersons.size() - 1) {
					double progress = ((i + 1) * 100.0 / totalValid);
					log.info("当前进度：{}/{} ({}%) - 成功：{}, 失败：{}",
							i + 1, totalValid, String.format("%.2f", progress),
							successCount, failCount);
				}
			}

			log.info("头像打包完成 - 总人数：{}, 成功：{}, 失败：{}, ZIP 文件：{}",
					validPersons.size(), successCount, failCount, zipFilePath);

			// 发送完成消息
			sendProgressMessage(uid, "完成",
					totalValid, totalValid, successCount, failCount,
					100.0, null, "COMPLETE",
					String.format("打包完成！共 %d 人，成功 %d 人，失败 %d 人",
							totalValid, successCount, failCount),zipFilePath.replace(storagePath,"imgs/"));

			return zipFile.getAbsolutePath();

		} catch (IOException e) {
			log.error("创建 ZIP 文件失败：{}", zipFilePath, e);
			sendProgressMessage(uid, "错误",
					successCount + failCount, totalValid, successCount, failCount,
					((successCount + failCount) * 100.0 / totalValid),
					null, "COMPLETE", String.format("打包失败：%s", e.getMessage()),null);
			return null;
		}
	}

	/**
	 * 发送进度消息到 WebSocket
	 */
	private static void sendProgressMessage( String uid,
	                                        String type, Integer currentCount, Integer totalCount,
	                                        Integer successCount, Integer failCount, Double progress,
	                                        String currentNumber, String status, String message,String url) {
		if (StringUtils.isNotBlank(uid)) {
			try {
				AvatarProgressMessage progressMessage = AvatarProgressMessage.builder()
						.type(type)
						.currentCount(currentCount)
						.totalCount(totalCount)
						.successCount(successCount)
						.failCount(failCount)
						.progress(progress)
						.currentNumber(currentNumber)
						.status(status)
						.url(url)
						.message(message)
						.build();

				SendMessageUtils.getMessage(progressMessage, uid);
			} catch (Exception e) {
				log.error("发送 WebSocket 进度消息失败：uid={}, error={}", uid, e.getMessage());
			}
		}
	}

	/**
	 * 生成文件名
	 * @param person 人员信息
	 * @param nameRule 命名规则
	 * @return 文件名
	 */
	private static String generateFileName(com.youlai.boot.moudle.syn.nsfz.model.entity.xz.NsfzPerson person,
	                                       NameRule nameRule) {
		StringBuilder fileName = new StringBuilder();

		switch (nameRule) {
			case NUMBER:
				// 仅使用人员编号
				if (StringUtils.isNotBlank(person.getNumber())) {
					fileName.append(person.getNumber());
				} else if (StringUtils.isNotBlank(person.getStudentId())) {
					fileName.append(person.getStudentId());
				} else {
					fileName.append("unknown_").append(System.currentTimeMillis());
				}
				break;

			case ID_CARD:
				// 仅使用身份证号（脱敏处理）
				if (StringUtils.isNotBlank(person.getIdCard())) {
					fileName.append(maskIdCard(person.getIdCard()));
				} else if (StringUtils.isNotBlank(person.getNumber())) {
					fileName.append(person.getNumber());
				} else {
					fileName.append("unknown_").append(System.currentTimeMillis());
				}
				break;

			case NUMBER_NAME:
				// 人员编号_姓名
				if (StringUtils.isNotBlank(person.getNumber())) {
					fileName.append(person.getNumber());
				} else if (StringUtils.isNotBlank(person.getStudentId())) {
					fileName.append(person.getStudentId());
				} else {
					fileName.append("unknown_").append(System.currentTimeMillis());
				}

				if (StringUtils.isNotBlank(person.getName())) {
					fileName.append("_").append(person.getName());
				}
				break;

			case ID_CARD_NAME:
				// 身份证号_姓名
				if (StringUtils.isNotBlank(person.getIdCard())) {
					fileName.append(maskIdCard(person.getIdCard()));
				} else if (StringUtils.isNotBlank(person.getNumber())) {
					fileName.append(person.getNumber());
				} else {
					fileName.append("unknown_").append(System.currentTimeMillis());
				}

				if (StringUtils.isNotBlank(person.getName())) {
					fileName.append("_").append(person.getName());
				}
				break;

			default:
				fileName.append("unknown_").append(System.currentTimeMillis());
		}

		// 添加扩展名
		fileName.append(".jpg");

		// 处理特殊字符，确保文件名合法
		return sanitizeFileName(fileName.toString());
	}

	/**
	 * 身份证号脱敏处理（保留前 6 位和后 4 位）
	 * @param idCard 身份证号
	 * @return 脱敏后的身份证号
	 */
	private static String maskIdCard(String idCard) {
		if (StringUtils.isBlank(idCard)) {
			return "";
		}

		idCard = idCard.trim();

		if (idCard.length() == 18) {
			return idCard.substring(0, 6) + "********" + idCard.substring(14);
		} else if (idCard.length() == 15) {
			return idCard.substring(0, 6) + "*******" + idCard.substring(12);
		}

		return idCard;
	}

	/**
	 * 清理文件名中的非法字符
	 */
	private static String sanitizeFileName(String fileName) {
		return fileName.replaceAll("[<>:\"/\\\\|？*]", "_")
				.replaceAll("\\s+", "_");
	}

	/**
	 * 从本地文件路径读取图片字节数组
	 *
	 * @param localPath 本地文件路径（绝对路径或相对路径）
	 * @return 图片字节数组，读取失败返回 null
	 */
	private static byte[] readLocalImage(String localPath) {
		if (StringUtils.isBlank(localPath)) {
			return null;
		}

		Path path = Paths.get(localPath);

		// 如果路径不存在，尝试拼接存储路径
		if (!Files.exists(path)) {
			// 可以尝试从配置中获取存储根路径
			String storageRoot = System.getProperty("user.dir");
			path = Paths.get(storageRoot, localPath);
		}

		if (!Files.exists(path)) {
			log.warn("图片文件不存在：{} (绝对路径：{})", localPath, path.toAbsolutePath());
			return null;
		}

		try (FileInputStream fis = new FileInputStream(path.toFile())) {
			byte[] buffer= new byte[8192];
			java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
			int bytesRead;

			while ((bytesRead = fis.read(buffer)) != -1) {
				baos.write(buffer, 0, bytesRead);
			}

			return baos.toByteArray();
		} catch (IOException e) {
			log.error("读取本地图片失败：{}", localPath, e);
			return null;
		}
	}
}
