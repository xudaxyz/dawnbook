package com.dawnbook.xxd.service.impl;

import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.config.MinioProperties;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.service.MinioService;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.TimeUnit;

/**
 * Minio文件存储服务实现类
 * 实现文件上传、删除、获取URL等功能
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class MinioServiceImpl implements MinioService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    @Override
    public String uploadFile(MultipartFile file, String bucketName, String objectName) {
        InputStream inputStream = null;
        try {
            // 检查桶是否存在, 不存在则创建
            ensureBucketExists(bucketName);

            // 获取文件输入流
            inputStream = file.getInputStream();

            // 获取文件内容类型
            String contentType = file.getContentType();
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(contentType)
                            .build()
            );

            log.info("文件上传成功, 桶：{}, 对象：{}", bucketName, objectName);

            // 返回文件路径, 而不是预签名URL, 避免URL过长导致数据库存储问题
            return objectName;
        } catch (Exception e) {
            log.error("文件上传失败, 桶：{}, 对象：{}, 错误：{}", bucketName, objectName, e.getMessage(), e);
            throw new BusinessException(ResponseCode.FILE_UPLOAD_FAILED);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.error("关闭文件输入流失败", e);
                }
            }
        }
    }

    @Override
    public String uploadFile(MultipartFile file, String objectName) {
        return uploadFile(file, minioProperties.getBucketName(), objectName);
    }

    @Override
    public String uploadFile(InputStream inputStream, String bucketName, String objectName, String contentType, long size) {
        try {
            // 检查桶是否存在, 不存在则创建
            ensureBucketExists(bucketName);

            // 如果contentType为null, 设置默认值
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, size, -1)
                            .contentType(contentType)
                            .build()
            );

            log.info("文件流上传成功, 桶：{}, 对象：{}", bucketName, objectName);

            // 返回文件路径, 而不是预签名URL, 避免URL过长导致数据库存储问题
            return objectName;
        } catch (Exception e) {
            log.error("文件上传失败, 桶：{}, 对象：{}, 错误：{}", bucketName, objectName, e.getMessage(), e);
            throw new BusinessException(ResponseCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public void deleteFile(String bucketName, String objectName) {
        try {
            // 检查桶是否存在
            if (!bucketExists(bucketName)) {
                log.warn("桶不存在, 跳过删除操作：{}", bucketName);
                return;
            }

            String fileName = extractFilePath(bucketName, objectName);

            // 删除文件
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );

            log.info("文件删除成功, 桶：{}, 对象：{}", bucketName, fileName);
        } catch (Exception e) {
            log.error("文件删除失败, 桶：{}, 对象：{}, 错误：{}", bucketName, objectName, e.getMessage(), e);
            throw new BusinessException(ResponseCode.FILE_DELETE_FAILED);
        }
    }

    @Override
    public void deleteFile(String objectName) {
        deleteFile(minioProperties.getBucketName(), objectName);
    }

    @Override
    public String getPreSignedUrl(String bucketName, String objectName, long expiry) {
        try {
            // 检查桶是否存在
            if (!bucketExists(bucketName)) {
                log.warn("桶不存在, 无法生成URL：{}", bucketName);
                return null;
            }

            // 生成预签名URL
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(Math.toIntExact(expiry), TimeUnit.SECONDS)
                            .build()
            );

            log.info("生成预签名URL成功, 桶：{}, 对象：{}, URL：{}", bucketName, objectName, url);
            return url;
        } catch (Exception e) {
            log.error("生成预签名URL失败, 桶：{}, 对象：{}, 错误：{}", bucketName, objectName, e.getMessage(), e);
            throw new BusinessException(ResponseCode.FILE_URL_FAILED);
        }
    }

    @Override
    public String getPreSignedUrl(String objectName) {
        return getPreSignedUrl(minioProperties.getBucketName(), objectName, minioProperties.getPreSignedUrlExpiry());
    }

    @Override
    public boolean bucketExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder()
                            .bucket(bucketName)
                            .build()
            );
            log.debug("检查桶是否存在：{}, 结果：{}", bucketName, exists);
            return exists;
        } catch (Exception e) {
            log.error("检查桶是否存在失败, 桶：{}, 错误：{}", bucketName, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public void createBucket(String bucketName) {
        try {
            // 检查桶是否已存在
            if (bucketExists(bucketName)) {
                log.debug("桶已存在, 跳过创建：{}", bucketName);
                return;
            }

            // 创建桶
            minioClient.makeBucket(
                    MakeBucketArgs.builder()
                            .bucket(bucketName)
                            .region(minioProperties.getRegion())
                            .build()
            );

            log.info("桶创建成功：{}", bucketName);
        } catch (Exception e) {
            log.error("桶创建失败, 桶：{}, 错误：{}", bucketName, e.getMessage(), e);
            throw new BusinessException(ResponseCode.BUSINESS_ERROR);
        }
    }

    @Override
    public long getFileSize(String bucketName, String objectName) {
        try {
            // 获取文件元数据
            StatObjectResponse stat = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );

            log.debug("获取文件大小成功, 桶：{}, 对象：{}, 大小：{}", bucketName, objectName, stat.size());
            return stat.size();
        } catch (Exception e) {
            log.error("获取文件大小失败, 桶：{}, 对象：{}, 错误：{}", bucketName, objectName, e.getMessage(), e);
            return -1;
        }
    }

    @Override
    public String getContentType(String bucketName, String objectName) {
        try {
            // 获取文件元数据
            StatObjectResponse stat = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );

            log.debug("获取文件内容类型成功, 桶：{}, 对象：{}, 类型：{}", bucketName, objectName, stat.contentType());
            return stat.contentType();
        } catch (Exception e) {
            log.error("获取文件内容类型失败, 桶：{}, 对象：{}, 错误：{}", bucketName, objectName, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 确保桶存在, 不存在则创建
     *
     * @param bucketName 桶名称
     */
    private void ensureBucketExists(String bucketName) {
        if (!bucketExists(bucketName)) {
            createBucket(bucketName);
        }
    }

    /**
     * 获取文件路径
     *
     * @param bucketName 桶名称
     * @param filePath   文件路径
     * @return 文件路径
     */
    private static String extractFilePath(String bucketName, String filePath) {
        try {
            URI uri = new URI(filePath);
            String path = uri.getPath();

            path = path.startsWith("/") ? path.substring(1) : path;

            String bucketPrefix = bucketName + "/";
            int bucketIndex = path.indexOf(bucketPrefix);

            if (bucketIndex == -1) {
                throw new IllegalArgumentException("存储桶名称 '" + bucketName + "' 在路径中未找到: " + path);
            }

            String objectPath = path.substring(bucketIndex + bucketPrefix.length());

            if (objectPath.isEmpty()) {
                throw new IllegalArgumentException("对象路径为空, URL 格式不正确: " + filePath);
            }

            return objectPath;
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("无效的 URL 格式: " + filePath, e);
        }
    }

}