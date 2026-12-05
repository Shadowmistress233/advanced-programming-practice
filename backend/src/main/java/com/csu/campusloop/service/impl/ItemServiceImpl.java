package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.ItemMineQuery;
import com.csu.campusloop.dto.ItemSaveDTO;
import com.csu.campusloop.entity.Category;
import com.csu.campusloop.entity.Item;
import com.csu.campusloop.entity.ItemImage;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.mapper.CategoryMapper;
import com.csu.campusloop.mapper.ItemImageMapper;
import com.csu.campusloop.mapper.ItemMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.service.FileStorageService;
import com.csu.campusloop.service.ItemService;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.util.RedisHelper;
import com.csu.campusloop.util.RedisKey;
import com.csu.campusloop.util.SensitiveWordUtil;
import com.csu.campusloop.vo.ItemDetailVO;
import com.csu.campusloop.vo.ItemSaveVO;
import com.csu.campusloop.vo.ItemStateVO;
import com.csu.campusloop.vo.ItemVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

/**
 * 闲置物品发布与管理服务实现（模块 02）。
 */
@Service
public class ItemServiceImpl implements ItemService {

    private static final Set<String> VALID_CONDITIONS = new HashSet<>(Arrays.asList("全新", "九成新", "七成新", "可用"));
    private static final BigDecimal MAX_DEFAULT_PRICE = new BigDecimal("50000.00");
    private static final BigDecimal THREE = new BigDecimal("3");
    private static final long TAG_TTL_SECONDS = 30L * 24 * 3600;

    private final ItemMapper itemMapper;
    private final ItemImageMapper itemImageMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final FileStorageService fileStorageService;
    private final RedisHelper redisHelper;

    public ItemServiceImpl(ItemMapper itemMapper,
                           ItemImageMapper itemImageMapper,
                           CategoryMapper categoryMapper,
                           UserMapper userMapper,
                           FileStorageService fileStorageService,
                           RedisHelper redisHelper) {
        this.itemMapper = itemMapper;
        this.itemImageMapper = itemImageMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.fileStorageService = fileStorageService;
        this.redisHelper = redisHelper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItemSaveVO save(ItemSaveDTO dto, List<MultipartFile> images, LoginUser current) {
        PermissionUtil.checkAuthenticatedStudent(current);

        // 1. 按物主行加悲观锁串行化“检查上限 + 占用名额”，防并发突破 3/10 件上限
        User owner = userMapper.selectByIdForUpdate(current.getUserId());
        if (owner == null || !Integer.valueOf(1).equals(owner.getStatus())) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
        int credit = owner.getCreditScore() != null ? owner.getCreditScore() : 100;
        if (credit < 40) {
            throw new BizException(ErrorCode.CREDIT_RESTRICTED, "信用分低于 40 分处于观察期，暂停发布");
        }
        int maxActive = credit < 60 ? 3 : 10;

        // 2. 分类、成色、敏感词与双模式价格校验
        Category category = categoryMapper.selectById(dto.getCategoryId());
        if (category == null || !Integer.valueOf(1).equals(category.getIsShow())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "所选物品分类无效或已隐藏");
        }
        if (!VALID_CONDITIONS.contains(dto.getConditionLevel())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "成色仅支持：全新/九成新/七成新/可用");
        }
        String hitWord = SensitiveWordUtil.findHit(dto.getTitle() + " " + (dto.getDescription() != null ? dto.getDescription() : ""));
        if (hitWord != null) {
            throw new BizException(ErrorCode.PARAM_ERROR, "内容包含违禁词，请修改后重试");
        }

        String tradeMode = dto.getTradeMode();
        BigDecimal finalPrice;
        String finalExpectItem;
        if ("exchange".equals(tradeMode)) {
            if (dto.getExpectItem() == null || dto.getExpectItem().isBlank()) {
                throw new BizException(ErrorCode.PARAM_ERROR, "以物易物模式必须填写期望交换物品");
            }
            finalExpectItem = dto.getExpectItem().trim();
            finalPrice = BigDecimal.ZERO;
        } else if ("consign".equals(tradeMode)) {
            if (dto.getPrice() == null || dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException(ErrorCode.INVALID_PRICE, "寄售价格必须大于 0");
            }
            BigDecimal avgPrice = itemMapper.selectAvgConsignPrice(dto.getCategoryId());
            if (avgPrice != null && avgPrice.compareTo(BigDecimal.ZERO) > 0) {
                if (dto.getPrice().compareTo(avgPrice.multiply(THREE)) > 0) {
                    throw new BizException(ErrorCode.INVALID_PRICE, "寄售价格超过同类均价 3 倍上限");
                }
            } else if (dto.getPrice().compareTo(MAX_DEFAULT_PRICE) > 0) {
                throw new BizException(ErrorCode.INVALID_PRICE, "寄售价格超出合理上限");
            }
            finalPrice = dto.getPrice();
            finalExpectItem = null;
        } else {
            throw new BizException(ErrorCode.PARAM_ERROR, "流转方式仅支持 exchange 或 consign");
        }

