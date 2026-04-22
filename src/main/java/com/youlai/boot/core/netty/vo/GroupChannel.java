package com.youlai.boot.core.netty.vo;

import io.netty.channel.Channel;
import lombok.Data;

import java.io.Serializable;

@Data
public class GroupChannel implements Serializable {
    private Channel channel;
    private Group group;

    public enum Group {
        PC
    }

}
