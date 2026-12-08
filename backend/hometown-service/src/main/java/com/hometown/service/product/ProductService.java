package com.hometown.service.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hometown.common.api.PageResult;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.domain.dto.AuditDTO;
import com.hometown.domain.dto.ProductQuery;
import com.hometown.domain.dto.ProductSaveDTO;
import com.hometown.domain.entity.Category;
import com.hometown.domain.entity.Favorite;
import com.hometown.domain.entity.Product;
import com.hometown.domain.entity.ProductImage;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.vo.ProductVO;
import com.hometown.dao.mapper.CategoryMapper;
import com.hometown.dao.mapper.FavoriteMapper;
import com.hometown.dao.mapper.ProductImageMapper;
import com.hometown.dao.mapper.ProductMapper;
import com.hometown.dao.mapper.ShopMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品服务：前台检索、详情、商家维护、平台审核、库存扣减。
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;
    private final ShopMapper shopMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;

    public PageResult<ProductVO> page(ProductQuery query, Long userId, boolean adminView) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (adminView) {
            wrapper.eq(query.getStatus() != null, Product::getStatus, query.getStatus());
        } else {
            wrapper.eq(Product::getStatus, 1);
        }
        if (query.getCategoryId() != null) {
            List<Long> ids = new ArrayList<>();
            ids.add(query.getCategoryId());
            categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                            .eq(Category::getParentId, query.getCategoryId()))
                    .forEach(c -> ids.add(c.getId()));
            wrapper.in(Product::getCategoryId, ids);
        }
        wrapper.eq(query.getShopId() != null, Product::getShopId, query.getShopId());
        wrapper.ge(query.getMinPrice() != null, Product::getPrice, query.getMinPrice());
        wrapper.le(query.getMaxPrice() != null, Product::getPrice, query.getMaxPrice());
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            wrapper.and(w -> w.like(Product::getName, kw)
                    .or().like(Product::getSubtitle, kw)
                    .or().like(Product::getOrigin, kw));
        }
        applySort(wrapper, query.getSort());

        PageHelper.startPage(Math.max(query.getPageNum(), 1), Math.max(query.getPageSize(), 1));
        List<Product> list = productMapper.selectList(wrapper);
        PageInfo<Product> info = new PageInfo<>(list);
        return PageResult.of(info.getTotal(), query.getPageNum(), query.getPageSize(), toVOList(list, userId));
    }

    private void applySort(LambdaQueryWrapper<Product> wrapper, String sort) {
        String s = sort == null ? "default" : sort;
        switch (s) {
            case "sales" -> wrapper.orderByDesc(Product::getSales);
            case "priceAsc" -> wrapper.orderByAsc(Product::getPrice);
            case "priceDesc" -> wrapper.orderByDesc(Product::getPrice);
            case "newest" -> wrapper.orderByDesc(Product::getCreateTime);
            default -> wrapper.orderByDesc(Product::getSales).orderByDesc(Product::getId);
        }
    }

    public ProductVO detail(Long id, Long userId) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        List<ProductVO> vos = toVOList(Collections.singletonList(product), userId);
        ProductVO vo = vos.get(0);
        vo.setImages(productImageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, id)
                        .orderByAsc(ProductImage::getSort))
                .stream().map(ProductImage::getUrl).toList());
        return vo;
    }

    public List<ProductVO> hot(int limit) {
        List<Product> list = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales)
                .last("limit " + Math.max(limit, 1)));
        return toVOList(list, null);
    }

    public PageResult<ProductVO> pageSeller(Long shopId, ProductQuery query) {
        query.setShopId(shopId);
        return page(query, null, true);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long save(Long shopId, ProductSaveDTO dto) {
        Product product;
        if (dto.getId() == null) {
            product = new Product();
            product.setShopId(shopId);
            product.setSales(0);
            product.setStatus(0);
        } else {
            product = requireOwned(shopId, dto.getId());
            // 修改后重新进入审核队列
            product.setStatus(0);
            product.setAuditRemark(null);
        }
        product.setCategoryId(dto.getCategoryId());
        product.setName(dto.getName());
        product.setSubtitle(dto.getSubtitle());
        product.setMainImage(dto.getMainImage());
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        product.setStock(dto.getStock());
        product.setUnit(dto.getUnit());
        product.setOrigin(dto.getOrigin());
        product.setDescription(dto.getDescription());
        if (product.getId() == null) {
            productMapper.insert(product);
        } else {
            productMapper.updateById(product);
        }
        if (dto.getImages() != null) {
            productImageMapper.delete(new LambdaQueryWrapper<ProductImage>()
                    .eq(ProductImage::getProductId, product.getId()));
            int sort = 0;
            for (String url : dto.getImages()) {
                if (!StringUtils.hasText(url)) {
                    continue;
                }
                ProductImage image = new ProductImage();
                image.setProductId(product.getId());
                image.setUrl(url);
                image.setSort(sort++);
                productImageMapper.insert(image);
            }
        }
        return product.getId();
    }

    public void updateStatus(Long shopId, Long id, Integer status) {
        Product product = requireOwned(shopId, id);
        if (status == 1 && product.getStatus() != 1) {
            throw new BizException("商品需要平台审核通过后才能上架");
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    public void delete(Long shopId, Long id) {
        requireOwned(shopId, id);
        productMapper.deleteById(id);
        productImageMapper.delete(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, id));
    }

    public void audit(Long id, AuditDTO dto) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(dto.getStatus() == 1 ? 1 : 3);
        product.setAuditRemark(dto.getRemark());
        productMapper.updateById(product);
    }

    /**
     * 下单扣库存：使用 stock >= quantity 作为乐观条件，避免超卖。
     */
    public boolean deductStock(Long productId, int quantity) {
        int rows = productMapper.update(null, new UpdateWrapper<Product>()
                .setSql("stock = stock - " + quantity + ", sales = sales + " + quantity)
                .eq("id", productId)
                .ge("stock", quantity)
                .eq("status", 1));
        return rows > 0;
    }

    public void restoreStock(Long productId, int quantity) {
        productMapper.update(null, new UpdateWrapper<Product>()
                .setSql("stock = stock + " + quantity + ", sales = GREATEST(sales - " + quantity + ", 0)")
                .eq("id", productId));
    }

    private Product requireOwned(Long shopId, Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        if (!product.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return product;
    }

    private List<ProductVO> toVOList(List<Product> list, Long userId) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        Set<Long> shopIds = list.stream().map(Product::getShopId).collect(Collectors.toSet());
        Map<Long, String> shopNames = shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(Shop::getId, Shop::getName));
        Set<Long> categoryIds = list.stream().map(Product::getCategoryId).collect(Collectors.toSet());
        Map<Long, String> categoryNames = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Set<Long> favoriteIds = userId == null ? Set.of()
                : favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .in(Favorite::getProductId, list.stream().map(Product::getId).toList()))
                .stream().map(Favorite::getProductId).collect(Collectors.toSet());

        return list.stream().map(p -> {
            ProductVO vo = new ProductVO();
            vo.setId(p.getId());
            vo.setShopId(p.getShopId());
            vo.setShopName(shopNames.get(p.getShopId()));
            vo.setCategoryId(p.getCategoryId());
            vo.setCategoryName(categoryNames.get(p.getCategoryId()));
            vo.setName(p.getName());
            vo.setSubtitle(p.getSubtitle());
            vo.setMainImage(p.getMainImage());
            vo.setPrice(p.getPrice());
            vo.setOriginalPrice(p.getOriginalPrice());
            vo.setStock(p.getStock());
            vo.setSales(p.getSales());
            vo.setUnit(p.getUnit());
            vo.setOrigin(p.getOrigin());
            vo.setDescription(p.getDescription());
            vo.setStatus(p.getStatus());
            vo.setAuditRemark(p.getAuditRemark());
            vo.setCreateTime(p.getCreateTime());
            vo.setFavorite(favoriteIds.contains(p.getId()));
            return vo;
        }).collect(Collectors.toList());
    }

    public Product getById(Long id) {
        return productMapper.selectById(id);
    }
}