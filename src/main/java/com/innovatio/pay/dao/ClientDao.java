package com.innovatio.pay.dao;

import com.innovatio.pay.model.Client;

public interface ClientDao {

    Client findByClientId(String clientId);

}
