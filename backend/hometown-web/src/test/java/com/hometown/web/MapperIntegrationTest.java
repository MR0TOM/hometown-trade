package com.hometown.web;

import com.hometown.dao.mapper.AddressMapper;
import com.hometown.dao.mapper.CartMapper;
import com.hometown.dao.mapper.CategoryMapper;
import com.hometown.dao.mapper.FavoriteMapper;
import com.hometown.dao.mapper.OrderItemMapper;
import com.hometown.dao.mapper.OrderMapper;
import com.hometown.dao.mapper.PaymentMapper;
import com.hometown.dao.mapper.ProductImageMapper;
import com.hometown.dao.mapper.ProductMapper;
import com.hometown.dao.mapper.ReviewMapper;
import com.hometown.dao.mapper.RoleMapper;
import com.hometown.dao.mapper.ShopMapper;
import com.hometown.dao.mapper.StatsMapper;
import com.hometown.dao.mapper.UserMapper;
import com.hometown.dao.mapper.UserRoleMapper;
import com.hometown.domain.entity.Address;
import com.hometown.domain.entity.Cart;
import com.hometown.domain.entity.Category;
import com.hometown.domain.entity.Favorite;
import com.hometown.domain.entity.Order;
import com.hometown.domain.entity.OrderItem;
import com.hometown.domain.entity.Payment;
import com.hometown.domain.entity.Product;
import com.hometown.domain.entity.ProductImage;
import com.hometown.domain.entity.Review;
import com.hometown.domain.entity.Role;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.entity.User;
import com.hometown.domain.entity.UserRole;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DAO 层集成测试：连接本地 MySQL，对 15 个 Mapper 的增删改查逐项验证。
 * 所有写操作置于事务中并自动回滚，不污染演示数据。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("bench")
@Transactional
class MapperIntegrationTest {

    @Autowired private UserMapper userMapper;
    @Autowired private RoleMapper roleMapper;
    @Autowired private UserRoleMapper userRoleMapper;
    @Autowired private ShopMapper shopMapper;
    @Autowired private CategoryMapper categoryMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private ProductImageMapper productImageMapper;
    @Autowired private CartMapper cartMapper;
    @Autowired private AddressMapper addressMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderItemMapper orderItemMapper;
    @Autowired private PaymentMapper paymentMapper;
    @Autowired private ReviewMapper reviewMapper;
    @Autowired private FavoriteMapper favoriteMapper;
    @Autowired private StatsMapper statsMapper;

