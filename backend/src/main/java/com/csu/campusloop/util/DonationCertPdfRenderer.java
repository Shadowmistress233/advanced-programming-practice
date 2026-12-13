package com.csu.campusloop.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 渲染 A4 横版电子捐赠凭证，并嵌入指向公开验真接口的二维码。 */
public final class DonationCertPdfRenderer {

    private static final DateTimeFormatter AUDIT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DonationCertPdfRenderer() {
    }

    public static byte[] render(String certNo, String itemTitle, String donorName, String clubName,
                                LocalDateTime auditTime, String verifyBaseUrl)
            throws DocumentException, IOException, WriterException {
        BaseFont chinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        Font titleFont = new Font(chinese, 27, Font.NORMAL, new BaseColor(29, 75, 62));
        Font bodyFont = new Font(chinese, 15);
        Font captionFont = new Font(chinese, 11);
        Image qr = createQr(verifyBaseUrl + "?certificateNo=" + certNo);

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 60, 60, 48, 48);
        PdfWriter.getInstance(document, pdf);
        document.addTitle("电子捐赠凭证");
        document.open();
        try {
            Paragraph title = centered("电子捐赠凭证", titleFont);
            title.setSpacingAfter(28);
            document.add(title);
            document.add(centered("凭证编号：" + certNo, bodyFont));
            document.add(centered("捐赠物品：" + itemTitle, bodyFont));
            document.add(centered("捐赠人：" + donorName, bodyFont));
            document.add(centered("接收社团：" + clubName, bodyFont));
            document.add(centered("审核日期：" + (auditTime == null ? "—" : auditTime.format(AUDIT_DATE)), bodyFont));
            document.add(qr);
            document.add(centered("扫码验真", captionFont));
        } finally {
            document.close();
        }
        return pdf.toByteArray();
    }

    private static Image createQr(String verifyUrl) throws WriterException, IOException, DocumentException {
        BitMatrix matrix = new QRCodeWriter().encode(verifyUrl, BarcodeFormat.QR_CODE, 240, 240);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", png);
        Image image = Image.getInstance(png.toByteArray());
        image.scaleToFit(140, 140);
        image.setAlignment(Element.ALIGN_CENTER);
        image.setSpacingBefore(20);
        return image;
    }

    private static Paragraph centered(String text, Font font) {
        Paragraph paragraph = new Paragraph(text, font);
        paragraph.setAlignment(Element.ALIGN_CENTER);
        paragraph.setSpacingAfter(7);
        return paragraph;
    }
}
