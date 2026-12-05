package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Donation;
import org.apache.ibatis.annotations.Param;

/**
 * 捐赠记录表 Mapper 接口。
 */
public interface DonationMapper {

    Donation selectById(@Param("id") Integer id);

    Donation selectByCertificateNo(@Param("certificateNo") String certificateNo);

    int insert(Donation donation);
}
