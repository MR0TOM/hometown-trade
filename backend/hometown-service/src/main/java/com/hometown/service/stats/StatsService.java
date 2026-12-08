package com.hometown.service.stats;

import com.hometown.domain.vo.StatsVO;
import com.hometown.dao.mapper.StatsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 统计服务：平台看板与商家看板共用一套聚合 SQL。
 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final StatsMapper statsMapper;

    public StatsVO platform() {
        StatsVO vo = new StatsVO();
        vo.setUserCount(statsMapper.countBuyers());
        vo.setShopCount(statsMapper.countShops());
        vo.setProductCount(statsMapper.countOnSaleProducts());
        vo.setOrderCount(statsMapper.countOrders());
        vo.setTodayOrderCount(statsMapper.countTodayOrders());
        vo.setPendingShopCount(statsMapper.countPendingShops());
        vo.setPendingProductCount(statsMapper.countPendingProducts());
        vo.setTotalAmount(statsMapper.sumPaidAmount());
        vo.setTodayAmount(statsMapper.sumTodayAmount());
        return vo;
    }

    public StatsVO seller(Long shopId) {
        StatsVO vo = new StatsVO();
        vo.setProductCount(statsMapper.countShopOnSale(shopId));
        vo.setOrderCount(statsMapper.countShopOrders(shopId));
        vo.setTodayOrderCount(statsMapper.countShopTodayOrders(shopId));
        vo.setPendingShipCount(statsMapper.countShopPendingShip(shopId));
        vo.setTotalAmount(statsMapper.sumShopAmount(shopId));
        vo.setTodayAmount(statsMapper.sumShopTodayAmount(shopId));
        vo.setPendingReviewCount(statsMapper.countShopUnrepliedReviews(shopId));
        return vo;
    }
}
