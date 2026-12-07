package com.csu.campusloop.service;

import com.csu.campusloop.dto.DonationApplyDTO;
import com.csu.campusloop.dto.DonationAuditDTO;
import com.csu.campusloop.dto.DonationQuery;
import com.csu.campusloop.vo.DonationApplyVO;
import com.csu.campusloop.vo.DonationAuditVO;
import com.csu.campusloop.vo.DonationVO;
import com.csu.campusloop.vo.DonationVerifyVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;

public interface DonationService {

    DonationApplyVO apply(DonationApplyDTO dto, LoginUser current);

    PageResult<DonationVO> page(DonationQuery query, LoginUser current);

    DonationAuditVO audit(Integer id, DonationAuditDTO dto, LoginUser current, String verifyBaseUrl);

    String prepareCertificateForDownload(Integer id, LoginUser current, String verifyBaseUrl);

    DonationVerifyVO verifyCertificate(String certificateNo);
}
