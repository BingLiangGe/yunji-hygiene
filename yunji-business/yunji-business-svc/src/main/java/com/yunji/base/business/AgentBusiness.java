package com.yunji.base.business;

import com.google.common.collect.Lists;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.consumer.BaseDataConsumer;
import com.yunji.base.dto.AgentDTO;
import com.yunji.base.dto.AgentFieldDTO;
import com.yunji.base.enums.AgentMode;
import com.yunji.base.enums.ScaleTypes;
import com.yunji.base.service.*;
import com.yunji.base.vo.DefaultCreateVO;
import com.yunji.cabinet.bo.CabinetBO;
import com.yunji.cabinet.bo.CabinetCountBO;
import com.yunji.cabinet.bo.CabinetListQueryBO;
import com.yunji.cabinet.context.convert.ContainerTemplateConvert;
import com.yunji.cabinet.domain.CabinetTemplateCellDO;
import com.yunji.cabinet.domain.CabinetTemplateDO;
import com.yunji.cabinet.enums.UseStatus;
import com.yunji.cabinet.service.ICabinetTemplateCellService;
import com.yunji.cabinet.service.ICabinetTemplateService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.model.domain.AgentDO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.DecimalUtils;
import com.yunji.common.utils.SecurityUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.order.bo.ExistsOrderBO;
import com.yunji.order.emuns.OrderStatusEnum;
import com.yunji.product.bo.ProductAgentUpdateBO;
import com.yunji.product.bo.ProductListQueryBO;
import com.yunji.product.domain.ProductAgentDO;
import com.yunji.product.domain.ProductDO;
import com.yunji.product.enums.GrantTypes;
import com.yunji.product.params.ProductParam;
import com.yunji.product.service.IProductAgentService;
import com.yunji.product.service.IProductService;
import com.yunji.system.service.ISysConfigService;
import com.yunji.system.service.ISysRoleService;
import com.yunji.system.service.TokenService;
import com.yunji.system.service.impl.SysUserServiceImpl;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class AgentBusiness extends BaseBusiness {
    @Resource
    SiteService siteService;

    @Resource
    StaffService staffService;

    @Resource
    AgentService agentService;

    @Resource
    ISysRoleService roleService;

    @Resource
    SysUserServiceImpl userService;

    @Resource
    IProductService productService;

    @Resource
    AgentSiteService agentSiteService;

    @Resource
    IProductAgentService productAgentService;

    @Resource
    ICabinetTemplateService cabinetTemplateService;

    @Resource
    ICabinetTemplateCellService cabinetTemplateCellService;

    @Resource
    ISysConfigService configService;

    @Resource
    TokenService tokenService;

    @Resource
    ContainerService cabinetService;

    @Resource
    BelongService belongService;

    private static final String MIN_AGENT_SCALE = "sys.agent.minScale";

    private static final String MAX_AGENT_SCALE = "sys.agent.maxScale";

    private static final String MAX_CABINET_LIMIT = "sys.cabinet.maxLimit";

    private static final String ERROR_CREATE = "新增代理失败";
    private static final String ERROR_UPDATE = "修改代理失败";
    @Resource
    private BaseDataConsumer baseDataConsumer;

    public AgentDO select(Long id) {
        return agentService.select(id);
    }

    /**
     * @param dto 代理商信息
     * @Title checkAgentInfo
     * @Desc 校验代理信息
     * @Date 2024-08-16 13:53:54.194
     */
    private void checkAgentInfo(AgentDTO dto) {
        String agentName = dto.getAgentName();
        Assert.isTrue(BeanUtils.isNotNull(agentName), ErrorEnum.CHECKED_311001.getText());
        Assert.isTrue((agentName.length() <= 15), ErrorEnum.CHECKED_311002.getText());
        String phone = dto.getAgentTel();
        Assert.isTrue(BeanUtils.isNotNull(phone), ErrorEnum.CHECKED_111003.getText());
        Assert.isTrue(phone.matches("1\\d{10}"), ErrorEnum.CHECKED_111004.getText());
        String region = dto.getRegion();
        Assert.isTrue(BeanUtils.isNotNull(region), ErrorEnum.CHECKED_111005.getText());
        Assert.isTrue((region.length() <= 25), ErrorEnum.CHECKED_111006.getText());
        String password = dto.getPassword();
        if (BeanUtils.isNotNull(password)) {
            Assert.isTrue(password.matches("^[A-Za-z0-9]{6,12}$"), ErrorEnum.CHECKED_111008.getText());
        }
        Integer cabinetLimit = dto.getContainerLimit();
        Assert.isTrue(BeanUtils.isNotNull(cabinetLimit), ErrorEnum.CHECKED_311003.getText());
        String maxCabinetLimit = configService.selectConfigByKey(MAX_CABINET_LIMIT);
        Integer maxAgentLimit = BeanUtils.getInteger(maxCabinetLimit, 9999);
        Assert.isTrue((cabinetLimit <= maxAgentLimit), ErrorEnum.CHECKED_311006.getText());
        final BigDecimal fullRatio = new BigDecimal(100);
        BigDecimal platformScale = dto.getPlatformScale();
        Assert.isTrue(BeanUtils.isNotNull(platformScale), ErrorEnum.CHECKED_311004.getText());
        Assert.isTrue(!DecimalUtils.more(platformScale, fullRatio), ErrorEnum.CHECKED_311007.getText());
        BigDecimal agentScale = dto.getAgentScale();
        Assert.isTrue(BeanUtils.isNotNull(agentScale), ErrorEnum.CHECKED_311005.getText());
        Assert.isTrue(!DecimalUtils.more(agentScale, fullRatio), ErrorEnum.CHECKED_311008.getText());
        Assert.isTrue(DecimalUtils.compare(agentScale.add(platformScale), fullRatio), ErrorEnum.CHECKED_311009.getText());
        Integer cooperateWay = dto.getCooperateWay();
        if (!BeanUtils.equals(cooperateWay, AgentMode.SELF_SUPPORT.getCode())) {
            return;
        }
        String minAgentScale = configService.selectConfigByKey(MIN_AGENT_SCALE);
        String maxAgentScale = configService.selectConfigByKey(MAX_AGENT_SCALE);
        Assert.isTrue(BeanUtils.isNotNull(minAgentScale), "未找到系统配置最小比例");
        Assert.isTrue(BeanUtils.isNotNull(maxAgentScale), "未找到系统配置最高比例");
        BigDecimal minScale = new BigDecimal(minAgentScale);
        BigDecimal maxScale = new BigDecimal(maxAgentScale);
        Assert.isTrue(!DecimalUtils.more(agentScale, maxScale), "代理分润超出可配置最高值");
        Assert.isTrue(!DecimalUtils.less(agentScale, minScale), "代理分润低于可配置最小值");
    }

    /**
     * @param dto 代理信息
     * @Title handBelong
     * @Desc 处理所属信息
     * @Date 2024-08-19 18:04:16.196
     * @Return Belong 代理所属信息
     */
    private BelongDO handBelong(AgentDTO dto) {
        BelongDO belong = new BelongDO();
        belong.setBelongName(dto.getAgentName());
        belong.setBelongType(UserType.AGENT.getCode());
        belong.setScaleType(ScaleTypes.RATIO.getCode());
        Integer agentMode = dto.getCooperateWay();
        BigDecimal scaleRatio = BeanUtils.getDecimal(dto.getAgentScale());
        belong.setAgentMode(agentMode);
        belong.setScaleRatio(scaleRatio);
        BigDecimal fullRatio = new BigDecimal(100);
        BigDecimal deductRatio = fullRatio.subtract(scaleRatio);
        belong.setDeductRatio(deductRatio);
        Assert.isTrue(belongService.create(belong), ERROR_CREATE);
        return belong;
    }

    /**
     * @param dto 代理商信息
     * @Title createAccount
     * @Desc 创建代理用户信息
     * @Date 2024-08-16 11:52:55.848
     * @Return SysUser 用户信息
     */
    private SysUserDO createAccount(AgentDTO dto) {
        SysUserDO user = new SysUserDO();
        String phone = dto.getAgentTel();
        user.setUserName(phone);
        user.setPhonenumber(phone);
        user.setNickName(dto.getAgentName());
        user.setMainAccount(LogicCode.YES);
        Long belongId = dto.getBelongId();
        user.setBelongId(belongId);
        String rawPassword = dto.getPassword();
        String password = BeanUtils.isNotNull(rawPassword) ? rawPassword : phone.substring(phone.length() - 6);
        user.setPassword(SecurityUtils.encryptPassword(password));
        String roleType = UserType.AGENT.getCode();
        // 根据权限标识符找到代理角色ID
        Long roleId = roleService.selectRoleByRoleCode(roleType);
        Assert.isTrue(BeanUtils.isNotNull(roleId), "没找到代理角色ID");
        Long[] roles = {roleId};
        user.setRoleIds(roles);
        user.setUserType(roleType);
        return user;
    }

    /**
     * @param product 商品信息
     * @Title handlePriceLimit
     * @Desc 处理商品价格限制
     * @Date 2024-08-16 14:17:30.396
     * @Return BigDecimal 最终销售价格
     */
    private BigDecimal handlePriceLimit(ProductDO product) {
        BigDecimal discountPrice = product.getDiscountPrice();
        BigDecimal minDiscountPrice = product.getMinDiscountPrice();
        logs.info("【商品价格】商品价格：{}, 最小价格限制:{}", discountPrice, minDiscountPrice);
        discountPrice = DecimalUtils.less(discountPrice, minDiscountPrice) ? minDiscountPrice : discountPrice;

        BigDecimal maxDiscountPrice = product.getMaxDiscountPrice();
        logs.info("【商品价格】商品价格：{}, 最大价格限制:{}", discountPrice, maxDiscountPrice);
        discountPrice = DecimalUtils.more(discountPrice, maxDiscountPrice) ? maxDiscountPrice : discountPrice;

        logs.info("【商品价格】实际商品价格:{}", discountPrice);
        return discountPrice;
    }

    /**
     * @param dto 代理商信息
     * @Title create
     * @Desc 创建代理信息
     * @Date 2024-08-22 15:47:47.307
     */
    @Transactional
    public DefaultCreateVO create(AgentDTO dto) {
        // 校验信息是否合法
        checkAgentInfo(dto);

        String phone = dto.getAgentTel();
        logs.info("【新增代理】代理手机号:{}", phone);
        SysUserDO check = new SysUserDO();
        check.setUserName(phone);
        check.setUserType(UserType.AGENT.getCode());
        Assert.isTrue(userService.checkUserNameUnique(check), ErrorEnum.BUSINESS_121001.getText());

        BelongDO belong = handBelong(dto);
        Long belongId = belong.getBelongId();
        logs.info("【新增代理】代理所属ID:{}", belongId);
        dto.setBelongId(belongId);

        SysUserDO user = createAccount(dto);

        AgentDO agent = new AgentDO();
        BeanUtils.clone(dto, agent);

        agent.setBelongId(belongId);
        Assert.isTrue(agentService.create(agent), ERROR_CREATE);

        Long agentId = agent.getId();
        logs.info("【新增代理】代理ID:{}", agentId);

        LoginInfo login = tokenService.getUser();
        Long currentBelongId = login.getBelongId();

        // 授权商品
        ProductListQueryBO param = new ProductListQueryBO();
        param.setGrantType(GrantTypes.ALL_GRANT.getCode());
        param.setBelongId(currentBelongId);
        List<ProductDO> list = productService.searchProductPrice(param);

        ArrayList<ProductAgentDO> createList = new ArrayList<>();
        for (ProductDO product : list) {
            ProductAgentDO productAgent = new ProductAgentDO();

            // 代理信息
            productAgent.setAgentId(agentId);
            productAgent.setUserType(UserType.AGENT.getCode());

            productAgent.setBelongId(belongId);
            // 产品信息
            Long productId = product.getId();
            productAgent.setProductId(productId);
            BigDecimal discountPrice = handlePriceLimit(product);
            logs.info("【新增代理】商品ID:{}, 折扣价格:{}", productId, discountPrice);

            BigDecimal salePrice = product.getPrice();
            BigDecimal costPrice = product.getCostPrice();
            logs.info("【新增代理】销售价格:{},成本价格:{}", salePrice, costPrice);

            productAgent.setPrice(salePrice);
            productAgent.setDiscountPrice(discountPrice);
            productAgent.setCostPrice(costPrice);

            productAgent.setAgentName(agent.getAgentName());
            productAgent.setProductName(product.getProductName());

            // 代理价格
            productAgent.setAgentPrice(discountPrice);

            // 初始状态
            productAgent.setStatus(UseStatus.ENABLE.getCode());
            productAgent.setDelFlag(UseStatus.ENABLE.getCode());

            createList.add(productAgent);
        }

        Assert.isTrue((userService.insertUser(user) > 0), ERROR_CREATE);
        Long userId = user.getUserId();
        logs.info("【新增代理】代理用户ID:{}", userId);

        createList.forEach(c -> productAgentService.create(c));

        BelongDO updateBelong = new BelongDO();
        updateBelong.setBelongId(belongId);
        // 数据对齐
        updateBelong.setParentId(belongId);
        updateBelong.setAgentId(agentId);
        updateBelong.setUserId(userId);
        Assert.isTrue(belongService.update(updateBelong), ERROR_CREATE);

        AgentDO updateAgent = new AgentDO();
        updateAgent.setId(agentId);
        updateAgent.setUserId(userId);
        Assert.isTrue(agentService.update(updateAgent), ERROR_CREATE);

        List<ProductDO> productDOS = productService.searchList(new ProductParam());
        if (!productDOS.isEmpty()) {
            Long productId = productDOS.get(0).getId();
            CabinetTemplateDO template = ContainerTemplateConvert.agentDefaultTemplate(agentId, belongId);
            cabinetTemplateService.create(template);
            CabinetTemplateCellDO cell = ContainerTemplateConvert.agentDefaultTemplateCell(template.getTemplateId(), productId, 1);
            cabinetTemplateCellService.create(cell);
        }
        return new DefaultCreateVO(agentId,!productDOS.isEmpty());
    }

    /**
     * @param dto 代理商信息
     * @Title update
     * @Desc 更新代理信息
     * @Date 2024-08-23 14:10:58.573
     */
    @Transactional
    public void update(AgentDTO dto) {
        Long id = dto.getId();
        Assert.isTrue(BeanUtils.isNotNull(id), "未找到代理信息");
        AgentDO origin = agentService.select(id);
        Assert.isTrue(BeanUtils.isNotNull(origin), "未找到代理信息");
        String phone = dto.getAgentTel();
        checkAgentInfo(dto);
        // 多个主账号无效
        Long agentId = dto.getUserId();
        SysUserDO checkUser = new SysUserDO();
        checkUser.setUserId(agentId);
        checkUser.setUserName(phone);
        checkUser.setUserType(UserType.AGENT.getCode());
        Assert.isTrue(userService.checkUserNameUnique(checkUser), ErrorEnum.BUSINESS_121001.getText());
        // 合作代理将 网点分润随代理波动
        Integer agentMode = dto.getCooperateWay();
        // 校验当前货柜是否达到代理商上限
        int count = cabinetService.countCabinet(CabinetCountBO.builder().agentId(agentId).build());
        Integer limit = dto.getContainerLimit();
        Assert.isTrue((count <= limit), ErrorEnum.BUSINESS_312001.getText());
        // 找到该代理商修改信息
        SysUserDO user = userService.selectUserById(agentId);
        Assert.isTrue(BeanUtils.isNotNull(user), "未找到代理账号");
        user.setUserName(phone);
        user.setNickName(dto.getAgentName());
        user.setPhonenumber(phone);
        String password = dto.getPassword();
        if (password != null) {
            user.setPassword(SecurityUtils.encryptPassword(password));
        }
        Long belongId = user.getBelongId();
        BigDecimal scaleRatio = BeanUtils.getDecimal(dto.getAgentScale());
        BelongDO belong = new BelongDO();
        belong.setBelongId(belongId);
        belong.setBelongName(dto.getAgentName());
        belong.setScaleRatio(scaleRatio);
        belong.setAgentMode(agentMode);
        BigDecimal fullRatio = new BigDecimal(100);
        BigDecimal deductRatio = fullRatio.subtract(scaleRatio);
        belong.setDeductRatio(deductRatio);
        AgentDO agent = new AgentDO();
        BeanUtils.clone(dto, agent);
        Integer cooperateWay = dto.getCooperateWay();
        if (Objects.equals(AgentMode.AGENT_SUPPORT.getCode(), cooperateWay)) {
            List<BelongDO> belongDOList = belongService.listByAgentId(UserType.SITE.getCode(), agentId);
            if (BeanUtils.isNotNull(belongDOList)) {
                BigDecimal agentScale = BeanUtils.getDecimal(dto.getAgentScale());
                for (BelongDO b : belongDOList) {
                    BigDecimal siteScale = BeanUtils.getDecimal(b.getScaleRatio());
                    if (!DecimalUtils.more(siteScale, agentScale)) {
                        continue;
                    }
                    b.setBelongId(belongId);
                    b.setScaleRatio(siteScale);
                    belongService.update(b);
                }
            }
        }
        Assert.isTrue(belongService.update(belong), ERROR_UPDATE);
        Assert.isTrue((userService.updateAgentUser(user) > 0), ERROR_UPDATE);
        Assert.isTrue(agentService.update(agent), ERROR_UPDATE);
    }

    /**
     * @param agentId 代理商ID
     * @Title handleSite
     * @Desc 处理网点信息
     * @Date 2024-09-19 16:06:34.520
     * @Return List<Long> 用户ID集合
     */
    private List<Long> handleSite(Long agentId) {
        logs.info("【删除代理商】代理ID:{}", agentId);
        List<BelongDO> list = belongService.listByAgentId(agentId);
        if (BeanUtils.isNull(list)) {
            return Collections.emptyList();
        }

        List<Long> userIds = list.stream().map(BelongDO::getUserId).collect(Collectors.toList());
        List<Long> siteIds = list.stream().map(BelongDO::getSiteId).filter(BeanUtils::isNotNull).collect(Collectors.toList());
        for (Long siteId : siteIds) {
            Assert.isTrue(siteService.delete(siteId), "删除失败");
            Assert.isTrue(agentSiteService.delete(siteId), "删除失败");
        }
        //FIXME 删除代理审核 siteAuditService.deleteByAgentId(agentId);
        return userIds;
    }

    /**
     * @param id 代理商ID
     * @Title delete
     * @Desc 删除代理信息
     * @Date 2024-08-23 14:12:01.084
     */
    @Transactional
    public void delete(Long id) {
        logs.info("【删除订单】代理ID:{}", id);
        AgentDO agent = agentService.select(id);
        Assert.isTrue(BeanUtils.isNotNull(agent), "未找到代理商信息");
        Long belongId = agent.getBelongId();
        logs.info("【删除代理商】代理商ID:{}", belongId);
        // 查看当前代理关联的网点
        List<CabinetBO> cabinets = cabinetService.searchList(CabinetListQueryBO.builder().agentId(id).build());
        Assert.isTrue(BeanUtils.isNull(cabinets), "当前代理商下有货柜");
        // 查看当前代理关联的员工
        List<StaffDO> staffList = staffService.listByAgentId(id);
        Assert.isTrue(BeanUtils.isNull(staffList), "当前代理商下有员工");
        //查看和当前代理有关的交易成功订单数据
        boolean rs = baseDataConsumer.existsOrder(ExistsOrderBO.builder()
                .statusList(Lists.newArrayList(OrderStatusEnum.PAY_SUCCESS.getCode())).agentId(id).build());
        Assert.isTrue(!rs, "有订单数据不能删除");
        List<Long> userIds = handleSite(id);
        for (Long userId : userIds) {
            userService.deleteUserById(userId);
        }
        Assert.isTrue(agentService.delete(id), "删除失败");
        productAgentService.updateByBO(ProductAgentUpdateBO.builder().agentId(id).status(LogicCode.YES).build());
        Assert.isTrue(belongService.deleteById(belongId), "删除失败");
        cabinetTemplateService.deleteByBelongId(belongId);
    }

    /**
     * @Title getAgentInfo
     * @Desc 获取代理信息
     * @Date 2024-08-23 10:34:33.823
     * @Return AgentDTO 代理商信息
     */
    public AgentDO getAgentInfo() {
        LoginInfo user = tokenService.getUser();
        Assert.isTrue(BeanUtils.isNotNull(user), "请登录系统后访问");
        Long belongId = user.getBelongId();
        logs.info("【代理商信息】所属ID:{}", belongId);
        AgentDO dto = agentService.selectBelong(belongId);
        Assert.isTrue(BeanUtils.isNotNull(dto), "未找到代理商信息");
        return dto;
    }

    /**
     * @Title getAgentScaleRatio
     * @Desc 获取当前代理分润比例
     * @Date 2024-08-23 17:36:05.170
     * @Return BigDecimal 代理分润比例
     */
    public BigDecimal getAgentScaleRatio() {
        LoginInfo user = tokenService.getUser();
        Long belongId = user.getBelongId();
        logs.info("【商品信息】当前用户所属ID:{}", belongId);
        AgentDO agentDO = agentService.selectBelong(belongId);
        if (agentDO == null) {
            return null;
        }
        BigDecimal platformScale = agentDO.getPlatformScale();
        return (new BigDecimal(100).subtract(platformScale));
    }


    /**
     * @param name 名称信息
     * @Title searchName
     * @Desc 搜索匹配名称信息
     * @Date 2024-08-23 14:45:47.399
     * @Return List<String> 匹配名称集合
     */
    public List<String> searchName(String name) {
        Assert.isTrue((name.length() <= 15), "输入用户昵称不合规");
        AgentFieldDTO param = new AgentFieldDTO();
        param.setAgentName(name);
        param.setSearchFiled("agent_name");
        List<String> list = agentService.searchTableFiled(param);
        return BeanUtils.isNotNull(list) ? list : new ArrayList<>();
    }

    /**
     * @param phone 手机号码
     * @Title searchPhone
     * @Desc 搜索匹配手机号信息
     * @Date 2024-08-23 14:44:45.652
     * @Return List<String> 匹配手机号集合
     */
    public List<String> searchPhone(String phone) {
        Assert.isTrue(phone.matches("^\\d{0,11}$"), "输入手机号不合规");
        AgentFieldDTO param = new AgentFieldDTO();
        param.setAgentTel(phone);
        param.setSearchFiled("agent_tel");
        List<String> list = agentService.searchTableFiled(param);
        return BeanUtils.isNotNull(list) ? list : new ArrayList<>();
    }

    public void changeLoginStatus(Long agentId, Integer status) {
        AgentDO agent = BaseCache.getAgent(agentId);
        AgentDO updateAgent = new AgentDO();
        updateAgent.setId(agentId);
        updateAgent.setStatus(status);
        agentService.update(updateAgent);
        SysUserDO user = BaseCache.getUser(agent.getUserId());
        userService.updateUserStatus(user.getUserId(), status);
        TokenService.removeByBelongId(user.getBelongId());
        TokenService.removeByBelongIds(belongService.getBelongIds(user.getBelongId()));
    }
}