package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {

    private static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "webm", "ogg", "mov");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @PostMapping("/video")
    public ApiResponse<UploadResult> uploadVideo(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success("上传成功", saveFile(file, "videos", VIDEO_EXTENSIONS));
    }

    @PostMapping("/image")
    public ApiResponse<UploadResult> uploadImage(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success("上传成功", saveFile(file, "covers", IMAGE_EXTENSIONS));
    }

    private UploadResult saveFile(MultipartFile file, String folder, Set<String> allowedExtensions) {
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = getExtension(originalName);
        if (!allowedExtensions.contains(extension)) {
            throw new RuntimeException("不支持的文件格式");
        }

        String filename = UUID.randomUUID() + "." + extension;
        Path uploadDir = Paths.get("uploads", folder).toAbsolutePath().normalize();
        Path target = uploadDir.resolve(filename);
        try {
            Files.createDirectories(uploadDir);
            file.transferTo(target);
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败");
        }

        return new UploadResult(filename, "/api/uploads/" + folder + "/" + filename);
    }

    private String getExtension(String filename) {
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        return filename.substring(index + 1).toLowerCase();
    }

    public record UploadResult(String filename, String url) {}
}
