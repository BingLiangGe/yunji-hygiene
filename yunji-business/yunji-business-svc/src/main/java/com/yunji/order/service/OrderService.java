package com.yunji.order.service;

import com.google.common.collect.Maps;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.order.bo.*;
import com.yunji.order.dao.IOrderDao;
import com.yunji.order.dao.IOrderDetailDao;
import com.yunji.order.dao.IOrderOrdinalDao;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.domain.OrderOrdinalDO;
import com.yunji.order.dto.OrderPageDTO;
import com.yunji.product.bo.ProductOrderBO;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 交易订单服务（Service 层）
 *
 * 说明：
 * - 该类承担“订单主表 OrderDO、订单明细 OrderDetailDO、订单序号表 OrderOrdinalDO”的基础 CRUD 与查询聚合能力
 * - 典型被业务层（OrderBusiness、PaymentBusiness 等）调用，用于落库/查库/更新状态等
 *
 * 设计定位：
 * - 这是“数据访问编排层”（对 DAO 的轻包装），不直接包含复杂业务逻辑
 * - 复杂流程应放在 Business 或 Domain Service 中，这里只做简单校验/空值兜底/批量操作
 *
 * 注意：
 * - 类名叫 OrderService，但注释写 OrderServiceImpl（历史遗留无伤大雅）
 * - 本类目前没有事务控制（@Transactional），如果 createOrder + createOrderDetails 需要强一致，应由上层加事务
 *
 * @Project: yunji-hygiene
 * @Package: com.yunji.order.service.impl（注：你实际 package 是 com.yunji.order.service）
 * @Title: OrderServiceImpl（注：类名是 OrderService）
 * @Description: 交易订单接口实现
 *
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-10 14:10:15      V1.0        HuaAo           新建类
 */
@Service
public class OrderService {

    /**
     * 日志对象
     *
     * 说明：
     * - 这里用 this.getClass()，子类化时可自动识别；但此类不继承也没问题
     * - 当前类里暂时没打印 logs，可用于后续关键行为记录（例如批量保存失败、参数为空等）
     */
    protected final Logger logs = LoggerFactory.getLogger(this.getClass());

    /**
     * 订单主表 DAO
     *
     * 职责：
     * - OrderDO 主表的增删改查
     * - 订单列表分页/条件筛选
     * - 订单状态更新等
     */
    @Resource
    private IOrderDao orderDao;

    /**
     * 订单明细表 DAO
     *
     * 职责：
     * - OrderDetailDO 明细数据的批量保存
     * - 通过订单ID/订单ID集合查询明细列表
     * - 查询订单下的商品名称列表等
     */
    @Resource
    private IOrderDetailDao orderDetailDao;

    /**
     * 订单序号表 DAO（OrderOrdinal）
     *
     * 背景：
     * - 有些业务会把“订单包含的序号/编号/格子序号”等独立做一张表保存
     * - 例如：一个订单可能对应多个货道/格子 ordinal
     */
    @Resource
    private IOrderOrdinalDao orderOrdinalDao;

    /**
     * 批量保存订单序号数据
     *
     * @param orderOrdinals 订单序号列表（通常每条包含 orderId + ordinal 等信息）
     * @return true=保存成功；false=保存失败（具体取决于 ORM/DAO 返回实现）
     *
     * 注意：
     * - 这里没有对空集合做保护：如果 orderOrdinals 为 null，可能在 DAO 层 NPE
     *   你可以考虑加：
     *   if (orderOrdinals == null || orderOrdinals.isEmpty()) return true;
     */
    public boolean saveOrderOrdinals(List<OrderOrdinalDO> orderOrdinals) {
        return orderOrdinalDao.saveBatch(orderOrdinals);
    }

    /**
     * 根据订单ID查询订单明细列表
     *
     * @param orderId 订单主键ID
     * @return 订单明细列表
     *
     * 空值策略：
     * - orderId == null：返回空集合，避免调用方 NPE
     *
     * 使用场景：
     * - 订单详情页：展示该订单购买的商品列表、数量、价格等
     */
    public List<OrderDetailDO> getOrderDetailsByOid(Long orderId) {
        if (orderId == null)
            return Lists.newArrayList();
        return orderDetailDao.getListByOid(orderId);
    }

    /**
     * 根据订单ID集合批量查询明细，并按 orderId 分组返回 Map
     *
     * @param orderIds 订单ID集合
     * @return Map<订单ID, 该订单的明细列表>
     *
     * 空值策略：
     * - orderIds == null 或空：返回空 Map，避免调用方 NPE
     *
     * 性能/使用场景：
     * - 列表页批量查订单后，再批量拉取明细并做聚合展示
     * - 避免 N+1：一次查出所有明细，然后用 groupBy 做分组
     *
     * ConvertDataUtil.getGroupBy(...) 说明：
     * - 第一个参数：Supplier<List<T>>，延迟执行查询
     * - 第二个参数：keyExtractor，按哪个字段分组（这里按 OrderDetailDO::getOrderId）
     */
    public Map<Long, List<OrderDetailDO>> getDetailListMapByOds(List<Long> orderIds) {
        if (orderIds == null || orderIds.isEmpty())
            return Maps.newHashMap();
        return ConvertDataUtil.getGroupBy(
                () -> orderDetailDao.getListByOds(orderIds),
                OrderDetailDO::getOrderId
        );
    }

