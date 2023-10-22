package com.innovatio.pay.dao.impl;

import com.innovatio.pay.dao.AbstractDao;
import com.innovatio.pay.dao.ClientDao;
import com.innovatio.pay.model.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

@Component
@Transactional
@Repository
public class ClientDaoImpl extends AbstractDao<Client> implements ClientDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClientDaoImpl.class);

    @PersistenceContext
    private EntityManager manager;

    public ClientDaoImpl() {
        setClazz(Client.class);
    }

    @Override
    public Client findByClientId(String clientId) {
        LOGGER.info("Called : findByClientId");
        CriteriaBuilder builder = manager.getCriteriaBuilder();
        CriteriaQuery<Client> criteria = builder.createQuery(Client.class);
        Root<Client> client = criteria.from(Client.class);
        criteria.select(client);
        criteria.where(builder.equal(client.get("clientId"), clientId));
        try {
            return manager.createQuery(criteria).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

}