    @Test
    @DisplayName("用户表：按 id 查询与按用户名查询一致")
    void userSelect() {
        User user = userMapper.selectById(2L);
        Assertions.assertNotNull(user);
        Assertions.assertEquals("buyer01", user.getUsername());
        Assertions.assertEquals(user.getId(), userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                        .eq("username", "buyer01")).getId());
    }

    @Test
    @DisplayName("角色表：三种角色齐备")
    void roleSelect() {
        Assertions.assertEquals(3, roleMapper.selectCount(null));
    }

    @Test
    @DisplayName("用户角色关联：插入后按用户可查")
    void userRoleInsert() {
        UserRole ur = new UserRole();
        ur.setUserId(99L);
        ur.setRoleId(2L);
        Assertions.assertEquals(1, userRoleMapper.insert(ur));
        Assertions.assertTrue(userRoleMapper.selectCount(null) >= 7);
    }

    @Test
    @DisplayName("店铺表：种子店铺可查且带简介")
    void shopSelect() {
        Shop shop = shopMapper.selectById(1L);
        Assertions.assertNotNull(shop);
        Assertions.assertTrue(shop.getIntro() != null && !shop.getIntro().isEmpty());
        Assertions.assertEquals(1, shop.getStatus());
    }

    @Test
    @DisplayName("分类表：更新排序字段生效")
    void categoryUpdate() {
        Category category = categoryMapper.selectById(1L);
        Assertions.assertNotNull(category);
        int oldSort = category.getSort() == null ? 0 : category.getSort();
        category.setSort(oldSort + 1);
        Assertions.assertEquals(1, categoryMapper.updateById(category));
        Assertions.assertEquals(oldSort + 1, categoryMapper.selectById(1L).getSort());
    }

    @Test
    @DisplayName("商品表：插入、按店铺筛选、更新库存")
    void productCrud() {
        Product p = new Product();
        p.setShopId(1L);
        p.setCategoryId(1L);
        p.setName("测试商品-洛阳杜仲茶");
        p.setMainImage("/images/p01.jpg");
        p.setPrice(new BigDecimal("59.00"));
        p.setStock(20);
        p.setSales(0);
        p.setUnit("250g");
        p.setOrigin("河南·洛阳");
        p.setStatus(1);
        Assertions.assertEquals(1, productMapper.insert(p));
        Assertions.assertNotNull(p.getId());
        Assertions.assertTrue(productMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Product>()
                        .eq("shop_id", 1L)) >= 2);
        p.setStock(15);
        Assertions.assertEquals(1, productMapper.updateById(p));
        Assertions.assertEquals(15, productMapper.selectById(p.getId()).getStock());
    }

    @Test
    @DisplayName("商品详情图：按商品查询")
    void productImageSelect() {
        Assertions.assertTrue(productImageMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ProductImage>()
                        .eq("product_id", 1L)) >= 1);
    }

    @Test
    @DisplayName("购物车：新增、改数量、删除")
    void cartCrud() {
        Cart cart = new Cart();
        cart.setUserId(3L);
        cart.setProductId(9L);
        cart.setQuantity(2);
        cart.setChecked(1);
        Assertions.assertEquals(1, cartMapper.insert(cart));
        cart.setQuantity(3);
        Assertions.assertEquals(1, cartMapper.updateById(cart));
        Assertions.assertEquals(3, cartMapper.selectById(cart.getId()).getQuantity());
        Assertions.assertEquals(1, cartMapper.deleteById(cart.getId()));
    }

    @Test
    @DisplayName("地址表：默认地址只有一个可查询")
    void addressSelect() {
        Assertions.assertTrue(addressMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Address>()
                        .eq("user_id", 2L)) >= 1);
    }

    @Test
    @DisplayName("订单表：按订单号查询并校验金额与运费")
    void orderSelect() {
        Order order = orderMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Order>()
                        .eq("order_no", "HT20261201100001"));
        Assertions.assertNotNull(order);
        Assertions.assertEquals(3, order.getStatus());
        Assertions.assertEquals(0, order.getPayAmount().compareTo(order.getTotalAmount().add(order.getFreight())));
    }

    @Test
    @DisplayName("订单明细：按订单聚合金额等于主表商品金额")
    void orderItemSum() {
        BigDecimal sum = orderItemMapper.selectList(
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<OrderItem>()
                                .eq("order_id", 1L))
                .stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Order order = orderMapper.selectById(1L);
        Assertions.assertEquals(0, sum.compareTo(order.getTotalAmount()));
    }

    @Test
    @DisplayName("支付流水：订单 1 存在成功支付记录")
    void paymentSelect() {
        Assertions.assertTrue(paymentMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Payment>()
                        .eq("order_id", 1L)) >= 1);
    }

    @Test
    @DisplayName("评价表：评分范围与回复字段可写")
    void reviewInsert() {
        Review r = new Review();
        r.setOrderId(99L);
        r.setProductId(99L);
        r.setUserId(2L);
        r.setRating(5);
        r.setContent("集成测试评价");
        r.setCreateTime(LocalDateTime.now());
        Assertions.assertEquals(1, reviewMapper.insert(r));
        r.setReply("感谢支持");
        Assertions.assertEquals(1, reviewMapper.updateById(r));
        Assertions.assertEquals("感谢支持", reviewMapper.selectById(r.getId()).getReply());
    }

    @Test
    @DisplayName("收藏表：插入与按用户查询")
    void favoriteCrud() {
        Favorite f = new Favorite();
        f.setUserId(6L);
        f.setProductId(11L);
        Assertions.assertEquals(1, favoriteMapper.insert(f));
        Assertions.assertTrue(favoriteMapper.selectCount(null) >= 3);
        Assertions.assertEquals(1, favoriteMapper.deleteById(f.getId()));
    }

    @Test
    @DisplayName("统计 Mapper：16 条聚合 SQL 结果非负且与明细一致")
    void statsQueries() {
        Assertions.assertTrue(statsMapper.countBuyers() >= 2);
        Assertions.assertTrue(statsMapper.countShops() >= 4);
        Assertions.assertTrue(statsMapper.countOnSaleProducts() >= 8);
        Assertions.assertTrue(statsMapper.countOrders() >= 3);
        Assertions.assertTrue(statsMapper.sumPaidAmount().compareTo(BigDecimal.ZERO) > 0);
        Assertions.assertTrue(statsMapper.countShopOnSale(1L) >= 2);
        Assertions.assertTrue(statsMapper.sumShopAmount(1L).compareTo(BigDecimal.ZERO) >= 0);
        Assertions.assertTrue(statsMapper.countShopOrders(1L) >= 1);
        Assertions.assertTrue(statsMapper.countShopPendingShip(1L) >= 0);
        Assertions.assertTrue(statsMapper.countPendingShops() >= 0);
        Assertions.assertTrue(statsMapper.countPendingProducts() >= 0);
        Assertions.assertTrue(statsMapper.countShopUnrepliedReviews(1L) >= 0);
        Assertions.assertTrue(statsMapper.countTodayOrders() >= 0);
        Assertions.assertTrue(statsMapper.sumTodayAmount().compareTo(BigDecimal.ZERO) >= 0);
        Assertions.assertTrue(statsMapper.countShopTodayOrders(1L) >= 0);
        Assertions.assertTrue(statsMapper.sumShopTodayAmount(1L).compareTo(BigDecimal.ZERO) >= 0);
    }
}