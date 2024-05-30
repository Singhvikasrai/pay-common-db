package com.innovatio.pay.dao.impl;

import com.innovatio.pay.dao.AbstractDao;
import com.innovatio.pay.dao.MemberDao;
import com.innovatio.pay.model.User;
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
public class MemberDaoImpl extends AbstractDao<User> implements MemberDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(MemberDaoImpl.class);

    @PersistenceContext
    private EntityManager manager;

    public MemberDaoImpl() {
        setClazz(User.class);
    }

    @Override
    public User getUserByEmailId(final String emailId) {
        LOGGER.info("Called : getUserByEmailId");
        CriteriaBuilder builder = manager.getCriteriaBuilder();
        CriteriaQuery<User> criteria = builder.createQuery(User.class);
        Root<User> user = criteria.from(User.class);
        criteria.select(user);
        criteria.where(builder.equal(user.get("email"), emailId));
        try {
            return manager.createQuery(criteria).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public User getUser(final String userName) {
        LOGGER.info("Called : getUser");
        CriteriaBuilder builder = manager.getCriteriaBuilder();
        CriteriaQuery<User> criteria = builder.createQuery(User.class);
        Root<User> user = criteria.from(User.class);
        criteria.select(user);
        criteria.where(builder.or(builder.equal(builder.lower(user.get("email")), builder.lower(builder.literal(userName))),
                builder.equal(builder.lower(user.get("mobileNumber")), builder.lower(builder.literal(userName))),
                builder.equal(builder.lower(user.get("employeeId")), builder.lower(builder.literal(userName))),
                builder.equal(builder.lower(user.get("accountNumber")), builder.lower(builder.literal(userName))),
                builder.equal(builder.lower(user.get("customerId")), builder.lower(builder.literal(userName)))));
        try {
            return manager.createQuery(criteria).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

}
