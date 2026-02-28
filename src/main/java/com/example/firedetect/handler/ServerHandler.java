//package com.example.firedetect.handler;
//
//import com.example.firedetect.entity.PTZCommand;
//import com.example.firedetect.entity.SensorData;
//import io.netty.channel.ChannelHandler;
//import io.netty.channel.ChannelHandlerContext;
//import io.netty.channel.SimpleChannelInboundHandler;
//import org.springframework.beans.factory.annotation.Autowired;
//
//@ChannelHandler.Sharable
//public class ServerHandler extends SimpleChannelInboundHandler<Object> {
//
//    @Autowired
//    private PTZService1 service;
//
//    @Override
//    protected void channelRead0(ChannelHandlerContext ctx, Object msg) {
//        if (msg instanceof PTZCommand) {
//            service.handleCommand((PTZCommand) msg);
//        } else if (msg instanceof SensorData) {
//            service.handleSensor((SensorData)msg);
//        }
//    }
//
//    @Override
//    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
//        cause.printStackTrace();
//        ctx.close();
//    }
//}
