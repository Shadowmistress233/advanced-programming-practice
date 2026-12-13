package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.util.DonationCertPdfRenderer;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.ImageRenderInfo;
import com.itextpdf.text.pdf.parser.PdfReaderContentParser;
import com.itextpdf.text.pdf.parser.RenderListener;
import com.itextpdf.text.pdf.parser.TextRenderInfo;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class DonationCertAndMaskTest {

    private static final String CERT_NO = "CLD2026129K4M7X2P";
    private static final String VERIFY_URL = "https://campus.example/campus-loop/api/donations/verify";

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void pdfContainsChineseFieldsAndScannableVerificationUrl() throws Exception {
        byte[] pdf = DonationCertPdfRenderer.render(CERT_NO, "高等数学教材", "林同学", "校园公益社团",
                LocalDateTime.of(2026, 12, 7, 10, 0), VERIFY_URL);

        PdfReader reader = new PdfReader(pdf);
        try {
            assertEquals(1, reader.getNumberOfPages());
            assertTrue(reader.getPageSizeWithRotation(1).getWidth() > reader.getPageSizeWithRotation(1).getHeight());

            StringBuilder pageText = new StringBuilder();
            List<BufferedImage> images = new ArrayList<>();
            new PdfReaderContentParser(reader).processContent(1, new RenderListener() {
                @Override
                public void beginTextBlock() {}

                @Override
                public void endTextBlock() {}

                @Override
                public void renderText(TextRenderInfo info) {
                    pageText.append(info.getText());
                }

                @Override
                public void renderImage(ImageRenderInfo info) {
                    try {
                        images.add(info.getImage().getBufferedImage());
                    } catch (IOException ex) {
                        throw new AssertionError("无法读取凭证内的二维码图像", ex);
                    }
                }
            });
            for (String expected : List.of("电子捐赠凭证", CERT_NO, "高等数学教材", "林同学", "校园公益社团", "2026-12-07")) {
                assertTrue("凭证缺少 " + expected, pageText.toString().contains(expected));
            }
            assertEquals(1, images.size());
            BinaryBitmap qr = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(images.get(0))));
            assertEquals(VERIFY_URL + "?certificateNo=" + CERT_NO, new QRCodeReader().decode(qr).getText());
        } finally {
            reader.close();
        }
    }

    @Test
    public void publicNameMaskKeepsOnlyFirstCodePoint() {
        assertEquals("林**", DonationServiceImpl.maskName("林同学"));
        assertEquals("林**", DonationServiceImpl.maskName("  林  "));
        assertEquals("𠮷**", DonationServiceImpl.maskName("𠮷同学"));
        assertEquals("**", DonationServiceImpl.maskName("　"));
        assertEquals("**", DonationServiceImpl.maskName(null));
    }

    @Test
    public void certificateStorageReplacesAndStreamsCompletePdf() throws Exception {
        Path root = folder.newFolder("certificates").toPath();
        FileStorageServiceImpl storage = new FileStorageServiceImpl(root.toString(), root.toString(), 2097152, "jpg");
        assertFalse(storage.existsCertificate(CERT_NO));

        byte[] first = DonationCertPdfRenderer.render(CERT_NO, "教材", "林同学", "公益社团", null, VERIFY_URL);
        byte[] replacement = DonationCertPdfRenderer.render(CERT_NO, "电脑", "林同学", "公益社团", null, VERIFY_URL);
        storage.saveCertificate(CERT_NO, first);
        storage.saveCertificate(CERT_NO, replacement);

        assertTrue(storage.existsCertificate(CERT_NO));
        ByteArrayOutputStream streamed = new ByteArrayOutputStream();
        storage.readCertificateStream(CERT_NO, streamed);
        assertArrayEquals(replacement, streamed.toByteArray());
        Path month = root.resolve("202612");
        try (var files = Files.list(month)) {
            assertEquals(List.of(month.resolve(CERT_NO + ".pdf")), files.toList());
        }
    }

    @Test
    public void certificateStorageCleansTemporaryFileWhenReplacementFails() throws Exception {
        Path root = folder.newFolder("blocked-certificates").toPath();
        FileStorageServiceImpl storage = new FileStorageServiceImpl(root.toString(), root.toString(), 2097152, "jpg");
        Path month = root.resolve("202612");
        Path blocked = Files.createDirectories(month.resolve(CERT_NO + ".pdf"));
        Files.createFile(blocked.resolve("occupied"));
        byte[] pdf = DonationCertPdfRenderer.render(CERT_NO, "教材", "林同学", "公益社团", null, VERIFY_URL);

        assertFalse(storage.existsCertificate(CERT_NO));
        BizException ex = assertThrows(BizException.class, () -> storage.saveCertificate(CERT_NO, pdf));
        assertEquals(ErrorCode.DEPENDENCY_UNAVAILABLE, ex.getErrorCode());
        try (var files = Files.list(month)) {
            assertEquals(List.of(blocked), files.toList());
        }
    }
}
