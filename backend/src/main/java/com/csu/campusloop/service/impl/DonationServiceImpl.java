package com.csu.campusloop.service.impl;

import com.csu.campusloop.aspect.OperLogAspect;
import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.DonationApplyDTO;
import com.csu.campusloop.dto.DonationAuditDTO;
import com.csu.campusloop.dto.DonationQuery;
import com.csu.campusloop.entity.Donation;
import com.csu.campusloop.entity.Item;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.mapper.DonationMapper;
import com.csu.campusloop.mapper.ItemMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.service.CreditService;
import com.csu.campusloop.service.DonationService;
import com.csu.campusloop.service.FileStorageService;
import com.csu.campusloop.service.ItemService;
import com.csu.campusloop.service.NotifyService;
import com.csu.campusloop.util.DonationCertPdfRenderer;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.util.SensitiveWordUtil;
import com.csu.campusloop.vo.DonationApplyVO;
import com.csu.campusloop.vo.DonationAuditVO;
import com.csu.campusloop.vo.DonationVO;
import com.csu.campusloop.vo.DonationVerifyVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class DonationServiceImpl implements DonationService {

    private static final Logger log = LoggerFactory.getLogger(DonationServiceImpl.class);
    private static final String CERT_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CERT_SUFFIX_LENGTH = 8;
    private static final int MAX_CERT_RETRIES = 3;
    private static final Pattern CERT_FORMAT = Pattern.compile("^CLD\\d{6}[A-HJ-NP-Z2-9]{8}$");
    private static final SecureRandom CERT_RANDOM = new SecureRandom();
    private static final DateTimeFormatter CERT_MONTH = DateTimeFormatter.ofPattern("yyyyMM");

    private final DonationMapper donationMapper;
    private final ItemMapper itemMapper;
    private final UserMapper userMapper;
    private final ItemService itemService;
    private final CreditService creditService;
    private final NotifyService notifyService;
    private final FileStorageService fileStorageService;

    public DonationServiceImpl(DonationMapper donationMapper, ItemMapper itemMapper, UserMapper userMapper,
                               ItemService itemService, CreditService creditService, NotifyService notifyService,
                               FileStorageService fileStorageService) {
        this.donationMapper = donationMapper;
        this.itemMapper = itemMapper;
        this.userMapper = userMapper;
        this.itemService = itemService;
        this.creditService = creditService;
        this.notifyService = notifyService;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DonationApplyVO apply(DonationApplyDTO dto, LoginUser current) {
        PermissionUtil.checkAuthenticatedStudent(current);
        User club = userMapper.selectById(dto.getClubId());
        if (club == null || !"club".equals(club.getRole()) || !Integer.valueOf(1).equals(club.getStatus())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "目标公益社团无效");
        }

        String remark = stripRemark(dto.getRemark());
        if (SensitiveWordUtil.contains(remark)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "捐赠备注包含敏感词");
        }
        Item item = itemMapper.selectById(dto.getItemId());
        if (item == null || Integer.valueOf(1).equals(item.getIsDeleted())
                || !current.getUserId().equals(item.getOwnerId()) || !Integer.valueOf(1).equals(item.getStatus())) {
            throw new BizException(ErrorCode.ITEM_NOT_DONATABLE, "仅本人名下在售物品支持发起快捐");
        }
        if (itemService.changeStatus(dto.getItemId(), 1, 2) != 1) {
            throw new BizException(ErrorCode.ITEM_ALREADY_LOCKED);
        }

        Donation donation = new Donation();
        donation.setItemId(dto.getItemId());
        donation.setDonorId(current.getUserId());
        donation.setClubId(dto.getClubId());
        donation.setAuditStatus(0);
        donation.setAuditRemark(remark);
        donationMapper.insert(donation);

        OperLogAspect.appendDetail("donationId=" + donation.getId());
        notifyService.sendAfterCommit(dto.getClubId(), "收到新的闲置快捐申请",
                "捐赠申请 #" + donation.getId() + " 等待审核。", "audit");
        return new DonationApplyVO(donation.getId(), 0);
    }

    @Override
    public PageResult<DonationVO> page(DonationQuery query, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        Integer auditStatus = query.getAuditStatus();
        if (auditStatus != null && (auditStatus < 0 || auditStatus > 2)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "审核状态须为 0、1 或 2");
        }
        PermissionUtil.checkRole(current, "student", "club", "admin");

        Integer donorId = null;
        Integer effectiveClubId = query.getClubId();
        if ("student".equals(current.getRole())) {
            donorId = current.getUserId();
        } else if ("club".equals(current.getRole())) {
            if (effectiveClubId != null && !current.getUserId().equals(effectiveClubId)) {
                throw new BizException(ErrorCode.FORBIDDEN);
            }
            effectiveClubId = current.getUserId();
        }

        PageHelper.startPage(query.getNormalizedPage(), query.getNormalizedPageSize());
        List<DonationVO> rows = donationMapper.selectDonationVOPage(donorId, effectiveClubId, auditStatus);
        return PageResult.from(new PageInfo<>(rows), rows);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DonationAuditVO audit(Integer id, DonationAuditDTO dto, LoginUser current, String verifyBaseUrl) {
        PermissionUtil.checkRole(current, "club");
        Donation donation = requireDonation(id);
        if (!current.getUserId().equals(donation.getClubId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }

        String remark = stripRemark(dto.getAuditRemark());
        if (!dto.getPass()) {
            return reject(donation, current, remark);
        }

        String certNo = approveWithCertificate(id, current, remark);
        if (itemService.changeStatus(donation.getItemId(), 2, 3) != 1) {
            throw new BizException(ErrorCode.INVALID_STATE);
        }
        creditService.changeScoreByRule(donation.getDonorId(), "donation", id, "公益捐赠审核通过");
        renderAfterCommit(id, certNo, verifyBaseUrl);
        OperLogAspect.appendDetail("donationId=" + id + ", auditStatus=1");
        notifyService.sendAfterCommit(donation.getDonorId(), "闲置快捐审核通过",
                "捐赠申请 #" + id + " 已通过审核，可下载电子捐赠凭证。", "audit");
        return new DonationAuditVO(id, 1, certNo);
    }

    private DonationAuditVO reject(Donation donation, LoginUser current, String remark) {
        if (remark == null || remark.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "驳回捐赠必须填写原因");
        }
        Integer id = donation.getId();
        if (donationMapper.auditReject(id, current.getUserId(), current.getUsername(), remark) != 1
                || itemService.changeStatus(donation.getItemId(), 2, 1) != 1) {
            throw new BizException(ErrorCode.INVALID_STATE);
        }
        OperLogAspect.appendDetail("donationId=" + id + ", auditStatus=2");
        notifyService.sendAfterCommit(donation.getDonorId(), "闲置快捐申请已驳回",
                "捐赠申请 #" + id + " 未通过审核。原因：" + remark, "audit");
        return new DonationAuditVO(id, 2, null);
    }

    private String approveWithCertificate(Integer id, LoginUser current, String remark) {
        for (int retries = 0; ; retries++) {
            String certNo = nextCertificateNo();
            try {
                if (donationMapper.auditApprove(id, current.getUserId(), current.getUsername(), remark, certNo) != 1) {
                    throw new BizException(ErrorCode.INVALID_STATE);
                }
                return certNo;
            } catch (DuplicateKeyException ex) {
                if (retries == MAX_CERT_RETRIES) {
                    throw ex;
                }
            }
        }
    }

    private void renderAfterCommit(Integer id, String certNo, String verifyBaseUrl) {
        Runnable render = () -> {
            try {
                if (!fileStorageService.existsCertificate(certNo)) {
                    renderAndSave(requireDonation(id), verifyBaseUrl);
                }
            } catch (Throwable failure) {
                log.error("Failed to generate donation certificate after commit, donationId={}", id, failure);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    render.run();
                }
            });
        } else {
            render.run();
        }
    }

    @Override
    public String prepareCertificateForDownload(Integer id, LoginUser current, String verifyBaseUrl) {
        PermissionUtil.checkLoggedIn(current);
        Donation donation = requireDonation(id);
        Integer userId = current.getUserId();
        if (!userId.equals(donation.getDonorId())
                && !("club".equals(current.getRole()) && userId.equals(donation.getClubId()))) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        String certNo = donation.getCertificateNo();
        if (!Integer.valueOf(1).equals(donation.getAuditStatus()) || certNo == null || certNo.isBlank()) {
            throw new BizException(ErrorCode.INVALID_STATE);
        }

        try {
            if (!fileStorageService.existsCertificate(certNo)) {
                renderAndSave(donation, verifyBaseUrl);
            }
        } catch (Exception | LinkageError ex) {
            log.error("Failed to prepare donation certificate, donationId={}", id, ex);
            throw new BizException(ErrorCode.DEPENDENCY_UNAVAILABLE, "电子凭证生成失败，请稍后重试");
        }
        return certNo;
    }

    @Override
    public DonationVerifyVO verifyCertificate(String certificateNo) {
        if (certificateNo == null || !CERT_FORMAT.matcher(certificateNo).matches()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "凭证编号格式无效");
        }
        Donation donation = donationMapper.selectByCertificateNo(certificateNo);
        if (donation == null || !Integer.valueOf(1).equals(donation.getAuditStatus())) {
            throw new BizException(ErrorCode.INVALID_STATE, "凭证编号无效或未生效");
        }
        User donor = userMapper.selectById(donation.getDonorId());
        User club = userMapper.selectById(donation.getClubId());
        return new DonationVerifyVO(donation.getCertificateNo(), itemTitle(donation), PermissionUtil.displayName(club),
                maskName(donor == null ? null : donor.getRealName()), donation.getAuditTime(), true);
    }

    private void renderAndSave(Donation donation, String verifyBaseUrl) throws Exception {
        User donor = userMapper.selectById(donation.getDonorId());
        User club = userMapper.selectById(donation.getClubId());
        String certNo = donation.getCertificateNo();
        byte[] pdf = DonationCertPdfRenderer.render(certNo, itemTitle(donation), PermissionUtil.displayName(donor),
                PermissionUtil.displayName(club), donation.getAuditTime(), verifyBaseUrl);
        fileStorageService.saveCertificate(certNo, pdf);
    }

    private String itemTitle(Donation donation) {
        Item item = itemMapper.selectById(donation.getItemId());
        return item == null ? "" : item.getTitle();
    }

    private Donation requireDonation(Integer id) {
        Donation donation = donationMapper.selectById(id);
        if (donation == null) {
            throw new BizException(ErrorCode.INVALID_STATE);
        }
        return donation;
    }

    private static String nextCertificateNo() {
        StringBuilder certNo = new StringBuilder("CLD").append(LocalDate.now().format(CERT_MONTH));
        for (int i = 0; i < CERT_SUFFIX_LENGTH; i++) {
            certNo.append(CERT_ALPHABET.charAt(CERT_RANDOM.nextInt(CERT_ALPHABET.length())));
        }
        return certNo.toString();
    }

    static String maskName(String name) {
        String stripped = name == null ? "" : name.strip();
        return stripped.isEmpty() ? "**" : stripped.substring(0, stripped.offsetByCodePoints(0, 1)) + "**";
    }

    private static String stripRemark(String remark) {
        return remark == null ? null : remark.strip();
    }
}
