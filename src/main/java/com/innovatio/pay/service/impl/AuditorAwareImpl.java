package com.innovatio.pay.service.impl;

import com.innovatio.pay.service.BaseService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String>, BaseService {

    @Override
    public Optional<String> getCurrentAuditor() {
        String username = getCurrentUsername();
        return Optional.of(StringUtils.isNotEmpty(username) ? username : "SYSTEM");
    }
}
