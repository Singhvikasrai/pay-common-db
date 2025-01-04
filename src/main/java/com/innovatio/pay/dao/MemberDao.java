package com.innovatio.pay.dao;

import com.innovatio.pay.model.User;

public interface MemberDao {

    User save(User user);

    User find(Long userId);

    User update(User user);

    User getUserByEmailId(String emailId);

    User getUser(String userName);

}