        List<MultipartFile> validNewImages = new ArrayList<>();
        if (images != null) {
            for (MultipartFile f : images) {
                if (f != null && !f.isEmpty()) {
                    validNewImages.add(f);
                }
            }
        }

        boolean isCreate = (dto.getItemId() == null);
        List<String> keepUrls = new ArrayList<>();
        if (isCreate) {
            checkActiveLimit(current.getUserId(), maxActive, credit < 60);
            if (validNewImages.isEmpty() || validNewImages.size() > 5) {
                throw new BizException(ErrorCode.INVALID_IMAGE, "请上传 1～5 张实物图片");
            }
        } else {
            Item existing = itemMapper.selectById(dto.getItemId());
            if (existing == null || Integer.valueOf(1).equals(existing.getIsDeleted())) {
                throw new BizException(ErrorCode.INVALID_STATE, "物品不存在或已删除");
            }
            PermissionUtil.checkOwner(current.getUserId(), existing.getOwnerId());
            if (!Integer.valueOf(0).equals(existing.getStatus())
                    && !Integer.valueOf(1).equals(existing.getStatus())
                    && !Integer.valueOf(4).equals(existing.getStatus())) {
                throw new BizException(ErrorCode.INVALID_STATE, "锁定中或已完成的物品不可编辑");
            }
            if (Integer.valueOf(4).equals(existing.getStatus())) {
                checkActiveLimit(current.getUserId(), maxActive, credit < 60);
            }

            // 校验保留旧图均属于该物品，防止越权引用他人物品图片
            List<ItemImage> oldImgs = itemImageMapper.selectByItemId(existing.getId());
            Set<String> allowedOldUrls = oldImgs.stream().map(ItemImage::getImgUrl).collect(Collectors.toSet());
            if (dto.getKeepImageUrls() != null) {
                for (String url : dto.getKeepImageUrls()) {
                    if (url != null && !url.isBlank()) {
                        if (!allowedOldUrls.contains(url)) {
                            throw new BizException(ErrorCode.FORBIDDEN, "存在非法保留图片路径");
                        }
                        keepUrls.add(url);
                    }
                }
            }
            int totalImages = keepUrls.size() + validNewImages.size();
            if (totalImages < 1 || totalImages > 5) {
                throw new BizException(ErrorCode.INVALID_IMAGE, "物品图片总数须保持在 1～5 张");
            }
        }

