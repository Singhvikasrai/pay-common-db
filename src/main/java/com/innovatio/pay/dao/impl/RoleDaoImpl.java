package com.innovatio.pay.dao.impl;

import com.innovatio.pay.constants.Constants;
import com.innovatio.pay.dao.AbstractDao;
import com.innovatio.pay.dao.RoleDao;
import com.innovatio.pay.model.Role;
import org.apache.commons.lang3.StringUtils;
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
import java.util.List;

@Component
@Transactional
@Repository
public class RoleDaoImpl extends AbstractDao<Role> implements RoleDao {

    private static final Logger LOGGER = LoggerFactory.getLogger(RoleDaoImpl.class);

    @PersistenceContext
    private EntityManager manager;

    public RoleDaoImpl() {
        setClazz(Role.class);
    }

    @Override
    public List<Role> getRoles(String searchValue, Integer pageSize, Integer offSet, String sort, String sortOrder) {
        LOGGER.info("Called : getRoles");
        CriteriaBuilder builder = manager.getCriteriaBuilder();
        CriteriaQuery<Role> criteria = builder.createQuery(Role.class);
        Root<Role> role = criteria.from(Role.class);
        criteria.select(role);
        getRolesQuery(searchValue, builder, criteria, role);
        criteria.orderBy(Constants.ASCENDING.equalsIgnoreCase(sortOrder) ? builder.asc(role.get(sort)) : builder.desc(role.get(sort)));
        return pageSize == null || pageSize == 0 ? manager.createQuery(criteria).getResultList() : manager.createQuery(criteria).setFirstResult(offSet * pageSize).setMaxResults(pageSize).getResultList();
    }

    @Override
    public Long getRolesCount(String searchValue) {
        LOGGER.info("Called : getRolesCount");
        CriteriaBuilder builder = manager.getCriteriaBuilder();
        CriteriaQuery<Long> criteria = builder.createQuery(Long.class);
        Root<Role> role = criteria.from(Role.class);
        criteria.select(builder.count(role));
        getRolesQuery(searchValue, builder, criteria, role);
        try {
            return manager.createQuery(criteria).getSingleResult();
        } catch (NoResultException e) {
            return 0L;
        }
    }

    private void getRolesQuery(String searchValue, CriteriaBuilder builder, CriteriaQuery<?> criteria, Root<?> role) {
        LOGGER.info("Called : getRolesQuery");
        if (StringUtils.isNotEmpty(searchValue)) {
            criteria.where(builder.or(builder.like(builder.lower(role.get("roleName")), builder.lower(builder.literal(("%" + searchValue + "%")))),
                    builder.like(builder.lower(role.get("roleNameSw")), builder.lower(builder.literal(("%" + searchValue + "%"))))));
        }
    }

    @Override
    public Role getRoleByName(String roleName) {
        LOGGER.info("Called : getRoleByName");
        CriteriaBuilder builder = manager.getCriteriaBuilder();
        CriteriaQuery<Role> criteria = builder.createQuery(Role.class);
        Root<Role> role = criteria.from(Role.class);
        criteria.select(role);
        criteria.where(builder.or(builder.like(builder.lower(role.get("roleName")), builder.lower(builder.literal((roleName)))),
                builder.like(builder.lower(role.get("roleNameSw")), builder.lower(builder.literal((roleName))))));
        try {
            return manager.createQuery(criteria).getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
