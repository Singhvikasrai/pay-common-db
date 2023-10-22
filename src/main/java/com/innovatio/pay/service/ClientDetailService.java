package com.innovatio.pay.service;

import com.innovatio.pay.model.Client;
import org.springframework.security.oauth2.provider.ClientDetailsService;

public interface ClientDetailService extends ClientDetailsService {

    @Override
    Client loadClientByClientId(String clientId);

    void evictAllCache();

    void evictCache(String clientId);

}
