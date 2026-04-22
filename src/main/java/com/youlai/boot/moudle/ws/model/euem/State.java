package com.youlai.boot.moudle.ws.model.euem;

public enum State {
    /**
     * 1待检验
     * 2检查中
     * 3检查通过
     * 4检查失败
     */
    PENDING(1, "待检验"),
    CHECKING(2, "检查中"),
    PASSED(3, "检查通过"),
    FAILED(4, "检查失败");

    private final int code;
    private final String description;

    State(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static String getByCode(int code) {
        for (State state : State.values()) {
            if (state.code == code) {
                return state.description;
            }
        }
        return null;
    }
}
