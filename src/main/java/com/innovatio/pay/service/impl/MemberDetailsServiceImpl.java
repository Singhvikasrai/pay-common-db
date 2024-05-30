package com.innovatio.pay.service.impl;

import com.innovatio.pay.dao.MemberDao;
import com.innovatio.pay.dto.UserInfo;
import com.innovatio.pay.enums.Status;
import com.innovatio.pay.helper.CommonHelper;
import com.innovatio.pay.model.Role;
import com.innovatio.pay.model.RolePermission;
import com.innovatio.pay.model.User;
import com.innovatio.pay.model.UserRole;
import com.innovatio.pay.service.MemberDetailsService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Transactional
@Service("memberDetailsService")
public class MemberDetailsServiceImpl implements MemberDetailsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MemberDetailsServiceImpl.class);

    @Autowired
    private MemberDao memberDao;

    @Override
    public UserDetails loadUserByUsername(String userName) {
        LOGGER.info("Called : loadUserByUsername");
        LOGGER.debug("loadUserByUsername : Fetching User for emailId {}", userName);
        User user = memberDao.getUserByEmailId(userName);
        if (user == null) {
            throw new UsernameNotFoundException(userName + " is not registered yet");
        }
        List<GrantedAuthority> authorities = new ArrayList<>();
        // check account active/inactive, locked/unlocked
        boolean accountNonLocked = true;
        boolean active = true;
        if (Status.INACTIVE == user.getStatus() || StringUtils.isBlank(user.getPassword())) {
            active = false;
        }
        boolean credentialsNonExpired = true;
        if (user.getPwdExpiryDate() != null
                && System.currentTimeMillis() > (Timestamp.valueOf(user.getPwdExpiryDate()).getTime() + (24 * 3600000))) {
            credentialsNonExpired = false;
        }
        Role role;
        if (CollectionUtils.isNotEmpty(user.getUserRoles())) {
            role = iterateRoles(user, authorities);
        } else {
            // User is not found or the user has no GrantedAuthority
            throw new UsernameNotFoundException(userName);
        }
        String passwordValidTill = null;
        if (user.getPwdExpiryDate() != null) {
            passwordValidTill = user.getPwdExpiryDate().format(CommonHelper.dateFormatter);
        }
        UserInfo userInfo = new UserInfo(userName, user.getPassword(), active, true, credentialsNonExpired, accountNonLocked, authorities);
        userInfo.setId(String.valueOf(user.getId()));
        userInfo.setEmployeeId(user.getEmployeeId());
        userInfo.setAccountNumber(user.getAccountNumber());
        userInfo.setCustomerId(user.getCustomerId());
        userInfo.setEmployeeId(user.getEmployeeId());
        userInfo.setBank(user.getEntity() != null ? user.getEntity().getBank() : null);
        userInfo.setEntityId(user.getEntity() != null ? String.valueOf(user.getEntity().getId()) : null);
        userInfo.setFirstName(user.getFirstName());
        userInfo.setLastName(user.getLastName());
        userInfo.setEmailId(user.getEmail());
        userInfo.setMobileNumber(user.getMobileNumber());
        userInfo.setCreationDate(user.getCreatedDate());
        userInfo.setRole(role != null && role.getRoleName() != null ? role.getRoleName() : StringUtils.EMPTY);
        userInfo.setRoleId(role != null ? role.getId() : null);
        userInfo.setLocked(!accountNonLocked);
        userInfo.setActive(active);
        userInfo.setUserLanguage(user.getUserLanguage().getLanguageCode());
        userInfo.setPasswordValidTill(passwordValidTill);
        return userInfo;
    }

    private Role iterateRoles(final User user,
                              final List<GrantedAuthority> authorities) {
        Role role = null;
        for (final UserRole userRole : user.getUserRoles()) {
            role = userRole.getRole();
            if (role != null && CollectionUtils.isNotEmpty(role.getRolesPermissions())) {
                iteratePermissions(authorities, role);
            }
        }
        return role;
    }

    private void iteratePermissions(final List<GrantedAuthority> authorities, final Role role) {
        for (final RolePermission rolePermission : role.getRolesPermissions()) {
            if (rolePermission.getPermission() != null) {
                final GrantedAuthority authority = new SimpleGrantedAuthority(
                        rolePermission.getPermission().getPermissionName());
                authorities.add(authority);
            }
        }
    }


}
