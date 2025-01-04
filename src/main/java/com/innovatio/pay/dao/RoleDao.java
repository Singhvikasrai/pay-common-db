package com.innovatio.pay.dao;

import com.innovatio.pay.model.Role;

import java.util.List;

public interface RoleDao {

	Role find(Long id);

	List<Role> findAll();

	Role save(Role role);

	void saveAll(List<Role> roleList);

	Role update(Role role);

	void delete(Long id);

	List<Role> getRoles(String searchValue, Integer pageSize, Integer offSet, String sort, String sortOrder);

	Long getRolesCount(String searchValue);

	Role getRoleByName(String roleName);

}
