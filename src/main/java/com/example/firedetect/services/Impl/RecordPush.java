package com.example.firedetect.services.Impl;

import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.*;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;



@Service
public class RecordPush {
    public int Push(String rtsp) {
        String streamUrl = "rtmp://192.168.1.5:1935/live/stream"; // RTMP 推流地址
        AtomicInteger state = new AtomicInteger();  // 默认失败

        FFmpegFrameGrabber grabber = null;
        FFmpegFrameRecorder recorder = null;

        // 创建线程池
        ExecutorService executor = Executors.newSingleThreadExecutor();
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        try {
            grabber = new FFmpegFrameGrabber(rtsp);
            grabber.setOption("stimeout", "1000000"); // 设置超时为1秒
            grabber.setOption("rtsp_transport", "tcp");// 使用 TCP 连接

            // 启动抓取任务
            FFmpegFrameGrabber finalGrabber = grabber;
            Future<?> grabberFuture = executor.submit(() -> {
                try {
                    finalGrabber.start();  // 开始抓取视频流
                } catch (FrameGrabber.Exception e) {
                    System.err.println("Error while starting grabber: " + e.getMessage());
                }
            });

            // 超时任务：如果抓取器启动超时，停止任务并返回失败
            FFmpegFrameGrabber finalGrabber1 = grabber;
            Future<?> timeoutFuture = scheduler.schedule(() -> {
                if (!grabberFuture.isDone()) {
                    System.err.println("Grabber start timed out. Stopping...");
                    grabberFuture.cancel(true);  // 如果超时，取消任务
                    try {
                        finalGrabber1.stop();  // 停止抓取器
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    state.set(0);  // 设置状态为失败
                }
            }, 1, TimeUnit.SECONDS); // 设置超时时间为1秒

            // 等待抓取任务的完成
            grabberFuture.get(1, TimeUnit.SECONDS);  // 等待最多1秒

            // 如果抓取成功，开始推流
            if (state.get() == 0) {
                return state.get();  // 如果超时已经触发失败，直接返回失败状态
            }

            try {
                grabber.grab();  // 抓取第一帧来确认抓取器已成功启动

                // 创建录制器
                recorder = new FFmpegFrameRecorder(streamUrl, 640, 480);
                recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
                recorder.setFormat("flv");
                recorder.setFrameRate(30);
                recorder.setGopSize(30);

                // 音频设置
                if (grabber.getAudioChannels() > 0) {
                    recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
                    recorder.setAudioChannels(grabber.getAudioChannels());
                    recorder.setSampleRate(grabber.getSampleRate());
                    recorder.setAudioBitrate(128000);
                    System.out.println("Audio settings configured.");
                } else {
                    System.out.println("No audio detected.");
                }

                // 开始推流
                recorder.start();
                System.out.println("Recorder started.");

                long startTime = System.currentTimeMillis();
                Frame frame;
                while (System.currentTimeMillis() - startTime < 60000) { // 推流1分钟
                    try {
                        frame = grabber.grab();
                        if (frame == null) {
                            System.out.println("No frame received, retrying...");
                            grabber.restart();  // 如果没有帧，尝试重新连接
                            continue;
                        }
                        recorder.record(frame);  // 推流
                    } catch (Exception e) {
                        System.err.println("Error while capturing or pushing frames: " + e.getMessage());
                        state.set(0);  // 出现错误时设置为失败状态
                        break;  // 退出循环
                    }
                }

                state.set(1);  // 如果推流成功
                System.out.println("Streaming completed.");
            } catch (Exception e) {
                System.err.println("Error occurred while grabbing frames: " + e.getMessage());
                state.set(0);  // 设置为失败状态
            }

        } catch (Exception e) {
            System.err.println("An error occurred during streaming: " + e.getMessage());
            state.set(0);  // 如果任何错误发生，设置为失败状态
        } finally {
            // 清理资源
            try {
                if (recorder != null) recorder.stop();
                if (grabber != null) grabber.stop();
                executor.shutdown();
                scheduler.shutdown();
                System.out.println("Resources stopped.");
            } catch (Exception e) {
                System.err.println("Error stopping resources: " + e.getMessage());
            }
        }

        return state.get();  // 返回状态，0表示失败，1表示成功
    }
}



//            public static void main (String[]args){
//                String streamUrl = "rtmp://192.168.1.21:1935/live/stream"; // RTMP 服务器地址
//
//
//                try {
//                    // 打开摄像头（默认摄像头，ID 为 0）
//                    OpenCVFrameGrabber grabber = new OpenCVFrameGrabber(0);
//                    grabber.start();
//
//                    // 设置推流器（推送到 RTMP 服务器）
//                    FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(streamUrl, 640, 480); // 设置分辨率
//                    recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);  // 设置视频编码
//                    recorder.setFormat("flv");  // 设置输出格式
//                    recorder.setFrameRate(30);  // 设置帧率
//                    recorder.setGopSize(30);    // 设置 GOP 大小（每 30 帧为一组）
//
//                    // 如果摄像头有音频，设置音频配置（如果需要推送音频）
//                    int audioChannels = grabber.getAudioChannels();
//                    if (audioChannels > 0) {
//                        recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);  // 设置音频编码
//                        recorder.setAudioChannels(audioChannels);          // 设置音频通道数
//                        recorder.setSampleRate(grabber.getSampleRate());   // 设置音频采样率
//                        recorder.setAudioBitrate(128000);  // 设置音频比特率
//                    }
//
//                    recorder.start();
//
//                    // 捕获视频帧并推流
//                    Frame frame;
//                    while ((frame = grabber.grab()) != null) {
//                        // 推送视频帧
//                        recorder.record(frame);
//                    }
//
//                    // 停止推流
//                    recorder.stop();
//                    grabber.stop();
//
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//        }


    /**
     * 设置 DLL 路径
     *
     * @param path DLL 文件夹路径
     */
//    private static void setLibraryPath(String path) {
//        try {
//            // 设置 DLL 路径
//            System.setProperty("java.library.path", path);
//
//            // 通过反射更新 sys_paths 以便 Java 重新加载库
//            Field field = ClassLoader.class.getDeclaredField("sys_paths");
//            field.setAccessible(true);
//            field.set(null, null);  // 强制更新路径
//
//            System.out.println("Library path set to: " + path);
//        } catch (Exception e) {
//            System.err.println("Error setting library path: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
