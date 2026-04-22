package com.youlai.boot.moudle.pangu.model.response.person;

import lombok.Data;

import java.util.List;

/**
 * @Author fengyp5@asiainfo.com
 * @Date 2025/11/30 22:49
 */
@Data
public class DeletePersonResponse {

    private List<Successes> successes;

    private List<Failures> failures;

    @Data
    public static class Successes{

        private String uuid;

        private String code;

        private String msg;
    }

    @Data
    public static class Failures{

        private String uuid;

        private String code;

        private String msg;
    }
}
