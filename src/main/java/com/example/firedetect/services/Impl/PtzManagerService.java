// PtzManagerService.java —— 动态管理多个云台连接
package com.example.firedetect.services.Impl;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LoggingHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.annotation.PreDestroy;
import java.util.concurrent.ConcurrentHashMap;



//协议 FF 01 00 88(云台上下左右) 35 28 60 FF 01 00 00 00 00(四个零为传感器数据) 01
@Service
public class PtzManagerService {
    // 1 个线程组，复用给所有连接
    private final NioEventLoopGroup group = new NioEventLoopGroup();
    // key = "host:port"，value = 已连通的 Channel
    private final ConcurrentHashMap<String, Channel> channels = new ConcurrentHashMap<>();
    private final int defaultPort;
    public PtzManagerService(@Value("${PTZ.port}") int defaultPort) {
        this.defaultPort = defaultPort;
    }
    /**
     * 按需得到一个 Channel（如果不存在或已断开，就新建）
     */
    private Channel getChannel(String host) throws InterruptedException {
        String key = host + ":" + defaultPort;
        Channel ch = channels.get(key); // 先从缓存中取
        if (ch != null && ch.isActive()) {
            return ch;
        }
        synchronized (channels) {
            // 可能多个线程同时进来，二次检查
            ch = channels.get(key);
            if (ch != null && ch.isActive()) {
                return ch;
            }
            // 建立新连接
            Bootstrap b = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class) // 指定 NIO 传输通道
                    .option(ChannelOption.TCP_NODELAY, true) // 禁用 Nagle 算法
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel sc) {
                            sc.pipeline().addLast(new LoggingHandler()); // 日志处理器
                        }
                    });
            ChannelFuture f = b.connect(host, defaultPort).sync();
            ch = f.channel();
            channels.put(key, ch); // 缓存到 map
            return ch;
        }
    }

    /**
     * 真正发送移动指令
     */
    public void move(String host, String direction) throws InterruptedException {
        Channel ch = getChannel(host);
        ByteBuf cmd = buildCommand(direction);
        ch.writeAndFlush(cmd);
    }

    /**
     * 按协议拼命令：FF 01 00 [dir] 35 28 60
     */
    private ByteBuf buildCommand(String direction) {
        byte dirCode;
        switch (direction.toLowerCase()) {
            case "up":    dirCode = 0x08; break;
            case "down":  dirCode = 0x10; break;
            case "left":  dirCode = 0x04; break;
            case "right": dirCode = 0x02; break;
            default:      dirCode = 0x00; break;
        }
        return Unpooled.buffer(14)
                .writeByte(0xFF)
                .writeByte(0x01)
                .writeByte(0x00)
                .writeByte(dirCode)
                .writeByte(0x35)
                .writeByte(0x28)
                .writeByte(0x60)
                .writeByte(0xFF)
                .writeByte(0x01)
                .writeByte(0x00)
                .writeByte(0x00)
                .writeByte(0x00)
                .writeByte(0x00)
                .writeByte(0x01);

    }
    /**
     * 只关闭指定 host:port 的 Channel（不影响其他连接，也不 shutdown 整个 group）
     */
    public void disconnectOne(String host) {
        String key = host + ":" + defaultPort;
        Channel ch = channels.get(key);
        if (ch != null && ch.isOpen()) {
            ch.close();
        }
        // 注意：这里不 remove(key)，下次再调用 getChannel 会自动重建
    }
    /**
     * 应用关闭时，优雅释放所有连接和线程组
     */
    @PreDestroy
    public void shutdown() {
        channels.values().forEach(ch -> {
            if (ch.isOpen()) ch.close();
        });
        group.shutdownGracefully();
    }
}
