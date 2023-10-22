package com.innovatio.pay.dao;

import org.hibernate.Session;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;

@Transactional
public abstract class AbstractDao<T> {

    private Class<T> clazz;

    @PersistenceContext
    private EntityManager manager;

    public void setClazz(Class<T> clazzToSet) {
        this.clazz = clazzToSet;
    }

    public T find(Long id) {
        return getCurrentSession().get(clazz, id);
    }

    public T find(String id) {
        return getCurrentSession().get(clazz, id);
    }

    public List<T> findAll() {
        CriteriaBuilder builder = manager.getCriteriaBuilder();
        CriteriaQuery<T> criteria = builder.createQuery(clazz);
        Root<T> entity = criteria.from(clazz);
        criteria.select(entity);
        return getCurrentSession().createQuery(criteria).getResultList();
    }

    public T save(T entity) {
        getCurrentSession().saveOrUpdate(entity);
        return entity;
    }

    public void saveAll(List<T> entityList) {
        getCurrentSession().saveOrUpdate(entityList);
    }

    public T update(T entity) {
        return (T) getCurrentSession().merge(entity);
    }

    public void delete(T entity) {
        getCurrentSession().delete(entity);
    }

    public void delete(Long id) {
        T entity = find(id);
        delete(entity);
    }

    public void delete(String id) {
        T entity = find(id);
        delete(entity);
    }

    public List<T> getRevisions() {
        final AuditReader auditReader = AuditReaderFactory.get(manager);
        final AuditQuery query = auditReader.createQuery().forRevisionsOfEntity(clazz, true, true);
        return query.getResultList();
    }

    public List<T> getEntitiesAtRevision(final Number revision) {
        final AuditReader auditReader = AuditReaderFactory.get(manager);
        final AuditQuery query = auditReader.createQuery().forEntitiesAtRevision(clazz, revision);
        return query.getResultList();
    }

    public List<T> getEntitiesModifiedAtRevision(final Number revision) {
        final AuditReader auditReader = AuditReaderFactory.get(manager);
        final AuditQuery query = auditReader.createQuery().forEntitiesModifiedAtRevision(clazz, revision);
        return query.getResultList();
    }

    protected Session getCurrentSession() {
        return manager.unwrap(Session.class);
    }
}