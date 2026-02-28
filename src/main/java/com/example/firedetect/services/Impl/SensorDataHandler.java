package com.example.firedetect.services.Impl;

// SensorDataHandler.java
import com.example.firedetect.entity.SensorData1;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;

@Component
@ChannelHandler.Sharable
public class SensorDataHandler extends SimpleChannelInboundHandler<SensorData1> {

    @Autowired
    private SensorDataCache cache;
    private static final Logger logger = LoggerFactory.getLogger(SensorDataHandler.class);

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, SensorData1 msg) {
        String ip = ((InetSocketAddress) ctx.channel().remoteAddress()).getAddress().getHostAddress();
        logger.info("来自 IP {} 的传感器数据：{}", ip, msg);

        cache.update(ip, msg); // 传入 IP，做缓存或前端展示
    }
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.error("解析传感器数据发生异常", cause);
        ctx.close();
    }
}
