package com.innovatio.pay.service.impl;

import com.innovatio.pay.dao.MemberDao;
import com.innovatio.pay.dto.UserInfo;
import com.innovatio.pay.enums.Status;
import com.innovatio.pay.helper.CommonHelper;
import com.innovatio.pay.model.Role;
import com.innovatio.pay.model.RolePermission;
import com.innovatio.pay.model.User;
import com.innovatio.pay.model.UserRole;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Transactional
@Service("userDetailsService")
public class UserDetailServiceImpl implements UserDetailsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDetailServiceImpl.class);

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private MemberDao memberDao;

    @Override
    public UserDetails loadUserByUsername(String userName) {
        LOGGER.info("Called : loadUserByUsername");
        LOGGER.info("loadUserByUsername : Fetching user having unique number {}", userName);
        User user = memberDao.getUser(userName);
        if (user == null) {
            throw new UsernameNotFoundException(userName + " is not registered yet");
        }
        //save IP Address
        saveIpAddress(user.getId());
        List<GrantedAuthority> authorities = new ArrayList<>();
        // check account active/inactive, locked/unlocked
        boolean accountNonLocked = true;
        boolean enabled = true;
        boolean credentialsNonExpired = true;
        boolean accountNonExpired = true;

        if (Status.ACTIVE != user.getStatus()) {
            enabled = false;
        } else if (isUserNameAMobileNumber(userName)) {
            enabled = true;
        } else {
            enabled = !StringUtils.isBlank(user.getPassword());
        }
        switch (user.getStatus()) {
            case LOCKED:
                accountNonLocked = false;
                break;
            case EXPIRED:
                accountNonExpired = false;
                break;
            case DELETED:
                enabled = false;
                break;
            default: //Do nothing
        }
        if (user.isLocked()) {
            accountNonLocked = false;
        }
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
        UserInfo userInfo = new UserInfo(userName, StringUtils.isNotEmpty(user.getPassword()) ? user.getPassword() : "DUMMY_PASS",
                enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
        userInfo.setId(String.valueOf(user.getId()));
        userInfo.setEmployeeId(user.getEmployeeId());
        userInfo.setAccountNumber(user.getAccountNumber());
        userInfo.setCustomerId(user.getCustomerId());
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
        userInfo.setActive(enabled);
        userInfo.setUserLanguage(user.getUserLanguage().getLanguageCode());
        userInfo.setPasswordValidTill(passwordValidTill);
        userInfo.setDocNumber(user.getDocNumber());
        userInfo.setDocNumberPower(user.getDocNumberPower());
        userInfo.setBatchNumber(user.getBatchNumber());
        userInfo.setScannerHost(user.getScannerHost());
        userInfo.setNetScanner(user.getNetScanner());
        userInfo.setAmountLowerLimit(role != null ? role.getAmountLowerLimit() : null);
        userInfo.setAmountUpperLimit(role != null ? role.getAmountUpperLimit() : null);
        userInfo.setViewSide(role != null ? role.getViewSide() : null);
        userInfo.setViewType(role != null ? role.getViewType() : null);
        userInfo.setGroupId(user.getGroup() != null ? user.getGroup().getId() : null);
        userInfo.setGroupName(user.getGroup() != null ? user.getGroup().getGroupName() : null);
        userInfo.setGroupAmountLowerLimit(user.getGroup() != null ? user.getGroup().getAmountLowerLimit() : null);
        userInfo.setGroupAmountUpperLimit(user.getGroup() != null ? user.getGroup().getAmountUpperLimit() : null);
        return userInfo;
    }

    private boolean isUserNameAMobileNumber(String userName) {
        Pattern p = Pattern.compile("\\d{10}");
        Matcher m = p.matcher(userName);
        return (m.find() && m.group().equals(userName));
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

    private void saveIpAddress(Long userId) {
        LOGGER.info("Called : saveIpAddress");
        User user = memberDao.find(userId);
        if (StringUtils.isNotEmpty(request.getHeader("X-Forwarded-For"))) {
            user.setIpAddress(request.getHeader("X-Forwarded-For").split(",")[0]);
        } else {
            user.setIpAddress(request.getRemoteAddr());
        }
        user.setLastSuccessfulLogin(LocalDateTime.now());
        memberDao.update(user);
    }

}
