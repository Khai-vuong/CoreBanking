package com.corebanking.accountstatushistory;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class AccountStatusHistorySwagger {
    private AccountStatusHistorySwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Account Status History", description = "Audit records for account status changes")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }
}
