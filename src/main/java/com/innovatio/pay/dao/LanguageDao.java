package com.innovatio.pay.dao;

import com.innovatio.pay.model.Language;

import java.util.List;

public interface LanguageDao {

    Language find(String code);

    List<Language> findAll();

    Language save(Language language);

    void saveAll(List<Language> languageList);

    Language update(Language language);

    void delete(String id);

}
