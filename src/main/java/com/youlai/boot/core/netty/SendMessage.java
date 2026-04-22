package com.youlai.boot.core.netty;


public class SendMessage {

    public static void sendMessage(String message,String uid){
        NettyWebSocketHandler.sendMessage(uid,message);
    }
}
