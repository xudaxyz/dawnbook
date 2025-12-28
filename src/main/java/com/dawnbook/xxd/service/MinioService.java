package com.dawnbook.xxd.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * Minio文件存储服务接口
 * 定义文件上传、删除、获取URL等功能
 */
public interface MinioService {
    
    /**
     * 上传文件到Minio
     * @param file 要上传的文件
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String bucketName, String objectName);
    
    /**
     * 上传文件到Minio(使用默认桶)
     * @param file 要上传的文件
     * @param objectName 对象名称
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String objectName);
    
    /**
     * 上传InputStream到Minio
     * @param inputStream 文件输入流
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @param contentType 文件内容类型
     * @param size 文件大小
     * @return 文件访问URL
     */
    String uploadFile(InputStream inputStream, String bucketName, String objectName, String contentType, long size);
    
    /**
     * 删除Minio中的文件
     * @param bucketName 桶名称
     * @param objectName 对象名称
     */
    void deleteFile(String bucketName, String objectName);
    
    /**
     * 删除Minio中的文件(使用默认桶)
     * @param objectName 对象名称
     */
    void deleteFile(String objectName);
    
    /**
     * 获取文件访问URL
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @param expiry 过期时间(秒)
     * @return 预签名URL
     */
    String getPreSignedUrl(String bucketName, String objectName, long expiry);
    
    /**
     * 获取文件访问URL(使用默认桶和默认过期时间)
     * @param objectName 对象名称
     * @return 预签名URL
     */
    String getPreSignedUrl(String objectName);
    
    /**
     * 检查桶是否存在
     * @param bucketName 桶名称
     * @return 存在返回true, 否则返回false
     */
    boolean bucketExists(String bucketName);
    
    /**
     * 创建桶
     * @param bucketName 桶名称
     */
    void createBucket(String bucketName);
    
    /**
     * 获取文件信息
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @return 文件大小(字节)
     */
    long getFileSize(String bucketName, String objectName);
    
    /**
     * 获取文件内容类型
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @return 文件内容类型
     */
    String getContentType(String bucketName, String objectName);
}