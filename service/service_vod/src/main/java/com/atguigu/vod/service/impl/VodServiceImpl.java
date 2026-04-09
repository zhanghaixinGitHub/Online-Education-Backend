package com.atguigu.vod.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.aliyun.oss.OSSClient;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.vod.model.v20170321.CreateUploadVideoRequest;
import com.aliyuncs.vod.model.v20170321.CreateUploadVideoResponse;
import com.aliyuncs.vod.model.v20170321.DeleteVideoRequest;
import com.atguigu.sercie_base.exceptionHandler.GuliException;
import com.atguigu.vod.Utils.ConstantVodUtils;
import com.atguigu.vod.Utils.InitVodCilent;
import com.atguigu.vod.service.VodService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@Service
public class VodServiceImpl implements VodService {

    @Override
    public String uploadVideoAly(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                throw new GuliException(20001, "上传文件不能为空");
            }

            String fileName = file.getOriginalFilename();
            if (StrUtil.isBlank(fileName)) {
                fileName = "video_" + System.currentTimeMillis() + ".mp4";
            }
            String title = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf('.')) : fileName;
            System.out.println("VodServiceImpl.uploadVideoAly >>> 开始上传, fileName=" + fileName + ", title=" + title);

            // 第1步：调用 VOD 接口获取上传地址和临时上传凭证（替代旧上传 SDK）
            DefaultAcsClient client = InitVodCilent.initVodClient(ConstantVodUtils.ACCESS_KEY_ID, ConstantVodUtils.ACCESS_KEY_SECRET);
            CreateUploadVideoRequest request = new CreateUploadVideoRequest();
            request.setTitle(title);
            request.setFileName(fileName);
            CreateUploadVideoResponse response = client.getAcsResponse(request);

            String videoId = response.getVideoId();
            if (StrUtil.isBlank(videoId)) {
                System.out.println("VodServiceImpl.uploadVideoAly >>> 获取VideoId失败, requestId=" + response.getRequestId());
                throw new GuliException(20001, "获取上传凭证失败");
            }

            // 第2步：解析上传凭证和上传地址（阿里云返回的是 Base64 的 JSON）
            JSONObject uploadAuthObj = decodeBase64Json(response.getUploadAuth());
            JSONObject uploadAddressObj = decodeBase64Json(response.getUploadAddress());

            String endpoint = getJsonValue(uploadAddressObj, "Endpoint");
            String bucket = getJsonValue(uploadAddressObj, "Bucket");
            String objectName = getJsonValue(uploadAddressObj, "FileName");
            String tempAccessKeyId = getJsonValue(uploadAuthObj, "AccessKeyId");
            String tempAccessKeySecret = getJsonValue(uploadAuthObj, "AccessKeySecret");
            String securityToken = getJsonValue(uploadAuthObj, "SecurityToken");

            if (StrUtil.isBlank(endpoint) || StrUtil.isBlank(bucket) || StrUtil.isBlank(objectName)
                    || StrUtil.isBlank(tempAccessKeyId) || StrUtil.isBlank(tempAccessKeySecret) || StrUtil.isBlank(securityToken)) {
                System.out.println("VodServiceImpl.uploadVideoAly >>> 上传凭证字段缺失, videoId=" + videoId);
                throw new GuliException(20001, "上传凭证解析失败");
            }

            if (!endpoint.startsWith("http://") && !endpoint.startsWith("https://")) {
                endpoint = "https://" + endpoint;
            }

            // 第3步：使用 OSS 临时凭证上传文件流到指定桶和对象路径
            OSSClient ossClient = new OSSClient(endpoint, tempAccessKeyId, tempAccessKeySecret, securityToken);
            try (InputStream inputStream = file.getInputStream()) {
                ossClient.putObject(bucket, objectName, inputStream);
            } finally {
                ossClient.shutdown();
            }

            System.out.println("VodServiceImpl.uploadVideoAly >>> 上传成功, videoId=" + videoId);
            return videoId;
        } catch (GuliException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("VodServiceImpl.uploadVideoAly >>> 上传失败, error=" + e.getMessage());
            throw new GuliException(20001, "视频上传失败");
        }
    }

    @Override
    public void removeMoreAlyVideo(List videoIdList) {
        try {
            //初始化对象
            DefaultAcsClient client = InitVodCilent.initVodClient(ConstantVodUtils.ACCESS_KEY_ID, ConstantVodUtils.ACCESS_KEY_SECRET);
            //创建删除视频request对象
            DeleteVideoRequest request = new DeleteVideoRequest();

            //videoIdList值转换成 1,2,3
            String videoIds = StringUtils.join(videoIdList.toArray(), ",");

            //向request设置视频id
            request.setVideoIds(videoIds);
            //调用初始化对象的方法实现删除
            client.getAcsResponse(request);
        }catch(Exception e) {
            e.printStackTrace();
            throw new GuliException(20001,"删除视频失败");
        }
    }

    /**
     * 解码阿里云返回的 Base64 JSON 文本。
     */
    private JSONObject decodeBase64Json(String base64Value) {
        if (StrUtil.isBlank(base64Value)) {
            return new JSONObject();
        }
        String jsonText = Base64.decodeStr(base64Value);
        return JSONUtil.parseObj(jsonText);
    }

    /**
     * 兼容大小写键名读取（例如 AccessKeyId/accessKeyId）。
     */
    private String getJsonValue(JSONObject jsonObject, String key) {
        if (jsonObject == null || StrUtil.isBlank(key)) {
            return "";
        }
        String directValue = jsonObject.getStr(key);
        if (StrUtil.isNotBlank(directValue)) {
            return directValue;
        }
        return jsonObject.getStr(StrUtil.lowerFirst(key), "");
    }
}
