package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.service.FileStorageService;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 外部目录文件存储实现：严格隔离 upload/ 与 certificate/，防御路径穿越与伪造扩展名。
 */
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageServiceImpl.class);
    private static final DateTimeFormatter YM_FMT = DateTimeFormatter.ofPattern("yyyyMM");
    private static final Pattern SAFE_CERT_NO = Pattern.compile("^[A-Za-z0-9_-]{6,32}$");
    private static final int MAX_IMAGE_WIDTH = 1600;
    private static final int MAX_IMAGE_HEIGHT = 1600;

    private final Path uploadRoot;
    private final Path certificateRoot;
    private final long maxImageSize;
    private final Set<String> allowExts;

    public FileStorageServiceImpl(
            @Value("${file.upload.root:/data/campus-loop/upload/}") String uploadRootPath,
            @Value("${file.certificate.root:/data/campus-loop/certificate/}") String certificateRootPath,
            @Value("${file.image.maxSize:2097152}") long maxImageSize,
            @Value("${file.image.allowExt:jpg,jpeg,png,webp}") String allowExtCsv) {
        this.uploadRoot = Paths.get(uploadRootPath).toAbsolutePath().normalize();
        this.certificateRoot = Paths.get(certificateRootPath).toAbsolutePath().normalize();
        this.maxImageSize = maxImageSize;
        this.allowExts = new HashSet<>();
        for (String ext : allowExtCsv.split(",")) {
            String trimmed = ext.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty()) {
                this.allowExts.add(trimmed);
            }
        }
    }

    @Override
    public String saveItemImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.INVALID_IMAGE, "上传图片不能为空");
        }
        if (file.getSize() > maxImageSize) {
            throw new BizException(ErrorCode.INVALID_IMAGE, "单张图片大小不能超过 2MB");
        }

        String originalName = file.getOriginalFilename();
        String ext = extractExtension(originalName);
        if (!allowExts.contains(ext)) {
            throw new BizException(ErrorCode.INVALID_IMAGE, "仅支持 JPG / PNG / WebP 格式图片");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new BizException(ErrorCode.INVALID_IMAGE, "读取上传图片失败");
        }
        if (!matchesImageMagic(bytes, ext)) {
            throw new BizException(ErrorCode.INVALID_IMAGE, "图片文件内容与扩展名不匹配");
        }

        String monthDir = LocalDate.now().format(YM_FMT);
        String targetExt = "jpeg".equals(ext) ? "jpg" : ext;
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + targetExt;
        Path targetDir = uploadRoot.resolve(monthDir).normalize();
        Path targetFile = targetDir.resolve(fileName).normalize();
        if (!targetFile.startsWith(uploadRoot)) {
            throw new BizException(ErrorCode.INVALID_IMAGE, "非法存储路径");
        }

        try {
            Files.createDirectories(targetDir);
            if ("webp".equals(targetExt)) {
                // 标准 ImageIO 默认不含 WebP 编码器，已通过魔数校验后直接落盘保存
                Files.write(targetFile, bytes);
            } else {
                Thumbnails.of(new ByteArrayInputStream(bytes))
                        .size(MAX_IMAGE_WIDTH, MAX_IMAGE_HEIGHT)
                        .keepAspectRatio(true)
                        .outputQuality(0.85)
                        .toFile(targetFile.toFile());
            }
            return "/upload/" + monthDir + "/" + fileName;
        } catch (IOException ex) {
            log.error("Failed to save item image to {}", targetFile, ex);
            throw new BizException(ErrorCode.SYSTEM_ERROR, "图片保存失败，请检查外部存储目录权限");
        }
    }

    @Override
    public void deleteQuietly(List<String> relativeUrls) {
        if (relativeUrls == null || relativeUrls.isEmpty()) {
            return;
        }
        for (String url : relativeUrls) {
            if (url == null || !url.startsWith("/upload/")) {
                continue;
            }
            String subPath = url.substring("/upload/".length());
            Path filePath = uploadRoot.resolve(subPath).normalize();
            if (filePath.startsWith(uploadRoot)) {
                try {
                    Files.deleteIfExists(filePath);
                } catch (IOException ex) {
                    log.warn("Failed to cleanup orphan image {}: {}", filePath, ex.getMessage());
                }
            }
        }
    }

    @Override
    public void saveCertificate(String certNo, byte[] pdfBytes) {
        Path targetFile = resolveCertificatePath(certNo);
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new BizException(ErrorCode.DEPENDENCY_UNAVAILABLE, "生成的凭证 PDF 内容为空");
        }
        Path targetDir = targetFile.getParent();
        Path tmp = null;
        try {
            Files.createDirectories(targetDir);
            tmp = Files.createTempFile(targetDir, certNo + "-", ".tmp");
            Files.write(tmp, pdfBytes);
            Files.move(tmp, targetFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            log.error("Failed to save certificate {}", certNo, ex);
            throw new BizException(ErrorCode.DEPENDENCY_UNAVAILABLE, "电子捐赠凭证存储失败");
        } finally {
            if (tmp != null) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ex) {
                    log.warn("Failed to clean up temporary certificate {}", certNo, ex);
                }
            }
        }
    }

    @Override
    public boolean existsCertificate(String certNo) {
        return Files.isRegularFile(resolveCertificatePath(certNo), LinkOption.NOFOLLOW_LINKS);
    }

    @Override
    public void readCertificateStream(String certNo, OutputStream out) {
        Path targetFile = resolveCertificatePath(certNo);
        if (!Files.isRegularFile(targetFile, LinkOption.NOFOLLOW_LINKS)) {
            throw new BizException(ErrorCode.INVALID_STATE, "电子捐赠凭证文件不存在");
        }
        try (InputStream in = Files.newInputStream(targetFile, LinkOption.NOFOLLOW_LINKS)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();
        } catch (IOException ex) {
            log.error("Error streaming certificate {}: {}", certNo, ex.getMessage());
            throw new BizException(ErrorCode.DEPENDENCY_UNAVAILABLE, "凭证流式读取失败");
        }
    }

    private Path resolveCertificatePath(String certNo) {
        validateCertNo(certNo);
        Path targetFile = certificateRoot.resolve(extractCertMonth(certNo)).resolve(certNo + ".pdf").normalize();
        if (!targetFile.startsWith(certificateRoot)) {
            throw new BizException(ErrorCode.FORBIDDEN, "非法凭证路径");
        }
        return targetFile;
    }

    private void validateCertNo(String certNo) {
        if (certNo == null || !SAFE_CERT_NO.matcher(certNo).matches()) {
            throw new BizException(ErrorCode.INVALID_STATE, "无效的凭证编号");
        }
    }

    private String extractCertMonth(String certNo) {
        // 标准凭证号如 CLD202612XXXX，提取中间 6 位年月；否则归入当前年月
        if (certNo.length() >= 9 && certNo.startsWith("CLD")) {
            String candidate = certNo.substring(3, 9);
            if (candidate.matches("\\d{6}")) {
                return candidate;
            }
        }
        return LocalDate.now().format(YM_FMT);
    }

    private String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private boolean matchesImageMagic(byte[] bytes, String ext) {
        if (bytes == null || bytes.length < 12) {
            return false;
        }
        if ("jpg".equals(ext) || "jpeg".equals(ext)) {
            return (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
        }
        if ("png".equals(ext)) {
            byte[] pngMagic = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
            return Arrays.equals(Arrays.copyOf(bytes, 8), pngMagic);
        }
        if ("webp".equals(ext)) {
            return bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                    && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
        }
        return false;
    }
}
