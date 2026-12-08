package com.hometown.service.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hometown.common.api.PageResult;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.domain.dto.OrderCreateDTO;
import com.hometown.domain.dto.OrderQuery;
import com.hometown.domain.entity.Address;
import com.hometown.domain.entity.Cart;
import com.hometown.domain.entity.Order;
import com.hometown.domain.entity.OrderItem;
import com.hometown.domain.entity.Payment;
import com.hometown.domain.entity.Product;
import com.hometown.domain.entity.Review;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.vo.OrderVO;
import com.hometown.dao.mapper.AddressMapper;
import com.hometown.dao.mapper.CartMapper;
import com.hometown.dao.mapper.OrderItemMapper;
import com.hometown.dao.mapper.OrderMapper;
import com.hometown.dao.mapper.PaymentMapper;
import com.hometown.dao.mapper.ProductMapper;
import com.hometown.dao.mapper.ReviewMapper;
import com.hometown.dao.mapper.ShopMapper;
import com.hometown.service.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 订单服务：下单拆单、模拟支付、发货、确认收货、取消与退款。
 * 核心规则：
 * 1) 跨店铺商品自动拆成多笔订单；
 * 2) 下单即锁库存（update ... where stock >= n），失败整单回滚；
 * 3) 只有待付款订单能取消并回补库存；
 * 4) 已支付订单可申请退款，平台审核后置为已退款。
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final BigDecimal FREE_FREIGHT_LIMIT = new BigDecimal("99");
    private static final BigDecimal FREIGHT = new BigDecimal("6.00");
    private static final DateTimeFormatter NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final CartMapper cartMapper;
    private final AddressMapper addressMapper;
    private final PaymentMapper paymentMapper;
    private final ReviewMapper reviewMapper;
    private final ShopMapper shopMapper;
    private final ProductService productService;

    @Transactional(rollbackFor = Exception.class)
    public List<Long> create(Long userId, OrderCreateDTO dto) {
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BizException(ResultCode.ADDRESS_NOT_FOUND);
        }

        List<Line> lines = collectLines(userId, dto);
        if (lines.isEmpty()) {
            throw new BizException(ResultCode.CART_EMPTY);
        }

        Map<Long, List<Line>> byShop = lines.stream()
                .collect(Collectors.groupingBy(l -> l.product.getShopId(), LinkedHashMap::new, Collectors.toList()));

        List<Long> orderIds = new ArrayList<>();
        for (Map.Entry<Long, List<Line>> entry : byShop.entrySet()) {
            BigDecimal total = BigDecimal.ZERO;
            for (Line line : entry.getValue()) {
                total = total.add(line.product.getPrice().multiply(BigDecimal.valueOf(line.quantity)));
            }
            BigDecimal freight = total.compareTo(FREE_FREIGHT_LIMIT) >= 0 ? BigDecimal.ZERO : FREIGHT;

            Order order = new Order();
            order.setOrderNo(nextOrderNo());
            order.setUserId(userId);
            order.setShopId(entry.getKey());
            order.setTotalAmount(total);
            order.setFreight(freight);
            order.setPayAmount(total.add(freight));
            order.setStatus(0);
            order.setReceiverName(address.getReceiver());
            order.setReceiverPhone(address.getPhone());
            order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
            order.setRemark(dto.getRemark());
            orderMapper.insert(order);

            for (Line line : entry.getValue()) {
                if (!productService.deductStock(line.product.getId(), line.quantity)) {
                    throw new BizException(ResultCode.STOCK_NOT_ENOUGH,
                            "商品「" + line.product.getName() + "」库存不足");
                }
                OrderItem item = new OrderItem();
                item.setOrderId(order.getId());
                item.setProductId(line.product.getId());
                item.setProductName(line.product.getName());
                item.setProductImage(line.product.getMainImage());
                item.setPrice(line.product.getPrice());
                item.setQuantity(line.quantity);
                item.setSubtotal(line.product.getPrice().multiply(BigDecimal.valueOf(line.quantity)));
                orderItemMapper.insert(item);
                if (line.cartId != null) {
                    cartMapper.deleteById(line.cartId);
                }
            }
            orderIds.add(order.getId());
        }
        return orderIds;
    }

    private List<Line> collectLines(Long userId, OrderCreateDTO dto) {
        List<Line> lines = new ArrayList<>();
        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            List<Cart> carts = cartMapper.selectBatchIds(dto.getCartIds());
            for (Cart cart : carts) {
                if (!cart.getUserId().equals(userId)) {
                    throw new BizException(ResultCode.FORBIDDEN);
                }
                Product product = requireOnSale(cart.getProductId());
                if (product.getStock() < cart.getQuantity()) {
                    throw new BizException(ResultCode.STOCK_NOT_ENOUGH,
                            "商品「" + product.getName() + "」库存只剩 " + product.getStock() + " 件");
                }
                lines.add(new Line(product, cart.getQuantity(), cart.getId()));
            }
            return lines;
        }
        if (dto.getProductId() != null) {
            Product product = requireOnSale(dto.getProductId());
            int quantity = dto.getQuantity() == null ? 1 : dto.getQuantity();
            if (product.getStock() < quantity) {
                throw new BizException(ResultCode.STOCK_NOT_ENOUGH);
            }
            lines.add(new Line(product, quantity, null));
            return lines;
        }
        return lines;
    }

    private Product requireOnSale(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }
        if (product.getStatus() != 1) {
            throw new BizException(ResultCode.PRODUCT_OFF_SHELF, "商品「" + product.getName() + "」已下架");
        }
        return product;
    }

    @Transactional(rollbackFor = Exception.class)
    public void pay(Long userId, Long orderId) {
        Order order = requireOwned(userId, orderId);
        if (order.getStatus() != 0) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);

        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setPayNo("PAY" + order.getOrderNo());
        payment.setChannel("MOCK");
        payment.setAmount(order.getPayAmount());
        payment.setStatus(1);
        payment.setPayTime(LocalDateTime.now());
        paymentMapper.insert(payment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long orderId) {
        Order order = requireOwned(userId, orderId);
        if (order.getStatus() != 0) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR, "只有待付款订单可以取消");
        }
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);
        for (OrderItem item : itemsOf(orderId)) {
            productService.restoreStock(item.getProductId(), item.getQuantity());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long userId, Long orderId) {
        Order order = requireOwned(userId, orderId);
        if (order.getStatus() != 2) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR, "只有待收货订单可以确认收货");
        }
        order.setStatus(3);
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void refund(Long userId, Long orderId) {
        Order order = requireOwned(userId, orderId);
        if (order.getStatus() < 1 || order.getStatus() > 3) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR, "当前订单状态不支持退款");
        }
        order.setStatus(5);
        orderMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void ship(Long shopId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!order.getShopId().equals(shopId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        if (order.getStatus() != 1) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR, "只有待发货订单可以发货");
        }
        order.setStatus(2);
        order.setShipTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void approveRefund(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != 5) {
            throw new BizException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(6);
        orderMapper.updateById(order);
        for (OrderItem item : itemsOf(orderId)) {
            productService.restoreStock(item.getProductId(), item.getQuantity());
        }
    }

    public PageResult<OrderVO> pageBuyer(Long userId, OrderQuery query) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(query.getStatus() != null, Order::getStatus, query.getStatus())
                .like(StringUtils.hasText(query.getOrderNo()), Order::getOrderNo, query.getOrderNo())
                .orderByDesc(Order::getCreateTime);
        return pageOf(wrapper, query);
    }

    public PageResult<OrderVO> pageSeller(Long shopId, OrderQuery query) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getShopId, shopId)
                .eq(query.getStatus() != null, Order::getStatus, query.getStatus())
                .like(StringUtils.hasText(query.getOrderNo()), Order::getOrderNo, query.getOrderNo())
                .orderByDesc(Order::getCreateTime);
        return pageOf(wrapper, query);
    }

    public PageResult<OrderVO> pageAdmin(OrderQuery query) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(query.getStatus() != null, Order::getStatus, query.getStatus())
                .like(StringUtils.hasText(query.getOrderNo()), Order::getOrderNo, query.getOrderNo())
                .orderByDesc(Order::getCreateTime);
        return pageOf(wrapper, query);
    }

    private PageResult<OrderVO> pageOf(LambdaQueryWrapper<Order> wrapper, OrderQuery query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        List<Order> list = orderMapper.selectList(wrapper);
        PageInfo<Order> info = new PageInfo<>(list);
        return PageResult.of(info.getTotal(), query.getPageNum(), query.getPageSize(), toVOList(list));
    }

    public OrderVO detail(Long orderId, Long userId, boolean admin) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!admin && !order.getUserId().equals(userId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return toVOList(List.of(order)).get(0);
    }

    public List<OrderItem> itemsOf(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
    }

    private List<OrderVO> toVOList(List<Order> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }
        List<Long> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .in(OrderItem::getOrderId, orderIds));
        Map<Long, List<OrderItem>> itemMap = items.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        Set<Long> shopIds = orders.stream().map(Order::getShopId).collect(Collectors.toSet());
        Map<Long, String> shopNames = shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(Shop::getId, Shop::getName));

        Set<String> reviewedKeys = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                        .in(Review::getOrderId, orderIds)).stream()
                .map(r -> r.getOrderId() + "-" + r.getProductId())
                .collect(Collectors.toSet());

        List<OrderVO> rows = new ArrayList<>();
        for (Order order : orders) {
            OrderVO vo = new OrderVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setShopId(order.getShopId());
            vo.setShopName(shopNames.get(order.getShopId()));
            vo.setStatus(order.getStatus());
            vo.setStatusText(statusText(order.getStatus()));
            vo.setTotalAmount(order.getTotalAmount());
            vo.setPayAmount(order.getPayAmount());
            vo.setFreight(order.getFreight());
            vo.setReceiverName(order.getReceiverName());
            vo.setReceiverPhone(order.getReceiverPhone());
            vo.setReceiverAddress(order.getReceiverAddress());
            vo.setRemark(order.getRemark());
            vo.setCreateTime(order.getCreateTime());
            vo.setPayTime(order.getPayTime());
            vo.setShipTime(order.getShipTime());
            vo.setFinishTime(order.getFinishTime());
            List<OrderVO.Item> itemVOs = new ArrayList<>();
            for (OrderItem item : itemMap.getOrDefault(order.getId(), List.of())) {
                OrderVO.Item iv = new OrderVO.Item();
                iv.setId(item.getId());
                iv.setProductId(item.getProductId());
                iv.setProductName(item.getProductName());
                iv.setProductImage(item.getProductImage());
                iv.setPrice(item.getPrice());
                iv.setQuantity(item.getQuantity());
                iv.setSubtotal(item.getSubtotal());
                iv.setReviewed(reviewedKeys.contains(order.getId() + "-" + item.getProductId()));
                itemVOs.add(iv);
            }
            vo.setItems(itemVOs);
            rows.add(vo);
        }
        return rows;
    }

    public static String statusText(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 0 -> "待付款";
            case 1 -> "待发货";
            case 2 -> "待收货";
            case 3 -> "已完成";
            case 4 -> "已取消";
            case 5 -> "退款中";
            case 6 -> "已退款";
            default -> "未知";
        };
    }

    private Order requireOwned(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return order;
    }

    private String nextOrderNo() {
        return "HT" + LocalDateTime.now().format(NO_FORMAT)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private record Line(Product product, int quantity, Long cartId) {
    }
}
