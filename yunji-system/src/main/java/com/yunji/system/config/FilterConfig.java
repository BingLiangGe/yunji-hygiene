package com.yunji.system.config;

import com.yunji.common.utils.StringUtils;
import com.yunji.system.filter.RepeatableFilter;
import com.yunji.system.filter.XssFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
import javax.servlet.DispatcherType;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.core.Ordered.HIGHEST_PRECEDENCE;
import static org.springframework.core.Ordered.LOWEST_PRECEDENCE;

/**
 * Filter配置
 *
 * @author yunji
 */
@Configuration
public class FilterConfig {
    @Value("${xss.excludes}")
    private String excludes;

    @Value("${xss.urlPatterns}")
    private String urlPatterns;

    @Resource
    private XssFilter xss;

//    @Resource
//    private WechatFilter wechat;

    @Resource
    private RepeatableFilter repeatable;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Bean
    @ConditionalOnProperty(value = "xss.enabled", havingValue = "true")
    public FilterRegistrationBean xssFilterRegistration() {
        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setFilter(xss);
        registration.addUrlPatterns(StringUtils.split(urlPatterns, ","));
        registration.setName("xssFilter");
        registration.setOrder(HIGHEST_PRECEDENCE);
        Map<String, String> initParameters = new HashMap<>();
        initParameters.put("excludes", excludes);
        registration.setInitParameters(initParameters);
        return registration;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Bean
    public FilterRegistrationBean someFilterRegistration() {
        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setFilter(repeatable);
        registration.addUrlPatterns("/*");
        registration.setName("repeatableFilter");
        registration.setOrder(LOWEST_PRECEDENCE);
        return registration;
    }

//    @Bean
//    @SuppressWarnings({"rawtypes", "unchecked"})
//    public FilterRegistrationBean wechatFilterRegistration() {
//        FilterRegistrationBean registration = new FilterRegistrationBean();
//        registration.setFilter(wechat);
//        registration.addUrlPatterns("/*");
//        registration.setName("wechatFilter");
//        registration.setOrder(HIGHEST_PRECEDENCE);
//        return registration;
//    }
}
