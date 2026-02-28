package com.example.firedetect.services.Impl;

// SensorDataDecoder.java
import com.example.firedetect.entity.SensorData1;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.DecoderException;
import org.springframework.stereotype.Component;

import java.util.List;


public class SensorDataDecoder extends ByteToMessageDecoder {
    private static final int FRAME_LEN = 12;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        // 1) 等待够一帧
        if (in.readableBytes() < FRAME_LEN) return;
        in.markReaderIndex();

        // 2) 读头
        byte h1 = in.readByte();
        byte h2 = in.readByte();
        if (h1 != 0x3C || h2 != 0x04) {
            in.resetReaderIndex();
            // 如果头错了，可以丢掉一个字节再试，也可以直接抛异常
            throw new DecoderException(
                    String.format("Invalid header: 0x%02X 0x%02X", h1, h2)
            );
        }

        // 3) 读中间 8 字节：4 对 16 位传感器数据
        int o2Raw   = in.readUnsignedShort();  // B2–B3
        int coRaw   = in.readUnsignedShort();  // B4–B5
        int h2sRaw  = in.readUnsignedShort();  // B6–B7
        int ch4Raw  = in.readUnsignedShort();  // B8–B9

        // 4) 读保留位
        byte nc = in.readByte();               // B10

        // 5) 读校验和
        byte checksum = in.readByte();         // B11

        // 6) 验证校验和
        //    重新计算 B0…B10 的和
        int sum = (0x3C & 0xFF) + (0x04 & 0xFF)
                + ((o2Raw   >> 8) & 0xFF) + (o2Raw   & 0xFF)
                + ((coRaw   >> 8) & 0xFF) + (coRaw   & 0xFF)
                + ((h2sRaw  >> 8) & 0xFF) + (h2sRaw  & 0xFF)
                + ((ch4Raw  >> 8) & 0xFF) + (ch4Raw  & 0xFF)
                + (nc      & 0xFF);
        if ((byte)(sum & 0xFF) != checksum) {
            throw new DecoderException(
                    String.format("Checksum mismatch: calc=0x%02X, recv=0x%02X", sum & 0xFF, checksum)
            );
        }

        // 7) 按单位转换
        double o2Pct   = o2Raw   / 10.0;   // 208 → 20.8%
        int    coPpm   = coRaw;           // 6
        double h2sPpm  = h2sRaw  / 10.0;   // 672 → 67.2
        int    ch4Ppm  = ch4Raw;          // 0

        // 8) 封装实体
        SensorData1 data = new SensorData1();
        data.setO2Concentration(o2Pct);
        data.setCoConcentration(coPpm);
        data.setH2sConcentration(h2sPpm);
        data.setCh4Concentration(ch4Ppm);

        out.add(data);
    }
}


