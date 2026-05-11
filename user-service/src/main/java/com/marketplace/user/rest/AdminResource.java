package com.marketplace.user.rest;

import com.marketplace.user.ejb.AdminServiceBean;
import com.marketplace.user.model.User;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.*;
import java.util.stream.Collectors;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdminResource {

    @EJB
    private AdminServiceBean adminService;

    
    @GET
    @Path("/users")
    public Response getAllUsers() {
        List<User> users = adminService.getAllUsers();
        List<Map<String, Object>> result = users.stream()
                .map(this::toUserMap)
                .collect(Collectors.toList());
        return Response.ok(result).build();
    }

    
    @GET
    @Path("/stats")
    public Response getStats() {
        return Response.ok(adminService.getSystemStats()).build();
    }

    private Map<String, Object> toUserMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("role", user.getRole().name());
        if (user.getProfession() != null) {
            map.put("profession", user.getProfession());
        }
        if (user.getWalletBalance() != null) {
            map.put("walletBalance", user.getWalletBalance());
        }
        return map;
    }
}
