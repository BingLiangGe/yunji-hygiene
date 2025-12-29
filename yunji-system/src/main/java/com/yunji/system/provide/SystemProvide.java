package com.yunji.system.provide;

import com.yunji.system.service.ISysConfigService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.system.provide
 * @Title: SystemProvide
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-02 16:25:52      V1.0        HuaAo       新建类
 */
@Component
public class SystemProvide {

    @Resource
    ISysConfigService sysConfigService;

    //    public void deleteUserToken(Long belongId) {
//        // 找到当前belongId的用户 退出登录
//        SysUserDO userParam = new SysUserDO();
//        userParam.setBelongId(belongId);
//        List<SysUserDO> userList = sysUserService.searchUserList(userParam);
//        for (SysUserDO user : userList) {
//            String redisToken = StringUtils.format(Constants.REDIS_BELONG_UUID, belongId) + user.getUserId();
//            if (redisCache.hasKey(redisToken)) {
//                String uuid = redisCache.get(redisToken);
//                redisCache.delete(uuid);
//                redisCache.delete(redisToken);
//            }
//        }
//
//    }
    public String selectConfigByKey(String configKey) {
        return sysConfigService.selectConfigByKey(configKey);
    }
}