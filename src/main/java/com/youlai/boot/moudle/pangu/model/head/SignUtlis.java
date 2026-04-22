package com.youlai.boot.moudle.pangu.model.head;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;

public class SignUtlis {

    private static final String SIGN_FORMAT = "%s-%s-%s-%s-%s-%s-%s-%s";

    private static final char[] HEX_DIGITS={'0','1','2','3','4','5','6','7','8','9','a','b','c','d','e','f'};
    private static final Logger log = LoggerFactory.getLogger(SignUtlis.class);

    /**
     * 签名算法生成卡密昂
     *
     * @param ctimestamp
     * @param cnonce
     * @param requestBody  请求体对象
     * @param requestParam
     * @param url
     * @param method
     * @param cappKey
     * @param secret
     * @return
     */
    public static String sign(String ctimestamp, String cnonce, Object requestBody, String requestParam, String url, String method, String cappKey, String secret) {
        String requestBodyMd5 = "";
        if (requestBody != null) {
            String requestBodyJson = JSONObject.toJSONString(requestBody);
            log.info("requestBodyJson:{}",requestBodyJson);
            if (StringUtils.isNotEmpty(requestBodyJson)) {
                requestBodyMd5= encryptMd5(requestBodyJson);
            }
        }
        String signStr = String.format(SIGN_FORMAT, url, method, requestParam, requestBodyMd5, secret, ctimestamp, cnonce, cappKey);
        log.info("signStr:{}",signStr);
        String sign = encryptMd5(signStr);
        return sign;


    }

    /**
     *
     * Description:md5加密
     * @Create_by:JH
     * @Create_date:2014-9-9
     * @Last_Edit_By:
     * @Edit_Description
     * @Create_Version:exinhua 1.0
     */
    public static String encryptMd5(String src) {
        if(StringUtils.isEmpty(src)) {
            return src;
        }
        try {
            byte[] btInput = src.getBytes();
            // 获得MD5摘要算法的 MessageDigest 对象
            MessageDigest mdInst = MessageDigest.getInstance("MD5");
            // 使用指定的字节更新摘要
            mdInst.update(btInput);
            // 获得密文
            byte[] md = mdInst.digest();
            // 把密文转换成十六进制的字符串形式
            return byteToHexString(md);
        }
        catch (Exception e) {
            throw new RuntimeException("error occurated when encrypt", e);
        }
    }

    /**
     * 字节数组转换成16进制表示
     * @param bytes
     * @return
     */
    public static String byteToHexString(byte[] bytes) {
        int j = bytes.length;
        char[] str = new char[j * 2];
        int k = 0;
        for (int i = 0; i < j; i++) {
            byte byte0 = bytes[i];
            str[k++] = HEX_DIGITS[byte0 >>> 4 & 0xf];
            str[k++] = HEX_DIGITS[byte0 & 0xf];
        }
        return new String(str);
    }
}


