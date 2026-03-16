package com.management.user.feign;

import com.management.user.Utils.CommonConstants;
import com.management.user.Utils.CookieUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.management.user.tenant.TenantContext;

import static com.management.user.Utils.CommonConstants.ACCESS_TOKEN;

@Component
public class FeignTenantRequestInterceptor implements RequestInterceptor {

    @Autowired
    HttpServletRequest request;
    @Override
    public void apply(RequestTemplate template) {
        String tenantId = TenantContext.getTenant();  // get from ThreadLocal
        if (tenantId != null) {
            template.header(CommonConstants.TENANT_HEADER, tenantId);
        }
        template.header("Authorization", CookieUtil.getCookie(ACCESS_TOKEN, request));
    }
}
