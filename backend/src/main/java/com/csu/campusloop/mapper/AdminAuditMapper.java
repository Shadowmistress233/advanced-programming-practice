package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.*;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface AdminAuditMapper {
    List<Item> pending(@Param("campus") String campus, @Param("categoryId") Integer categoryId);
    Item lockItem(Integer id);
    Report lockReport(Integer id);
    List<Report> reports(@Param("status") Integer status, @Param("type") String type);
    int closeReport(@Param("id") Integer id, @Param("status") int status, @Param("admin") String admin);
    int disableAccount(Integer id);
    CreditLog lockCredit(Integer id);
    Integer existingRefund(@Param("id") Integer id, @Param("userId") Integer userId);
    Integer timeoutCounterparty(@Param("id") Integer id, @Param("payer") Integer payer);
    void restrictPublishing(@Param("actor") Integer actor, @Param("name") String name, @Param("target") Integer target);
    Integer publishingRestriction(Integer target);
    Category lockCategory(Integer id);
    List<Category> categories();
    int deleteCategory(Integer id);
}
