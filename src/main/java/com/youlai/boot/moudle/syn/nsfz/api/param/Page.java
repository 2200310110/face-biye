package com.youlai.boot.moudle.syn.nsfz.api.param;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Objects;

@Data
public class Page {
    private int limit = 50;
    private String orderBy;
    private int pageIndex = 1;

    private static String createSign(String[] params) {
        Arrays.sort(params);
        String join = StringUtils.join(params, "");
        byte[] bytes = join.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 0) {
            return byteToHex(Objects.requireNonNull(getSha1(bytes)));
        }
        return null;
    }

    /**
     * byte数组转hex
     *
     * @param bytes
     * @return
     */
    public static String byteToHex(byte[] bytes) {
        String strHex = "";
        StringBuilder sb = new StringBuilder();
        for (byte aByte : bytes) {
            strHex = Integer.toHexString(aByte & 0xFF);
            sb.append((strHex.length() == 1) ? "0" + strHex : strHex);
        }
        return sb.toString().trim().toLowerCase();
    }

    public static byte[] getSha1(byte[] str) {

        char[] hexDigits = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
                'a', 'b', 'c', 'd', 'e', 'f'};
        try {
            MessageDigest mdTemp = MessageDigest.getInstance("SHA1");
            mdTemp.update(str);
            byte[] md = mdTemp.digest();
            int j = md.length;
            char[] buf = new char[j * 2];
            int k = 0;
            for (byte byte0 : md) {
                buf[k++] = hexDigits[byte0 >>> 4 & 0xf];
                buf[k++] = hexDigits[byte0 & 0xf];
            }
            return md;
        } catch (Exception e) {
            return null;
        }
    }
}
