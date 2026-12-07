package com.csu.campusloop.controller;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.dto.DonationApplyDTO;
import com.csu.campusloop.dto.DonationAuditDTO;
import com.csu.campusloop.dto.DonationQuery;
import com.csu.campusloop.service.DonationService;
import com.csu.campusloop.service.FileStorageService;
import com.csu.campusloop.vo.DonationApplyVO;
import com.csu.campusloop.vo.DonationAuditVO;
import com.csu.campusloop.vo.DonationVO;
import com.csu.campusloop.vo.DonationVerifyVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.io.IOException;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;
    private final FileStorageService fileStorageService;
    private final String configuredVerifyUrl;

    public DonationController(DonationService donationService, FileStorageService fileStorageService,
                              @Value("${donation.verify.base-url:}") String configuredVerifyUrl) {
        this.donationService = donationService;
        this.fileStorageService = fileStorageService;
        this.configuredVerifyUrl = configuredVerifyUrl.strip();
        if (!this.configuredVerifyUrl.isEmpty()) {
            URI url = URI.create(this.configuredVerifyUrl);
            if (url.getHost() == null || url.getRawUserInfo() != null
                    || url.getRawQuery() != null || url.getRawFragment() != null
                    || !("http".equalsIgnoreCase(url.getScheme()) || "https".equalsIgnoreCase(url.getScheme()))) {
                throw new IllegalArgumentException("donation.verify.base-url 须为不含查询参数的 HTTP(S) 验真地址");
            }
        }
    }

    @OperLog(type = "DONATION_APPLY", desc = "提交闲置快捐申请")
    @PostMapping
    public Result<DonationApplyVO> apply(@Valid @RequestBody DonationApplyDTO dto, HttpSession session) {
        return Result.ok(donationService.apply(dto, currentUser(session)));
    }

    @GetMapping
    public Result<PageResult<DonationVO>> page(DonationQuery query, HttpSession session) {
        return Result.ok(donationService.page(query, currentUser(session)));
    }

    @OperLog(type = "DONATION_AUDIT", desc = "社团审核闲置快捐")
    @PostMapping("/{id}/audit")
    public Result<DonationAuditVO> audit(@PathVariable("id") Integer id, @Valid @RequestBody DonationAuditDTO dto,
                                        HttpServletRequest request, HttpSession session) {
        return Result.ok(donationService.audit(id, dto, currentUser(session), verifyBaseUrl(request)));
    }

    @GetMapping("/{id}/certificate")
    public void downloadCertificate(@PathVariable("id") Integer id, HttpServletRequest request,
                                    HttpSession session, HttpServletResponse response) throws IOException {
        String certNo = donationService.prepareCertificateForDownload(id, currentUser(session), verifyBaseUrl(request));
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + certNo + ".pdf\"");
        try {
            fileStorageService.readCertificateStream(certNo, response.getOutputStream());
        } catch (IOException | RuntimeException ex) {
            if (!response.isCommitted()) {
                response.reset();
            }
            throw ex;
        }
    }

    @GetMapping("/verify")
    public Result<DonationVerifyVO> verify(@RequestParam(name = "certificateNo", required = false) String certificateNo) {
        return Result.ok(donationService.verifyCertificate(certificateNo));
    }

    private static LoginUser currentUser(HttpSession session) {
        return (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
    }

    private String verifyBaseUrl(HttpServletRequest request) {
        if (!configuredVerifyUrl.isEmpty()) {
            return configuredVerifyUrl;
        }
        return ServletUriComponentsBuilder.fromContextPath(request).path("/api/donations/verify").toUriString();
    }
}
