package com.management.user.tenant;

import com.management.user.Utils.CommonConstants;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver {
    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getTenant();
        return (tenantId != null) ? tenantId : CommonConstants.TENANT_DEFAULT;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