    /**
     * 按会员维度查询订单列表
     *
     * @param memberBO 查询条件（如 memberId、状态、时间范围等，具体看 ListOrderMemberBO 定义）
     * @return 订单主表列表
     *
     * 使用场景：
     * - 用户订单中心：查看我的订单
     * - 会员维度统计：某会员的历史订单
     */
    public List<OrderDO> orderListByMember(ListOrderMemberBO memberBO) {
        return orderDao.orderListByMember(memberBO);
    }

    /**
     * 订单分页/范围查询
     *
     * @param param 分页参数 + 筛选条件（状态、站点、代理、时间范围等）
     * @return 订单列表（通常是分页后的数据）
     *
     * 注意：
     * - 这里返回 List<OrderDO>，分页信息可能通过 PageHelper/MP 分页插件在外层控制
     * - 如果你需要返回 total/size/pageNo 等，应由上层统一封装 PageResult
     */
    public List<OrderDO> orderScopeList(OrderPageDTO param) {
        return orderDao.orderPage(param);
    }

    /**
     * 根据订单主键ID查询订单
     *
     * @param id 订单ID
     * @return OrderDO（可能为 null：表示不存在）
     */
    public OrderDO getOrderById(Long id) {
        return orderDao.getById(id);
    }

    /**
     * 根据订单编码查询订单
     *
     * @param orderCode 订单号/订单编码（通常是业务订单号，如 YYYYMMDDxxxx）
     * @return OrderDO（可能为 null：表示不存在）
     *
     * 使用场景：
     * - 支付回调：通过订单号找到订单
     * - 客服/运营：用订单号检索
     */
    public OrderDO getOrderByCode(String orderCode) {
        return orderDao.getOrderByCode(orderCode);
    }

    /**
     * 根据二维码相关信息查询订单ID
     *
     * @param bo 二维码查询条件（可能包含：qrCode、containerId、memberId、时间等）
     * @return 订单ID（可能为 null）
     *
     * 使用场景：
     * - 扫码后查“最近一笔订单”
     * - 某些业务：二维码与订单存在绑定关系
     */
    public Long getOrderIdByQrcode(GetOrderQrcodeBO bo) {
        return orderDao.getOrderIdByQrcode(bo);
    }

    /**
     * 判断某二维码对应的订单是否存在
     *
     * @param bo 条件对象（通常包含 qrCode + 其他约束）
     * @return true=存在；false=不存在
     *
     * 使用场景：
     * - 防重复下单：同二维码/同设备短时间内是否已有订单
     */
    public boolean existsQrcodeOrder(GetOrderQrcodeBO bo) {
        return orderDao.existsQrcodeOrder(bo);
    }

    /**
     * 查询可发货/待配送的订单列表（具体语义取决于 ListDeliveryOrderBO 的字段）
     *
     * @param bo 配送查询条件（如站点、状态、时间范围等）
     * @return 订单列表
     *
     * 使用场景：
     * - 配送员/仓库：拉取待发货订单
     * - 后台配送管理：条件筛选
     */
    public List<OrderDO> listDeliveryOrder(ListDeliveryOrderBO bo) {
        return orderDao.listDeliveryOrder(bo);
    }

    /**
     * 查询称重相关订单列表（可能用于称重出货、称重台订单等）
     *
     * @param bo 称重订单查询条件
     * @return 订单列表
     *
     * 使用场景：
     * - 需要称重确认的订单流程
     */
    public List<OrderDO> listScaleOrder(ListScaleOrderBO bo) {
        return orderDao.listScaleOrder(bo);
    }

    /**
     * 创建订单主表记录
     *
     * @param order 订单主表对象（需包含必填字段：订单号、用户ID、金额、状态等）
     * @return true=保存成功；false=保存失败
     *
     * 注意：
     * - 单独保存主表，不含明细
     * - 如果你的业务需要“主表+明细”原子性，应在上层用事务包裹 createOrder + createOrderDetails
     */
    public boolean createOrder(OrderDO order) {
        return orderDao.save(order);
    }

