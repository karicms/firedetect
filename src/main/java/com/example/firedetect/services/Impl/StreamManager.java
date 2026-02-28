package com.example.firedetect.services.Impl;

import com.example.firedetect.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.ffmpeg.global.avutil;
import org.bytedeco.javacv.*;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service
@Slf4j
public class StreamManager {
    public static byte[] data;

    // 存储所有活动的推流任务，Key为摄像头ID，Value为对应的Future对象
    private final ConcurrentHashMap<String, Future<?>> activeTasks = new ConcurrentHashMap<>();
    // 使用缓存的线程池，动态管理推流线程
    private final ExecutorService taskExecutor = Executors.newCachedThreadPool();

    public Boolean isRepeat(String cameraId) {
        return activeTasks.containsKey(cameraId);
    }


    // 注入Nginx配置参数
    //@Value("${nginx.rtmp.url}")
    private String ip=IpUtil.getLocalIp();
    private String nginxRtmpUrl="rtmp://"+ip+":1935/live"; // 例: rtmp://192.168.1.5:1935/live

    //@Value("${nginx.hls.url}")
    private String nginxHlsUrl="http://"+ip+":8081/hls"; // 例: http://192.168.1.5:8081/hls

    /**
     * 启动指定摄像头的推流任务
     * @param cameraId 摄像头唯一标识
     * @param rtspUrl 摄像头的RTSP源地址
     * @return 是否成功启动
     */
    private static final int MAX_RETRY = 3; // 最大重试次数
    public Result startStream(String cameraId, String rtspUrl) {
        log.info("启动推流 cameraId={}, RTSP地址={}", cameraId, rtspUrl);

        // 检查参数有效性（关键！避免无效地址导致后续崩溃）
        if (cameraId == null || cameraId.isEmpty() || rtspUrl == null || rtspUrl.isEmpty()) {
            log.error("参数错误: cameraId或rtspUrl为空");
            return Result.error("参数错误: cameraId或rtspUrl为空");
        }

        // 避免重复推流（线程安全判断）
        if (activeTasks.containsKey(cameraId)) {
            log.warn("摄像头 {} 已在推流中", cameraId);
            return Result.error("摄像头 " + cameraId + " 已在推流中");
        }

        // 提交任务到线程池
        Future<?> future = taskExecutor.submit(() -> {
            int retryCount = 0;
            FFmpegFrameGrabber grabber = null;
            FFmpegFrameRecorder recorder = null;

            try {
                // 初始化抓取器（优化参数）
                grabber = new FFmpegFrameGrabber(rtspUrl);
                grabber.setOption("rtsp_transport", "tcp");
                grabber.setOption("stimeout", "5000000"); // 超时5秒
                grabber.setImageMode(FrameGrabber.ImageMode.COLOR); // 明确色彩模式

                // 动态生成推流地址（确保地址正确）
                String outputUrl = String.format("%s/%s", nginxRtmpUrl, cameraId);
                log.debug("RTMP推流地址: {}", outputUrl);

                // 初始化录制器（添加更多参数）
                grabber.start();
                recorder = new FFmpegFrameRecorder(
                        outputUrl,
                        grabber.getImageWidth(),
                        grabber.getImageHeight()
                ); // 明确宽高
                // 视频参数优化
                recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
                recorder.setFormat("flv");
                recorder.setFrameRate(grabber.getFrameRate());
                recorder.setGopSize((int) (grabber.getFrameRate() * 2));
                recorder.setPixelFormat(avutil.AV_PIX_FMT_YUV420P); // 明确像素格式
                recorder.setVideoQuality(25); // 设置视频质量（0-51，值越小质量越高）
                recorder.setVideoBitrate(grabber.getVideoBitrate());

                // 音频参数（如果存在）
                if (grabber.getAudioChannels() > 0) {
                    recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
                    recorder.setAudioChannels(grabber.getAudioChannels());
                    recorder.setSampleRate(grabber.getSampleRate());
                }

                recorder.start(); // 启动录制器
                log.info("RTMP推流地址: {}", outputUrl); // 明确输出地址
                log.info("推流已启动 cameraId={}", cameraId);


//                System.out.println(123);


                // 主推流循环（添加中断响应）
                Frame frame;
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        frame = grabber.grab();
                        if (frame == null) {
                            if (retryCount++ >= MAX_RETRY) {
                                log.error("cameraId={} 重试次数耗尽", cameraId);
                                break;
                            }
                            log.warn("获取空帧，尝试重连... 重试次数: {}", retryCount);
                            if (!reconnect(grabber)) break;
                            continue;
                        }
                        retryCount = 0; // 重置重试计数器、

                        data = frame.data.array();

//                        byte[] array = data.array();



//                        recorder.record(frame);
                    } catch (Exception e) {
                        log.error("推流异常 cameraId={}: {}", cameraId, e.getMessage());
                        if (retryCount++ >= MAX_RETRY) break;
                    }
                }
            } catch (Exception e) {
                log.error("推流初始化失败 cameraId = {}: {}", cameraId, e.getMessage());
            } finally {
                // 确保资源释放（关键！防止内存泄漏）
                closeResources(grabber, recorder);
                activeTasks.remove(cameraId);
                log.info("推流任务已终止 cameraId={}", cameraId);
            }

        });

        activeTasks.put(cameraId, future);
        return Result.success("推流已启动,推流ip为: " +ip);
    }


    /**
     * 启动红外摄像头的推流任务
     * @param cameraId 摄像头唯一标识
     * @param rtspUrl 摄像头的RTSP源地址
     * @return 是否成功启动
     */

    public Result startred(String cameraId, String rtspUrl) throws IOException {
        String command = "ffmpeg -rtsp_transport tcp -i " + rtspUrl + " -an -vcodec copy -f flv rtmp://" + ip + ":1935/live/" + cameraId;

        ProcessBuilder builder = new ProcessBuilder(command.split(" "));
        builder.redirectErrorStream(true);
        Process process = builder.start();

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Boolean> future = executor.submit(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                    // 判断关键字，确认推流成功
                    if (line.contains("Press [q] to stop") || line.contains("frame=")) {
                        return true; // 推流成功标志
                    }
                    // 如果检测到错误信息，也可以返回false
                    if (line.toLowerCase().contains("error")) {
                        return false;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
            return false;
        });

        try {
            // 等待推流启动结果，超时设5秒
            boolean started = future.get(5, TimeUnit.SECONDS);
            if (started) {
                // 这里建议把process保存起来，方便后续停止推流
                // processMap.put(cameraId, process);
                return Result.success("红外流推流启动成功");
            } else {
                process.destroy();
                return Result.error("红外流推流启动失败：FFmpeg报错");
            }
        } catch (TimeoutException e) {
            // 超时认为启动失败，杀死进程
            process.destroy();
            return Result.error("红外流推流启动超时");
        } catch (Exception e) {
            process.destroy();
            return Result.error("红外流推流异常: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
    }



    /**
     * 停止指定摄像头的推流
     */
    public void stopStream(String cameraId) {
        Future<?> future = activeTasks.get(cameraId);
        if (future != null) {
            future.cancel(true); // 中断线程
            activeTasks.remove(cameraId);
            log.info("已停止推流 cameraId={}", cameraId);
        }
    }

    /**
     * 获取当前所有活动的摄像头ID
     */
    public List<String> getActiveCameraIds() {
        return new ArrayList<>(activeTasks.keySet());
    }

    /**
     * 尝试重新连接抓取器
     */
    /**
     * 优化重连逻辑（增加重试间隔和次数限制）
     */
    private boolean reconnect(FFmpegFrameGrabber grabber) {
        int maxRetries = 3;
        int retry = 0;
        while (retry < maxRetries) {
            try {
                log.info("尝试第 {} 次重连...", retry + 1);
                grabber.restart();
                return true;
            } catch (FrameGrabber.Exception e) {
                log.error("重连失败: {}", e.getMessage());
                retry++;
                try {
                    Thread.sleep(5000); // 5秒后重试
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return false;
    }

    /**
     * 安全关闭资源
     */
    private void closeResources(FFmpegFrameGrabber grabber, FFmpegFrameRecorder recorder) {
        try {
            if (recorder != null) {
                recorder.stop();
                log.debug("录制器已关闭");
            }
        } catch (Exception e) {
            log.error("关闭录制器失败: {}", e.getMessage());
        }
        try {
            if (grabber != null) {
                grabber.stop();
                log.debug("抓取器已关闭");
            }
        } catch (Exception e) {
            log.error("关闭抓取器失败: {}", e.getMessage());
        }
    }
}