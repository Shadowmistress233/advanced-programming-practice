package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Donation;
import com.csu.campusloop.vo.DonationVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 捐赠记录表 Mapper 接口。
 */
public interface DonationMapper {

    Donation selectById(@Param("id") Integer id);

    Donation selectByCertificateNo(@Param("certificateNo") String certificateNo);

    int insert(Donation donation);

    List<DonationVO> selectDonationVOPage(@Param("donorId") Integer donorId,
                                          @Param("clubId") Integer clubId,
                                          @Param("auditStatus") Integer auditStatus);

    int auditReject(@Param("id") Integer id, @Param("clubId") Integer clubId,
                    @Param("auditUser") String auditUser, @Param("auditRemark") String auditRemark);

    int auditApprove(@Param("id") Integer id, @Param("clubId") Integer clubId,
                     @Param("auditUser") String auditUser, @Param("auditRemark") String auditRemark,
                     @Param("certificateNo") String certificateNo);
}
