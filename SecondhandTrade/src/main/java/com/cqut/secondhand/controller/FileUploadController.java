package com.cqut.secondhand.controller;

import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传：校验图片 MIME，写入本地目录并返回可访问路径。
 */
@RestController
@RequestMapping("/api/upload")
@Tag(name = "文件上传", description = "图片等资源上传")
public class FileUploadController {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );
    private static final Set<String> ALLOWED_MEDIA_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "video/mp4", "video/webm", "video/quicktime"
    );

    @Value("${app.upload.base-dir:uploads}")
    private String uploadBaseDir;

    @PostMapping("/image")
    @Operation(summary = "上传图片", description = "jpg/png/gif/webp，单文件最大见 spring.servlet.multipart.max-file-size")
    public ResultVO<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultVO.unauthorized("请先登录");
        }
        if (file == null || file.isEmpty()) {
            return ResultVO.badRequest("请选择文件");
        }
        String ct = file.getContentType();
        if (ct == null) {
            return ResultVO.badRequest("无法识别文件类型");
        }
        ct = ct.toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(ct)) {
            return ResultVO.badRequest("仅支持 jpg、png、gif、webp 图片");
        }

        String ext = extensionForMime(ct);
        LocalDate d = LocalDate.now();
        String relative = String.format("%d/%02d/%02d/%s%s",
                d.getYear(), d.getMonthValue(), d.getDayOfMonth(), UUID.randomUUID(), ext);

        Path root = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path dest = root.resolve(relative).normalize();
        if (!dest.startsWith(root)) {
            return ResultVO.badRequest("非法路径");
        }

        try {
            Files.createDirectories(dest.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            return ResultVO.internalError("保存文件失败");
        }

        String url = "/uploads/" + relative.replace('\\', '/');
        Map<String, String> data = new HashMap<>();
        data.put("url", url);
        return ResultVO.success(data);
    }

    @PostMapping("/media")
    @Operation(summary = "上传图片或视频", description = "支持 jpg/png/gif/webp/mp4/webm/mov")
    public ResultVO<Map<String, String>> uploadMedia(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        if (file == null || file.isEmpty()) return ResultVO.badRequest("请选择文件");
        String ct = file.getContentType();
        if (ct == null) return ResultVO.badRequest("无法识别文件类型");
        ct = ct.toLowerCase(Locale.ROOT);
        if (!ALLOWED_MEDIA_TYPES.contains(ct)) {
            return ResultVO.badRequest("仅支持图片或 mp4/webm/mov 视频");
        }

        String ext = extensionForMime(ct);
        LocalDate d = LocalDate.now();
        String relative = String.format("%d/%02d/%02d/%s%s",
                d.getYear(), d.getMonthValue(), d.getDayOfMonth(), UUID.randomUUID(), ext);
        Path root = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path dest = root.resolve(relative).normalize();
        if (!dest.startsWith(root)) return ResultVO.badRequest("非法路径");

        try {
            Files.createDirectories(dest.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            return ResultVO.internalError("保存文件失败");
        }

        String url = "/uploads/" + relative.replace('\\', '/');
        Map<String, String> data = new HashMap<>();
        data.put("url", url);
        data.put("contentType", ct);
        return ResultVO.success(data);
    }

    private static String extensionForMime(String ct) {
        switch (ct) {
            case "image/jpeg":
                return ".jpg";
            case "image/png":
                return ".png";
            case "image/gif":
                return ".gif";
            case "image/webp":
                return ".webp";
            case "video/mp4":
                return ".mp4";
            case "video/webm":
                return ".webm";
            case "video/quicktime":
                return ".mov";
            default:
                return ".bin";
        }
    }
}