        // 3. 图片校验压缩落盘（注册事务回滚回调，确保方法返回后提交失败也能清理孤儿文件）
        List<String> savedPaths = new ArrayList<>();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        fileStorageService.deleteQuietly(savedPaths);
                    }
                }
            });
        }
        try {
            for (MultipartFile file : validNewImages) {
                savedPaths.add(fileStorageService.saveItemImage(file));
            }
            List<String> finalUrls = new ArrayList<>(keepUrls);
            finalUrls.addAll(savedPaths);

            Item entity = new Item();
            entity.setOwnerId(current.getUserId());
            entity.setTitle(dto.getTitle().trim());
            entity.setCategoryId(dto.getCategoryId());
            entity.setConditionLevel(dto.getConditionLevel());
            entity.setTradeMode(tradeMode);
            entity.setExpectItem(finalExpectItem);
            entity.setPrice(finalPrice);
            entity.setCampus(dto.getCampus().trim());
            entity.setTradePlace(dto.getTradePlace() != null ? dto.getTradePlace().trim() : null);
            entity.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
            entity.setCoverUrl(finalUrls.get(0));
            entity.setStatus(0);
            entity.setViewCount(0);
            entity.setIsDeleted(0);

            Integer itemId;
            if (isCreate) {
                itemMapper.insert(entity);
                itemId = entity.getId();
            } else {
                entity.setId(dto.getItemId());
                int updated = itemMapper.updateEditableByOwner(entity);
                if (updated == 0) {
                    throw new BizException(ErrorCode.INVALID_STATE, "物品状态已变化，无法编辑");
                }
                itemId = dto.getItemId();
                itemImageMapper.deleteByItemId(itemId);
            }

            List<ItemImage> imageEntities = new ArrayList<>();
            for (int i = 0; i < finalUrls.size(); i++) {
                ItemImage img = new ItemImage();
                img.setItemId(itemId);
                img.setImgUrl(finalUrls.get(i));
                img.setSortNo(i);
                imageEntities.add(img);
            }
            itemImageMapper.batchInsert(imageEntities);

            if (isCreate) {
                redisHelper.zincrbyWithExpire(
                        RedisKey.userTag(current.getUserId()), 5.0,
                        "cat:" + dto.getCategoryId(), TAG_TTL_SECONDS);
            }
            return new ItemSaveVO(itemId, 0);
        } catch (RuntimeException ex) {
            fileStorageService.deleteQuietly(savedPaths);
            throw ex;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItemStateVO changeState(Integer itemId, String action, LoginUser current) {
        PermissionUtil.checkAuthenticatedStudent(current);
        Item item = itemMapper.selectById(itemId);
        if (item == null || Integer.valueOf(1).equals(item.getIsDeleted())) {
            throw new BizException(ErrorCode.INVALID_STATE, "物品不存在或已删除");
        }
        PermissionUtil.checkOwner(current.getUserId(), item.getOwnerId());

        if ("offShelf".equals(action)) {
            int updated = itemMapper.offShelfByOwner(itemId, current.getUserId());
            if (updated == 0) {
                throw new BizException(ErrorCode.INVALID_STATE, "仅待审核或在售物品允许下架");
            }
            return new ItemStateVO(itemId, 4);
        }
        if ("delete".equals(action)) {
            int updated = itemMapper.logicalDeleteByOwner(itemId, current.getUserId());
            if (updated == 0) {
                throw new BizException(ErrorCode.INVALID_STATE, "锁定中或已完成的物品不可删除");
            }
            return new ItemStateVO(itemId, item.getStatus());
        }
        throw new BizException(ErrorCode.PARAM_ERROR, "action 仅支持 offShelf 或 delete");
    }

    @Override
    public PageResult<ItemVO> pageMine(ItemMineQuery query, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        PageHelper.startPage(query.getNormalizedPage(), query.getNormalizedPageSize());
        List<Item> list = itemMapper.selectMine(current.getUserId(), query.getStatus());
        PageInfo<Item> pageInfo = new PageInfo<>(list);
        return PageResult.from(pageInfo, toItemVOList(list));
    }

    @Override
    public PageResult<ItemVO> pageOnSale(Integer categoryId, String campus, String tradeMode, String keyword, int page, int pageSize) {
        int p = Math.max(1, page);
        int ps = Math.min(Math.max(1, pageSize), 50);
        PageHelper.startPage(p, ps);
        List<Item> list = itemMapper.selectOnSaleList(categoryId, campus, tradeMode, keyword);
        PageInfo<Item> pageInfo = new PageInfo<>(list);
        return PageResult.from(pageInfo, toItemVOList(list));
    }

    @Override
    public ItemDetailVO detail(Integer itemId, LoginUser current) {
        Item item = itemMapper.selectById(itemId);
        if (item == null || Integer.valueOf(1).equals(item.getIsDeleted())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "物品不存在或已删除");
        }
        // 公开接口若携带 Session，需实时复核账号有效态与最新角色，防止停用/降权旧会话越权查看未上架物品
        LoginUser verifiedCurrent = null;
        if (current != null && current.getUserId() != null) {
            com.csu.campusloop.vo.UserAuthStateVO state = userMapper.selectAuthStateById(current.getUserId());
            if (state != null && Integer.valueOf(1).equals(state.getStatus())) {
                verifiedCurrent = new LoginUser();
                verifiedCurrent.setUserId(current.getUserId());
                verifiedCurrent.setRole(state.getRole());
                verifiedCurrent.setAuthStatus(state.getAuthStatus());
            }
        }
        boolean isOwner = verifiedCurrent != null && item.getOwnerId().equals(verifiedCurrent.getUserId());
        boolean isAdmin = verifiedCurrent != null && "admin".equals(verifiedCurrent.getRole());
        // 非在售态仅本人与有效管理员可见
        if (!Integer.valueOf(1).equals(item.getStatus()) && !isOwner && !isAdmin) {
            throw new BizException(ErrorCode.INVALID_STATE, "该物品当前未上架展示");
        }

        if (Integer.valueOf(1).equals(item.getStatus()) && !isOwner) {
            itemMapper.incrementViewCount(itemId);
            item.setViewCount((item.getViewCount() != null ? item.getViewCount() : 0) + 1);
            if (verifiedCurrent != null) {
                redisHelper.zincrbyWithExpire(
                        RedisKey.userTag(verifiedCurrent.getUserId()), 1.0,
                        "cat:" + item.getCategoryId(), TAG_TTL_SECONDS);
            }
        }

        User owner = userMapper.selectById(item.getOwnerId());
        Category category = categoryMapper.selectById(item.getCategoryId());
        List<ItemImage> imgs = itemImageMapper.selectByItemId(itemId);

        ItemDetailVO vo = new ItemDetailVO();
        vo.setId(item.getId());
        vo.setOwnerId(item.getOwnerId());
        if (owner != null) {
            vo.setOwnerName(owner.getRealName() != null ? owner.getRealName() : owner.getUsername());
            vo.setOwnerCollege(owner.getCollege());
            int score = owner.getCreditScore() != null ? owner.getCreditScore() : 100;
            vo.setOwnerCreditScore(score);
            vo.setOwnerCreditLevel(resolveCreditLevel(score));
        }
        vo.setOwner(isOwner);
        vo.setTitle(item.getTitle());
        vo.setCategoryId(item.getCategoryId());
        vo.setCategoryName(category != null ? category.getCategoryName() : "");
        vo.setConditionLevel(item.getConditionLevel());
        vo.setTradeMode(item.getTradeMode());
        vo.setExpectItem(item.getExpectItem());
        vo.setPrice(item.getPrice());
        vo.setCampus(item.getCampus());
        vo.setTradePlace(item.getTradePlace());
        vo.setDescription(item.getDescription());
        vo.setCoverUrl(item.getCoverUrl());
        vo.setImages(imgs.stream().map(ItemImage::getImgUrl).collect(Collectors.toList()));
        vo.setStatus(item.getStatus());
        vo.setViewCount(item.getViewCount());
        vo.setCreateTime(item.getCreateTime());
        return vo;
    }

    @Override
    public int changeStatus(Integer itemId, Integer expectStatus, Integer targetStatus) {
        return itemMapper.changeStatus(itemId, expectStatus, targetStatus);
    }

    private void checkActiveLimit(Integer ownerId, int maxActive, boolean creditRestricted) {
        int activeCount = itemMapper.countActiveByOwner(ownerId);
        if (activeCount >= maxActive) {
            if (creditRestricted) {
                throw new BizException(ErrorCode.CREDIT_RESTRICTED, "信用分低于 60 分，最多同时发布 3 件物品");
            }
            throw new BizException(ErrorCode.ITEM_LIMIT_EXCEEDED, "同时在售及待审物品最多 10 件");
        }
    }

    private List<ItemVO> toItemVOList(List<Item> items) {
        Map<Integer, String> catMap = new HashMap<>();
        for (Category c : categoryMapper.selectAllVisible()) {
            catMap.put(c.getId(), c.getCategoryName());
        }
        List<ItemVO> result = new ArrayList<>(items.size());
        for (Item item : items) {
            ItemVO vo = new ItemVO();
            vo.setId(item.getId());
            vo.setOwnerId(item.getOwnerId());
            vo.setTitle(item.getTitle());
            vo.setCategoryId(item.getCategoryId());
            vo.setCategoryName(catMap.getOrDefault(item.getCategoryId(), ""));
            vo.setConditionLevel(item.getConditionLevel());
            vo.setTradeMode(item.getTradeMode());
            vo.setExpectItem(item.getExpectItem());
            vo.setPrice(item.getPrice());
            vo.setCampus(item.getCampus());
            vo.setTradePlace(item.getTradePlace());
            vo.setCoverUrl(item.getCoverUrl());
            vo.setStatus(item.getStatus());
            vo.setViewCount(item.getViewCount());
            vo.setCreateTime(item.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    private String resolveCreditLevel(int score) {
        if (score >= 95) {
            return "信用极佳";
        }
        if (score >= 80) {
            return "信用良好";
        }
        if (score >= 60) {
            return "信用正常";
        }
        return "信用受限";
    }
}
