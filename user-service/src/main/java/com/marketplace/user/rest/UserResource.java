package com.marketplace.user.rest;

import com.marketplace.user.dto.*;
import com.marketplace.user.ejb.AdminServiceBean;
import com.marketplace.user.ejb.UserServiceBean;
import com.marketplace.user.model.User;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @EJB
    private UserServiceBean userService;

    @EJB
    private AdminServiceBean adminService;

    
    @POST
    @Path("/register/customer")
    public Response registerCustomer(CustomerRegistrationRequest request) {
        try {
            User user = userService.registerCustomer(
                request.getUsername(),
                request.getPassword(),
                request.getInitialBalance()
            );
            adminService.incrementRegistrationCount();
            return Response.status(Response.Status.CREATED)
                    .entity(toUserMap(user))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    
    @POST
    @Path("/register/provider")
    public Response registerProvider(ProviderRegistrationRequest request) {
        try {
            User user = userService.registerProvider(
                request.getUsername(),
                request.getPassword(),
                request.getProfession()
            );
            adminService.incrementRegistrationCount();
            return Response.status(Response.Status.CREATED)
                    .entity(toUserMap(user))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    
    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        User user = userService.login(request.getUsername(), request.getPassword());
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid username or password"))
                    .build();
        }
        return Response.ok(toUserMap(user)).build();
    }

    
    @GET
    @Path("/{id}")
    public Response getUserById(@PathParam("id") Long id) {
        User user = userService.findById(id);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "User not found"))
                    .build();
        }
        return Response.ok(toUserMap(user)).build();
    }

    
    @GET
    @Path("/{id}/wallet")
    public Response getWalletBalance(@PathParam("id") Long id) {
        try {
            BigDecimal balance = userService.getWalletBalance(id);
            return Response.ok(Map.of("userId", id, "balance", balance)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    
    @POST
    @Path("/{id}/wallet/add")
    public Response addFunds(@PathParam("id") Long id, WalletRequest request) {
        try {
            BigDecimal newBalance = userService.addFunds(id, request.getAmount());
            return Response.ok(Map.of("userId", id, "newBalance", newBalance, "message", "Funds added successfully")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    
    @POST
    @Path("/{id}/wallet/deduct")
    public Response deductFunds(@PathParam("id") Long id, WalletRequest request) {
        try {
            boolean success = userService.deductFunds(id, request.getAmount());
            if (!success) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Insufficient wallet balance"))
                        .build();
            }
            BigDecimal newBalance = userService.getWalletBalance(id);
            return Response.ok(Map.of("userId", id, "newBalance", newBalance, "message", "Funds deducted successfully")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    
    @POST
    @Path("/{id}/wallet/refund")
    public Response refundFunds(@PathParam("id") Long id, WalletRequest request) {
        try {
            BigDecimal newBalance = userService.refundFunds(id, request.getAmount());
            return Response.ok(Map.of("userId", id, "newBalance", newBalance, "message", "Funds refunded successfully")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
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
