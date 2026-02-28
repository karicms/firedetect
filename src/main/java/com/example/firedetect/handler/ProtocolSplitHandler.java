package com.example.firedetect.handler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.List;

//协议分帧处理器
//协议 FF 01 00 88(云台上下左右) 35 28 60 FF 01 00 00 00 00(四个零为传感器数据) 01
public class ProtocolSplitHandler extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        // 最少需要3字节识别协议类型
        if (in.readableBytes() < 3) return;

        int savedIdx = in.readerIndex();
        byte[] header = new byte[3];
        in.getBytes(savedIdx, header);

        // 检查FF 01 00头
        if (header[0] == (byte)0xFF && header[1] == 0x01 && header[2] == 0x00) {
            // 云台指令（7字节）或传感器数据（8字节）
            if (in.readableBytes() >= 7) {
                byte fourthByte = in.getByte(savedIdx + 3);
                int frameLength = (fourthByte == 0x00) ? 8 : 7;

                if (in.readableBytes() >= frameLength) {
                    out.add(in.readRetainedSlice(frameLength));
                }
            }
        } else {
            in.skipBytes(1); // 跳过无效数据
        }
    }
}