package com.hometown.service.review;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hometown.common.api.PageResult;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.domain.dto.ReviewCreateDTO;
import com.hometown.domain.entity.Order;
import com.hometown.domain.entity.Product;
import com.hometown.domain.entity.Review;
import com.hometown.domain.entity.User;
import com.hometown.domain.vo.ReviewVO;
import com.hometown.dao.mapper.OrderMapper;
import com.hometown.dao.mapper.ProductMapper;
import com.hometown.dao.mapper.ReviewMapper;
import com.hometown.dao.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 评价服务：确认收货后可评价，一单一商品一次；商家可回复。
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    @Transactional(rollbackFor = Exception.class)
    public void create(Long userId, ReviewCreateDTO dto) {
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != 3) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR, "确认收货后才能评价");
        }
        Long exists = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, dto.getOrderId())
                .eq(Review::getProductId, dto.getProductId()));
        if (exists > 0) {
            throw new BizException(ResultCode.REVIEW_EXISTS);
        }
        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setProductId(dto.getProductId());
        review.setUserId(userId);
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        reviewMapper.insert(review);
    }

    public PageResult<ReviewVO> pageByProduct(Long productId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .orderByDesc(Review::getCreateTime);
        PageHelper.startPage(pageNum, pageSize);
        List<Review> list = reviewMapper.selectList(wrapper);
        PageInfo<Review> info = new PageInfo<>(list);
        return PageResult.of(info.getTotal(), pageNum, pageSize, toVOList(list));
    }

    public PageResult<ReviewVO> pageBySeller(Long shopId, int pageNum, int pageSize) {
        List<Long> productIds = productMapper.selectList(new LambdaQueryWrapper<Product>()
                        .eq(Product::getShopId, shopId))
                .stream().map(Product::getId).toList();
        if (productIds.isEmpty()) {
            return PageResult.of(0, pageNum, pageSize, List.of());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Review> list = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .in(Review::getProductId, productIds)
                .orderByDesc(Review::getCreateTime));
        PageInfo<Review> info = new PageInfo<>(list);
        return PageResult.of(info.getTotal(), pageNum, pageSize, toVOList(list));
    }

    public void reply(Long shopId, Long reviewId, String reply) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        Product product = productMapper.selectById(review.getProductId());
        if (product == null || !product.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        review.setReply(reply);
        reviewMapper.updateById(review);
    }

    private List<ReviewVO> toVOList(List<Review> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = list.stream().map(Review::getUserId).collect(Collectors.toSet());
        Map<Long, User> users = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Set<Long> productIds = list.stream().map(Review::getProductId).collect(Collectors.toSet());
        Map<Long, String> productNames = productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Product::getName));
        List<ReviewVO> rows = new ArrayList<>();
        for (Review review : list) {
            ReviewVO vo = new ReviewVO();
            vo.setId(review.getId());
            vo.setOrderId(review.getOrderId());
            vo.setProductId(review.getProductId());
            vo.setProductName(productNames.get(review.getProductId()));
            User user = users.get(review.getUserId());
            vo.setNickname(user == null ? "匿名用户" : user.getNickname());
            vo.setAvatar(user == null ? null : user.getAvatar());
            vo.setRating(review.getRating());
            vo.setContent(review.getContent());
            vo.setImages(review.getImages());
            vo.setReply(review.getReply());
            vo.setCreateTime(review.getCreateTime());
            rows.add(vo);
        }
        return rows;
    }
}
