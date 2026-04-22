package com.youlai.boot.core.netty;

import com.youlai.boot.core.netty.vo.GroupChannel;
import com.youlai.boot.core.netty.vo.Keys;
import com.youlai.boot.core.netty.vo.SyncFuture;
import com.youlai.boot.core.web.Result;
import io.netty.channel.*;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.TextUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author guanfenghua
 */
@Slf4j
public class NettyWebSocketHandler extends
        SimpleChannelInboundHandler<TextWebSocketFrame> {
    private static ChannelGroup channelGroup;
    public static ConcurrentHashMap<String, GroupChannel> usersMap;

    static {
        channelGroup = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);
        usersMap = new ConcurrentHashMap<>();
    }

    /**
     * 客户端与服务器建立连接的时候触发，
     **/
    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        log.info("与客户端建立连接，通道开启！");
        channelGroup.add(ctx.channel());
    }

    /**
     * 客户端与服务器关闭连接的时候触发，
     **/
    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        log.info("与客户端断开连接，通道关闭！");
        String key = getCurrentChannel(ctx.channel());
        if (!StringUtils.isEmpty(key)) {
            usersMap.remove(key);
        }
        channelGroup.remove(ctx.channel());
        log.info("在线人數:{},{}", channelGroup.size(), usersMap.size());
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        log.info("msg:{}",msg);
        //首次连接是FullHttpRequest
        if (msg instanceof FullHttpRequest) {
            FullHttpRequest request = (FullHttpRequest) msg;
            String uri = request.uri();
            log.info("uri:{}",uri);
            Map<String, String> paramMap = getUrlParams(uri);
            for (Map.Entry<String, String> entry : paramMap.entrySet()) {
                System.out.println(entry.getKey() + ":" + entry.getValue());
            }
            //如果url包含参数，需要处理
            if (uri.contains("?")) {
                String newUri = uri.substring(0, uri.indexOf("?"));
                GroupChannel groupChannel = new GroupChannel();
                groupChannel.setChannel(ctx.channel());
                GroupChannel.Group group = GroupChannel.Group.valueOf(paramMap.get(Keys.GROUP));
                groupChannel.setGroup(group);
                usersMap.put(paramMap.get(Keys.UID), groupChannel);
                String[] split = newUri.split("/");
                if (split.length != 2) {
                    newUri = "/" + split[split.length - 1];
                }
                System.out.println(newUri);
                request.setUri(newUri);
            }

        } else if (msg instanceof TextWebSocketFrame) {

        }
        //接着建立请求
        super.channelRead(ctx, msg);
    }

    //服务器接受客户端的数据信息，
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) {

    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        super.exceptionCaught(ctx, cause);
        Channel channel = ctx.channel();
        if (channel.isActive()) {
            ctx.close();
        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
            if (idleStateEvent.state() == IdleState.READER_IDLE) {
                String key = getCurrentChannel(ctx.channel());
                System.out.println("key很久没有收到消息了，kill:" + key);
                if (!StringUtils.isEmpty(key)) {
                    usersMap.remove(key);
                }
                channelGroup.remove(ctx.channel());
            }
        }
        super.userEventTriggered(ctx, evt);
    }

    /**
     * 给固定的人发消息
     *
     * @param uid     :uid
     * @param message :推送的消息
     */
    public static void sendMessage(String uid, String message) {
        log.info("准备推送:{},{}", uid, message);
        if (TextUtils.isBlank(uid)) {
            log.info("uid为空，无法推送");
            return;
        }
        for (Map.Entry<String, GroupChannel> entry : usersMap.entrySet()) {
            System.out.println("key: " + entry.getKey() + "** value: " + entry.getValue());
        }
        log.info("uid=" + uid);
        GroupChannel groupChannel = usersMap.get(uid);
        log.info("groupChannel====" + groupChannel);
        if (null == groupChannel) {
            return;
        }
        Channel channel = groupChannel.getChannel();
        log.info("channel====" + channel);
        if (null == channel) {
            return;
        }
        channel.writeAndFlush(new TextWebSocketFrame(message));
        System.out.println("=====推送完成====" + message);
        log.info("推送完成:{}", message);
    }

    private String getCurrentChannel(Channel channel) {
        for (Map.Entry<String, GroupChannel> entry : usersMap.entrySet()) {
            GroupChannel groupChannel = entry.getValue();
            if (null == groupChannel) {
                continue;
            }
            if (groupChannel.getChannel() == channel) {
                return entry.getKey();
            }
        }
        return "";
    }

    private static Map<String, String> getUrlParams(String url) {
        Map<String, String> map = new HashMap<>();
        url = url.replace("?", ";");
        if (!url.contains(";")) {
            return map;
        }
        if (url.split(";").length > 0) {
            String[] arr = url.split(";")[1].split("&");
            for (String s : arr) {
                String key = s.split("=")[0];
                String value = s.split("=")[1];
                map.put(key, value);
            }
            return map;

        } else {
            return map;
        }
    }
}