package com.csu.campusloop.service;

import java.io.OutputStream;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 * 外部目录文件存储服务：
 * 1. upload/ 公开物品图片目录（大小、扩展名、魔数校验 + 压缩落盘）；
 * 2. certificate/ 受保护电子捐赠凭证目录（禁止静态映射，仅通过鉴权流式读写）。
 */
public interface FileStorageService {

    /**
     * 校验并保存单张物品实拍图，返回可供前端访问的相对路径（如 /upload/202612/xxx.jpg）。
     */
    String saveItemImage(MultipartFile file);

    /**
     * 事务失败时静默清理本次新上传的孤儿图片文件。
     */
    void deleteQuietly(List<String> relativeUrls);

    /**
     * 保存电子捐赠凭证 PDF 到受保护目录 certificate/yyyyMM/{certNo}.pdf。
     */
    void saveCertificate(String certNo, byte[] pdfBytes);

    /**
     * 检查受保护目录中是否已有可供下载的凭证文件。
     */
    boolean existsCertificate(String certNo);

    /**
     * 流式读取电子捐赠凭证 PDF 到输出流（禁止整文件读入内存）。
     */
    void readCertificateStream(String certNo, OutputStream out);
}
