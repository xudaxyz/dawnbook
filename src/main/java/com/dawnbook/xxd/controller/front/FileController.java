package com.dawnbook.xxd.controller.front;

import com.dawnbook.xxd.annotation.CurrentUser;
import com.dawnbook.xxd.annotation.RequireAuth;
import com.dawnbook.xxd.common.ResponseCode;
import com.dawnbook.xxd.common.Result;
import com.dawnbook.xxd.config.MinioProperties;
import com.dawnbook.xxd.constant.UserRoleConstant;
import com.dawnbook.xxd.entity.model.User;
import com.dawnbook.xxd.exception.BusinessException;
import com.dawnbook.xxd.service.MinioService;
import com.dawnbook.xxd.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * 前台文件控制器
 * 处理文件上传、获取URL等请求
 */
@Tag(name = "文件管理", description = "提供文件上传、获取URL等功能")
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/file")
public class FileController {

    private final MinioService minioService;
    private final UserService userService;
    private final MinioProperties minioProperties;

    /**
     * 上传用户头像
     * @param file 头像文件
     * @param currentUser 当前登录用户
     * @return 上传结果
     */
    @Operation(summary = "上传用户头像", description = "上传用户头像并更新用户信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "头像上传成功",
                    content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "401", description = "用户未登录"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireAuth
    public Result<User> uploadAvatar(
            @Parameter(description = "头像文件", required = true, content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
            @RequestPart("file") MultipartFile file,
            @CurrentUser User currentUser) {

        try {
            userService.uploadAvatar(currentUser.getId(), file);
            // 从数据库重新获取最新的用户信息
            User updatedUser = userService.getUserById(currentUser.getId());
            if (updatedUser != null) {
                updatedUser.setPassword(null); // 不返回密码
                return Result.success(updatedUser);
            }
            return Result.error(ResponseCode.USER_NOT_FOUND);
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("头像上传失败：{}", e.getMessage(), e);
            return Result.error(ResponseCode.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * 上传通用文件
     * @param file 要上传的文件
     * @param currentUser 当前登录用户
     * @return 上传结果
     */
    @Operation(summary = "上传通用文件", description = "上传任意类型文件到Minio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "文件上传成功",
                    content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "401", description = "用户未登录"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireAuth
    public Result<String> uploadFile(
            @Parameter(description = "要上传的文件", required = true, content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
            @RequestPart("file") MultipartFile file,
            @CurrentUser User currentUser) {

        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                return Result.error(ResponseCode.FILE_EMPTY);
            }

            // 检查文件大小, 限制为10MB
            if (file.getSize() > 10 * 1024 * 1024) {
                return Result.error(ResponseCode.FILE_TOO_LARGE);
            }

            // 生成唯一的文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".file";
            String objectName = "files/" + UUID.randomUUID() + fileExtension;

            // 上传文件到Minio
            String fileUrl = minioService.uploadFile(file, objectName);

            log.info("文件上传成功：{}, 上传者：{}", fileUrl, currentUser.getUsername());
            return Result.success(fileUrl);
        } catch (Exception e) {
            log.error("文件上传失败：{}", e.getMessage(), e);
            return Result.error(ResponseCode.FILE_UPLOAD_FAILED);
        }
    }

    /**
     * 获取文件预签名URL
     * @param objectName 对象名称
     * @param expiry 过期时间(秒)
     * @param currentUser 当前登录用户
     * @return 预签名URL
     */
    @GetMapping("/preSigned-url")
    @RequireAuth
    public Result<String> getPreSignedUrl(
            @RequestParam String objectName,
            @RequestParam(required = false) Long expiry,
            @CurrentUser User currentUser) {

        try {
            String url;
            if (expiry != null) {
                url = minioService.getPreSignedUrl(minioProperties.getBucketName(), objectName, expiry);
            } else {
                url = minioService.getPreSignedUrl(objectName);
            }

            log.info("获取文件预签名URL成功：{}, 请求者：{}", url, currentUser.getUsername());
            return Result.success(url);
        } catch (Exception e) {
            log.error("获取文件预签名URL失败：{}", e.getMessage(), e);
            return Result.error(ResponseCode.FILE_URL_FAILED);
        }
    }

    /**
     * 删除文件
     * @param objectName 对象名称
     * @param currentUser 当前登录用户
     * @return 删除结果
     */
    @Operation(summary = "删除文件", description = "删除Minio中的文件")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "文件删除成功",
                    content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "401", description = "用户未登录"),
            @ApiResponse(responseCode = "403", description = "没有权限删除该文件"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @DeleteMapping("/{objectName}")
    @RequireAuth
    public Result<?> deleteFile(
            @Parameter(description = "对象名称", required = true, example = "avatars/123456.jpg")
            @PathVariable String objectName,
            @CurrentUser User currentUser) {

        try {
            // 只有管理员或文件所有者可以删除文件
            if (!UserRoleConstant.ADMIN.equals(currentUser.getRole())) {
                // 这里可以根据业务逻辑判断文件是否属于当前用户
                // 例如, 检查头像是否属于当前用户
                if (objectName.startsWith("avatars/") && currentUser.getAvatar() != null) {
                    if (!currentUser.getAvatar().equals(objectName)) {
                        throw new BusinessException(ResponseCode.FORBIDDEN);
                    }
                }
            }

            minioService.deleteFile(objectName);

            log.info("文件删除成功：{}, 删除者：{}", objectName, currentUser.getUsername());
            return Result.success();
        } catch (Exception e) {
            log.error("文件删除失败：{}", e.getMessage(), e);
            return Result.error(ResponseCode.FILE_DELETE_FAILED);
        }
    }
}