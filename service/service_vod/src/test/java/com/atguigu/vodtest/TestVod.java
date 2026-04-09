package com.atguigu.vodtest;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.vod.model.v20170321.GetPlayInfoRequest;
import com.aliyuncs.vod.model.v20170321.GetPlayInfoResponse;
import com.aliyuncs.vod.model.v20170321.GetVideoPlayAuthRequest;
import com.aliyuncs.vod.model.v20170321.GetVideoPlayAuthResponse;

import java.util.List;

public class TestVod {
    /*
     * 测试密钥统一从环境变量读取，避免明文写入代码仓库：
     * - ALIYUN_VOD_KEY_ID
     * - ALIYUN_VOD_KEY_SECRET
     */
    private static final String TEST_KEY_ID = System.getenv().getOrDefault("ALIYUN_VOD_KEY_ID", "");
    private static final String TEST_KEY_SECRET = System.getenv().getOrDefault("ALIYUN_VOD_KEY_SECRET", "");

    public static void main(String[] args) throws Exception {
        /*
         * 说明：
         * 1. 原测试依赖 aliyun-java-vod-upload（直传 SDK），该依赖在当前镜像仓库不可用。
         * 2. 为保证项目可编译可启动，这里保留可用的播放地址/播放凭证测试方法，
         *    直传测试入口改为显式提示，避免构建阶段报错。
         */
        System.out.println("TestVod.main >>> 直传SDK测试已降级，请使用 getPlayAuth()/getPlayUrl() 验证基础点播能力");
    }

    //1 根据视频iD获取视频播放凭证
    public static void getPlayAuth() throws Exception{

        DefaultAcsClient client = InitObject.initVodClient(TEST_KEY_ID, TEST_KEY_SECRET);

        GetVideoPlayAuthRequest request = new GetVideoPlayAuthRequest();
        GetVideoPlayAuthResponse response = new GetVideoPlayAuthResponse();

        request.setVideoId("101d0b367e3171ef876b4531859c0102");

        response = client.getAcsResponse(request);
        System.out.println("playAuth:"+response.getPlayAuth());
    }
    //1 根据视频iD获取视频播放地址
    public static void getPlayUrl() throws Exception{
        //创建初始化对象
        DefaultAcsClient client = InitObject.initVodClient(TEST_KEY_ID, TEST_KEY_SECRET);

        //创建获取视频地址request和response
        GetPlayInfoRequest request = new GetPlayInfoRequest();
        GetPlayInfoResponse response = new GetPlayInfoResponse();

        //向request对象里面设置视频id
        request.setVideoId("101d0b367e3171ef876b4531859c0102");

        //调用初始化对象里面的方法，传递request，获取数据
        response = client.getAcsResponse(request);

        List<GetPlayInfoResponse.PlayInfo> playInfoList = response.getPlayInfoList();
        //播放地址
        for (GetPlayInfoResponse.PlayInfo playInfo : playInfoList) {
            System.out.print("PlayInfo.PlayURL = " + playInfo.getPlayURL() + "\n");
        }
        //Base信息
        System.out.print("VideoBase.Title = " + response.getVideoBase().getTitle() + "\n");
    }
}
