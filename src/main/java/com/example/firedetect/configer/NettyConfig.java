package com.example.firedetect.configer;

//import com.example.firedetect.handler.ProtocolDecoder;
import com.example.firedetect.handler.ProtocolSplitHandler;
//import com.example.firedetect.handler.ServerHandler;
import io.netty.bootstrap.ServerBootstrap;

import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;

import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NettyConfig {

    @Value("${ptz.port:5020}")
    private int port;

    @Bean
    public ApplicationRunner nettyRunner() {
        return args -> {
            new Thread(() -> {
                EventLoopGroup bossGroup = new NioEventLoopGroup();
                EventLoopGroup workerGroup = new NioEventLoopGroup();

                try {
                    try {
                        new ServerBootstrap()
                                .group(bossGroup, workerGroup)
                                .channel(NioServerSocketChannel.class)
                                .childHandler(new ChannelInitializer<SocketChannel>() {
                                    @Override
                                    protected void initChannel(SocketChannel ch) {
                                        ch.pipeline().addLast(
                                                new ProtocolSplitHandler()
                                               // new ProtocolDecoder()
                                                //new ServerHandler()
                                        );
                                    }
                                })
                                .bind(port).sync().channel().closeFuture().sync();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                } finally {
                    bossGroup.shutdownGracefully();
                    workerGroup.shutdownGracefully();
                }
            }).start();
        };
    }
}