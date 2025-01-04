package com.innovatio.pay.dao.impl;

import com.innovatio.pay.dao.AbstractDao;
import com.innovatio.pay.dao.LanguageDao;
import com.innovatio.pay.model.Language;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Component
@Transactional
@Repository
public class LanguageDaoImpl extends AbstractDao<Language> implements LanguageDao {

    @PersistenceContext
    private EntityManager manager;

    public LanguageDaoImpl() {
        setClazz(Language.class);
    }

}
