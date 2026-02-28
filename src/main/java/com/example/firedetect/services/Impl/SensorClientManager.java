package com.example.firedetect.services.Impl;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SensorClientManager {
    // 复用同一个线程组
    private final NioEventLoopGroup group = new NioEventLoopGroup();
    // key = "host:port"，value = 已连接的 Channel
    private final ConcurrentHashMap<String, Channel> channels = new ConcurrentHashMap<>();

    @Autowired
    private SensorDataHandler sensorDataHandler;  // Spring 注入
    /**
     * 按需获取到某传感器的 Channel（若不存在或断开则重连）
     */
    private Channel getChannel(String host, int port) throws InterruptedException {
        String key = host + ":" + port;
        Channel ch = channels.get(key);
        if (ch != null && ch.isActive()) {
            return ch;
        }
        synchronized (channels) {
            ch = channels.get(key);
            if (ch != null && ch.isActive()) {
                return ch;
            }
            Bootstrap b = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000) // 设置连接超时
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel sc) {
                            sc.pipeline()
                                    // 解析字节流为 SensorData1 对象
                                    .addLast(new SensorDataDecoder())
                                    // 处理 SensorData1（日志／业务／入库／推前端）
                                    .addLast(sensorDataHandler);
                        }
                    });
            ChannelFuture f = b.connect(host, port).sync();
            ch = f.channel();
            channels.put(key, ch);
            return ch;
        }
    }

    /**
     * 启动对某个传感器的监听（只需调一次，后续数据会自动打印）
     */
    public void startSensor(String host, int port) throws InterruptedException {
        getChannel(host, port);
    }

    /**
     * 关闭某路连接
     */
    public void stopSensor(String host, int port) {
        String key = host + ":" + port;
        Channel ch = channels.remove(key);
        if (ch != null && ch.isOpen()) {
            ch.close();
        }
    }

    /**
     * 应用关闭时释放所有资源
     */
    @PreDestroy
    public void shutdown() {
        channels.values().forEach(ch -> {
            if (ch.isOpen()) ch.close();
        });
        group.shutdownGracefully();
    }
}