    /**
     * 批量创建订单明细
     *
     * @param details 明细列表（每条需包含 orderId、productId、数量、单价等）
     * @return true=保存成功；false=保存失败
     *
     * 注意：
     * - details 为空或 null 可能导致 DAO 层异常（看实现）
     * - 建议上层先校验 details 非空，或在此处加保护
     */
    public boolean createOrderDetails(List<OrderDetailDO> details) {
        return orderDetailDao.saveBatch(details);
    }

    /**
     * 更新订单主表（按主键更新）
     *
     * @param order 订单对象（必须包含 id；其他字段按 updateById 规则更新）
     * @return true=更新成功；false=更新失败
     *
     * 注意：
     * - updateById 通常是“全字段更新/非空更新”取决于 ORM 配置
     * - 若你只想更新部分字段，建议使用专门的 BO（如 OrderModifyStatusBO）或 updateWrapper
     */
    public boolean updateOrder(OrderDO order) {
        return orderDao.updateById(order);
    }

    /**
     * 更新订单状态（通常是更安全的“只改状态字段”的专用方法）
     *
     * @param orderStatus 状态更新对象（可能包含：orderId、fromStatus、toStatus、更新原因等）
     * @return true=更新成功；false=更新失败
     *
     * 使用场景：
     * - 支付成功：待支付 -> 已支付
     * - 出货完成：已支付 -> 已完成
     * - 取消/退款：状态流转
     *
     * 建议（扩展点）：
     * - 若需要防并发乱序更新，可在 DAO SQL 中加入 where status = fromStatus（CAS）
     */
    public boolean updateOrderStatus(OrderModifyStatusBO orderStatus) {
        return orderDao.updateOrderStatus(orderStatus);
    }

    /**
     * 按状态查询订单列表（可传多个状态）
     *
     * @param status 可变参数：例如 listStatusOrder(1,2,3)
     * @return 订单列表
     *
     * 说明：
     * - Arrays.asList(status) 把可变参数转 List
     * - 若 status 为空（未传），Arrays.asList 会返回空 List，这取决于 DAO 如何处理（可能查全部/查空）
     *   建议调用方明确传值，或你在此处做保护。
     */
    public List<OrderDO> listStatusOrder(Integer... status) {
        return orderDao.listStatusOrder(Arrays.asList(status));
    }

    /**
     * 判断订单是否存在（按条件对象）
     *
     * @param existsOrderBO 条件（可能包含：memberId、orderCode、siteId、状态等）
     * @return true=存在；false=不存在
     *
     * 使用场景：
     * - 防重复下单
     * - 幂等判断：某业务单号是否已生成订单
     */
    public boolean existsOrder(ExistsOrderBO existsOrderBO) {
        return orderDao.existsOrder(existsOrderBO);
    }

    /**
     * 判断某些站点下是否存在订单
     *
     * @param siteIds 站点ID集合
     * @return true=存在订单；false=不存在订单
     *
     * 使用场景：
     * - 删除站点前校验：站点下存在订单则不允许删除/需迁移
     * - 运营统计：站点是否发生过交易
     */
    public boolean existsBySiteIds(List<Long> siteIds) {
        return orderDao.existsBySiteIds(siteIds);
    }

    /**
     * 统计某商品的订单销量/售出数量（按 ProductOrderBO 条件）
     *
     * @param bo 商品订单统计条件（可能包含：productId、时间范围、站点/代理过滤等）
     * @return 销量数量（可能为 null/0 取决于 DAO 实现）
     *
     * 使用场景：
     * - 商品销量排行
     * - 运营报表：统计某商品售卖情况
     */
    public Integer countProductOrderSale(ProductOrderBO bo) {
        return orderDao.countProductOrderSale(bo);
    }

    /**
     * 根据存在性条件获取订单ID
     *
     * @param build ExistsOrderBO（命名 build 可能是调用处 build() 传进来的）
     * @return 订单ID（可能为 null）
     *
     * 使用场景：
     * - 幂等场景：如果已存在则直接拿到 orderId 做后续处理
     */
    public Long getOrderId(ExistsOrderBO build) {
        return orderDao.getOrderId(build);
    }

    /**
     * 查询某订单包含的序号集合（ordinal 列表）
     *
     * @param orderId 订单ID
     * @return ordinal 列表（如 [1,2,3]）
     *
     * 使用场景：
     * - 订单与货道/格子序号绑定：一个订单涉及多个格子出货
     */
    public List<Integer> getOrdinalsByOrderId(Long orderId) {
        return orderOrdinalDao.getOrdinalsByOrderId(orderId);
    }

    /**
     * 查询某订单的商品名称列表
     *
     * @param orderId 订单ID
     * @return 商品名称列表（如 ["湿厕纸", "纸巾", ...]）
     *
     * 使用场景：
     * - 订单列表简要展示：拼接商品名
     * - 消息通知：订单包含哪些商品
     */
    public List<String> getOrderNamesByOrderId(Long orderId) {
        return orderDetailDao.getNamesByOrderId(orderId);
    }
}
