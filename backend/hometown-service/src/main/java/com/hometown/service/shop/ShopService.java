package com.hometown.service.shop;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hometown.common.api.PageResult;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.domain.dto.AuditDTO;
import com.hometown.domain.dto.ShopSaveDTO;
import com.hometown.domain.entity.Shop;
import com.hometown.dao.mapper.ShopMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 店铺服务：前台展示、商家维护自己的店铺、平台审核。
 */
@Service
@RequiredArgsConstructor
public class ShopService {

    private final ShopMapper shopMapper;

    public PageResult<Shop> pageOpen(String keyword, int pageNum, int pageSize) {
        LambdaQueryWrapper<Shop> wrapper = new LambdaQueryWrapper<Shop>()
                .eq(Shop::getStatus, 1)
                .orderByDesc(Shop::getRating);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Shop::getName, keyword).or().like(Shop::getCity, keyword));
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Shop> list = shopMapper.selectList(wrapper);
        PageInfo<Shop> info = new PageInfo<>(list);
        return PageResult.of(info.getTotal(), pageNum, pageSize, list);
    }

    public Shop detail(Long id) {
        Shop shop = shopMapper.selectById(id);
        if (shop == null) {
            throw new BizException(ResultCode.SHOP_NOT_FOUND);
        }
        return shop;
    }

    public Shop myShop(Long ownerId) {
        return shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getOwnerId, ownerId));
    }

    public void saveMyShop(Long ownerId, ShopSaveDTO dto) {
        Shop shop = myShop(ownerId);
        if (shop == null) {
            shop = new Shop();
            shop.setOwnerId(ownerId);
            shop.setStatus(0);
            shop.setRating(new BigDecimal("5.0"));
            copy(dto, shop);
            shopMapper.insert(shop);
            return;
        }
        copy(dto, shop);
        if (shop.getStatus() == 2) {
            shop.setStatus(0);
        }
        shopMapper.updateById(shop);
    }

    public PageResult<Shop> pageAdmin(String keyword, Integer status, int pageNum, int pageSize) {
        LambdaQueryWrapper<Shop> wrapper = new LambdaQueryWrapper<Shop>()
                .eq(status != null, Shop::getStatus, status)
                .orderByAsc(Shop::getStatus)
                .orderByDesc(Shop::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Shop::getName, keyword).or().like(Shop::getCity, keyword));
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Shop> list = shopMapper.selectList(wrapper);
        PageInfo<Shop> info = new PageInfo<>(list);
        return PageResult.of(info.getTotal(), pageNum, pageSize, list);
    }

    public void audit(Long id, AuditDTO dto) {
        Shop shop = detail(id);
        shop.setStatus(dto.getStatus() == 1 ? 1 : 2);
        shopMapper.updateById(shop);
    }

    private void copy(ShopSaveDTO dto, Shop shop) {
        shop.setName(dto.getName());
        shop.setLogo(dto.getLogo());
        shop.setProvince(dto.getProvince());
        shop.setCity(dto.getCity());
        shop.setAddress(dto.getAddress());
        shop.setIntro(dto.getIntro());
    }
}
