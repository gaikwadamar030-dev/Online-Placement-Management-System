package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.util.*;

// Business logic for admin features.
@Service
public class AdminService {
    private final PortalSupport support;
    private final UserRepository users;

    public AdminService(PortalSupport support, UserRepository users) {
        this.support = support;
        this.users = users;
    }

    public User admin(Jwt jwt, Long id, Map<String, Object> b) {
        support.account(jwt, "ADMIN");
        User u =
                users.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "User not found"));
        if (u.role.equals("ADMIN")) throw error(HttpStatus.FORBIDDEN, "Cannot modify admin");
        if (b.get("active") instanceof Boolean v) u.active = v;
        if (b.get("approved") instanceof Boolean v) u.approved = v;
        return users.save(u);
    }
}
