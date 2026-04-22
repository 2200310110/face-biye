package com.youlai.boot.moudle.pangu.service;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2026/2/27 13:31
 */
public class PnagGuUrl {

    private static final String BASE_URL_1 = "http://10.36.0.3";

    private static final String BASE_URL_2 = "http://10.36.0.3";

    private static final String BASE_URL_3 = "http://10.36.0.3";

    /**
     * 根据入参动态获取对应的BASE_URL
     * @param urlType URL类型标识 (1, 2, 3)
     * @return 对应的BASE_URL字符串
     * @throws IllegalArgumentException 当urlType不在有效范围内时抛出异常
     */
    public static String getBaseUrl(int urlType) {
        switch (urlType) {
            case 1:
                return BASE_URL_1;
            case 2:
                return BASE_URL_2;
            case 3:
                return BASE_URL_3;
            default:
                throw new IllegalArgumentException("无效的URL类型: " + urlType + "，有效值为1, 2, 3");
        }
    }

    /**
     * 根据字符串参数获取对应的BASE_URL
     * @param urlKey URL键值 ("BASE_URL_1", "BASE_URL_2", "BASE_URL_3")
     * @return 对应的BASE_URL字符串
     * @throws IllegalArgumentException 当urlKey不匹配时抛出异常
     */
    public static String getBaseUrl(String urlKey) {
        switch (urlKey) {
            case "BASE_URL_1":
                return BASE_URL_1;
            case "BASE_URL_2":
                return BASE_URL_2;
            case "BASE_URL_3":
                return BASE_URL_3;
            default:
                throw new IllegalArgumentException("无效的URL键值: " + urlKey + "，有效值为BASE_URL_1, BASE_URL_2, BASE_URL_3");
        }
    }

}
