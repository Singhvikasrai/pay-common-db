package com.innovatio.pay.service.impl;

import com.innovatio.pay.dao.ClientDao;
import com.innovatio.pay.model.Client;
import com.innovatio.pay.service.ClientDetailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service("clientDetailService")
public class ClientDetailServiceImpl implements ClientDetailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClientDetailServiceImpl.class);

    @Autowired
    private ClientDao clientDao;

    @Override
    @Cacheable(cacheNames = "clients", key = "#clientId")
    public Client loadClientByClientId(String clientId) {
        LOGGER.info("Called : loadClientByClientId");
        return clientDao.findByClientId(clientId);
    }

    @Override
    @CacheEvict(cacheNames = "clients", allEntries = true)
    public void evictAllCache() {
        LOGGER.info("Received message to evict all cache");
    }

    @Override
    @CacheEvict(value = "clients", key = "#clientId")
    public void evictCache(String clientId) {
        LOGGER.info("Received message to evict cache for clientId {}", clientId);
    }
}
