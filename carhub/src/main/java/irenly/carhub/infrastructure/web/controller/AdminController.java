package irenly.carhub.infrastructure.web.controller;

import irenly.carhub.application.service.AdminService;
import irenly.carhub.domain.exception.AuthenticationException;
import irenly.carhub.domain.model.Role;
import irenly.carhub.domain.model.User;
import irenly.carhub.domain.ports.out.TokenProviderPort;
import irenly.carhub.infrastructure.web.constant.ApiConstants;
import irenly.carhub.infrastructure.web.dto.AdminDtos;
import irenly.carhub.infrastructure.web.mapper.WebDtoMapper;
import irenly.carhub.infrastructure.web.util.AuthUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para la administración de usuarios.
 * Requiere rol ADMIN para todas las operaciones.
 */
@RestController
@RequestMapping("/admin/users")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;
    private final WebDtoMapper mapper;
    private final TokenProviderPort tokenProvider;

    public AdminController(AdminService adminService, WebDtoMapper mapper, TokenProviderPort tokenProvider) {
        this.adminService = adminService;
        this.mapper = mapper;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Verifica que el usuario autenticado tenga rol ADMIN.
     * 
     * @param request La request HTTP
     * @throws AuthenticationException si el usuario no es ADMIN
     */
    private void requireAdmin(HttpServletRequest request) {
        Role role = AuthUtils.extractUserRole(request, tokenProvider);
        if (role != Role.ADMIN) {
            logger.warn("Non-admin user attempted to access admin endpoint");
            throw new AuthenticationException(ApiConstants.ERROR_ADMIN_ACCESS_REQUIRED);
        }
    }

    /**
     * Lista todos los usuarios del sistema.
     * Solo accesible para administradores.
     */
    @GetMapping
    public ResponseEntity<List<AdminDtos.UserResponse>> listAll(HttpServletRequest request) {
        requireAdmin(request);
        logger.debug("GET /admin/users");
        
        List<AdminDtos.UserResponse> users = adminService.listAll().stream()
            .map(mapper::toUserResponse)
            .collect(Collectors.toList());
        
        logger.debug("Retrieved {} users", users.size());
        return ResponseEntity.ok(users);
    }

    /**
     * Actualiza el rol de un usuario específico.
     * Solo accesible para administradores.
     */
    @PutMapping("/{id}/role")
    public ResponseEntity<AdminDtos.UserResponse> updateRole(
        @PathVariable("id") Long id,
        @Valid @RequestBody AdminDtos.UpdateRoleRequest body,
        HttpServletRequest request
    ) {
        requireAdmin(request);
        logger.debug("PUT /admin/users/{}/role - newRole={}", id, body.role);
        
        User updated = adminService.updateRole(id, body.role);
        logger.info("User role updated: userId={}, newRole={}", id, body.role);
        
        return ResponseEntity.ok(mapper.toUserResponse(updated));
    }

    /**
     * Actualiza completamente un usuario (email, nombre completo y rol).
     * Solo accesible para administradores.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AdminDtos.UserResponse> updateUser(
        @PathVariable("id") Long id,
        @Valid @RequestBody AdminDtos.UpdateUserRequest body,
        HttpServletRequest request
    ) {
        requireAdmin(request);
        logger.debug("PUT /admin/users/{} - email={}", id, body.email);
        
        User updated = adminService.updateUser(id, body.email, body.fullName, body.role);
        logger.info("User updated: userId={}, email={}", id, body.email);
        
        return ResponseEntity.ok(mapper.toUserResponse(updated));
    }

    /**
     * Elimina un usuario del sistema junto con todos sus autos.
     * Solo accesible para administradores.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<AdminDtos.DeleteUserResponse> delete(@PathVariable("id") Long id, HttpServletRequest request) {
        requireAdmin(request);
        logger.debug("DELETE /admin/users/{}", id);
        
        int deletedCarsCount = adminService.deleteAndGetCarsCount(id);
        logger.info("User deleted: userId={}, deletedCarsCount={}", id, deletedCarsCount);
        
        return ResponseEntity.ok(new AdminDtos.DeleteUserResponse(id, deletedCarsCount));
    }
}

