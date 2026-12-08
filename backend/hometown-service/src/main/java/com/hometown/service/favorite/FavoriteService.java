package com.hometown.service.favorite;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.domain.entity.Favorite;
import com.hometown.domain.entity.Product;
import com.hometown.domain.vo.CartItemVO;
import com.hometown.dao.mapper.FavoriteMapper;
import com.hometown.dao.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 收藏服务：复用购物车行结构给前端渲染商品卡片。
 */
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    public List<CartItemVO> list(Long userId) {
        List<Favorite> favorites = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreateTime));
        if (favorites.isEmpty()) {
            return List.of();
        }
        Set<Long> ids = favorites.stream().map(Favorite::getProductId).collect(Collectors.toSet());
        Map<Long, Product> products = productMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        List<CartItemVO> rows = new ArrayList<>();
        for (Favorite favorite : favorites) {
            Product product = products.get(favorite.getProductId());
            if (product == null) {
                continue;
            }
            CartItemVO vo = new CartItemVO();
            vo.setId(favorite.getId());
            vo.setProductId(product.getId());
            vo.setProductName(product.getName());
            vo.setMainImage(product.getMainImage());
            vo.setPrice(product.getPrice());
            vo.setStock(product.getStock());
            vo.setUnit(product.getUnit());
            vo.setOrigin(product.getOrigin());
            vo.setShopId(product.getShopId());
            vo.setProductStatus(product.getStatus());
            rows.add(vo);
        }
        return rows;
    }

    public void add(Long userId, Long productId) {
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId));
        if (count > 0) {
            return;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
    }

    public void remove(Long userId, Long productId) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId));
    }
}
