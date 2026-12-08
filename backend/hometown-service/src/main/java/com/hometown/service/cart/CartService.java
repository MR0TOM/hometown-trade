package com.hometown.service.cart;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.domain.dto.CartAddDTO;
import com.hometown.domain.entity.Cart;
import com.hometown.domain.entity.Product;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.vo.CartItemVO;
import com.hometown.dao.mapper.CartMapper;
import com.hometown.dao.mapper.ProductMapper;
import com.hometown.dao.mapper.ShopMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 购物车服务：同一商品累计加购，结算时按选中行下单。
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ShopMapper shopMapper;

    public List<CartItemVO> list(Long userId) {
        List<Cart> carts = cartMapper.selectList(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getUpdateTime));
        if (carts.isEmpty()) {
            return List.of();
        }
        Set<Long> productIds = carts.stream().map(Cart::getProductId).collect(Collectors.toSet());
        Map<Long, Product> products = productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        Set<Long> shopIds = products.values().stream().map(Product::getShopId).collect(Collectors.toSet());
        Map<Long, String> shopNames = shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(Shop::getId, Shop::getName));

        List<CartItemVO> rows = new ArrayList<>();
        for (Cart cart : carts) {
            Product product = products.get(cart.getProductId());
            if (product == null) {
                cartMapper.deleteById(cart.getId());
                continue;
            }
            CartItemVO vo = new CartItemVO();
            vo.setId(cart.getId());
            vo.setProductId(product.getId());
            vo.setProductName(product.getName());
            vo.setMainImage(product.getMainImage());
            vo.setPrice(product.getPrice());
            vo.setStock(product.getStock());
            vo.setQuantity(cart.getQuantity());
            vo.setChecked(cart.getChecked());
            vo.setShopId(product.getShopId());
            vo.setShopName(shopNames.get(product.getShopId()));
            vo.setUnit(product.getUnit());
            vo.setOrigin(product.getOrigin());
            vo.setProductStatus(product.getStatus());
            rows.add(vo);
        }
        return rows;
    }

    public void add(Long userId, CartAddDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        if (product.getStatus() != 1) {
            throw new BizException(ResultCode.PRODUCT_OFF_SHELF);
        }
        if (product.getStock() < dto.getQuantity()) {
            throw new BizException(ResultCode.STOCK_NOT_ENOUGH);
        }
        Cart exist = cartMapper.selectOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, dto.getProductId()));
        if (exist == null) {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(dto.getProductId());
            cart.setQuantity(dto.getQuantity());
            cart.setChecked(1);
            cartMapper.insert(cart);
        } else {
            int quantity = exist.getQuantity() + dto.getQuantity();
            if (quantity > product.getStock()) {
                throw new BizException(ResultCode.STOCK_NOT_ENOUGH, "库存只剩 " + product.getStock() + " 件");
            }
            exist.setQuantity(quantity);
            exist.setChecked(1);
            cartMapper.updateById(exist);
        }
    }

    public void update(Long userId, Long id, Integer quantity, Integer checked) {
        Cart cart = requireOwned(userId, id);
        if (quantity != null) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getStock() < quantity) {
                throw new BizException(ResultCode.STOCK_NOT_ENOUGH);
            }
            cart.setQuantity(quantity);
        }
        if (checked != null) {
            cart.setChecked(checked);
        }
        cartMapper.updateById(cart);
    }

    public void remove(Long userId, Long id) {
        requireOwned(userId, id);
        cartMapper.deleteById(id);
    }

    public void clear(Long userId) {
        cartMapper.delete(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
    }

    public int count(Long userId) {
        return list(userId).stream().mapToInt(CartItemVO::getQuantity).sum();
    }

    private Cart requireOwned(Long userId, Long id) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BizException(ResultCode.BAD_REQUEST, "购物车记录不存在");
        }
        return cart;
    }
}
