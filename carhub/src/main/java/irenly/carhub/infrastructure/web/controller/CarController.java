package irenly.carhub.infrastructure.web.controller;

import irenly.carhub.application.service.CarsService;
import irenly.carhub.domain.model.Car;
import irenly.carhub.domain.exception.CarNotFoundException;
import irenly.carhub.domain.ports.out.TokenProviderPort;
import irenly.carhub.infrastructure.web.dto.CarDtos;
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
 * Controlador REST para la gestión de autos.
 * Maneja todas las operaciones CRUD relacionadas con vehículos.
 */
@RestController
@RequestMapping("/cars")
public class CarController {

    private static final Logger logger = LoggerFactory.getLogger(CarController.class);

    private final CarsService carsService;
    private final WebDtoMapper mapper;
    private final TokenProviderPort tokenProvider;

    public CarController(CarsService carsService, WebDtoMapper mapper, TokenProviderPort tokenProvider) {
        this.carsService = carsService;
        this.mapper = mapper;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Lista todos los autos del usuario autenticado.
     * Si el usuario es ADMIN, lista todos los autos del sistema.
     */
    @GetMapping
    public ResponseEntity<List<CarDtos.CarResponse>> list(HttpServletRequest request) {
        long t0 = System.currentTimeMillis();
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        boolean admin = AuthUtils.isAdmin(request, tokenProvider);
        
        logger.debug("GET /cars - userId={}, isAdmin={}", userId, admin);
        
        List<Car> cars;
        if (admin) {
            cars = carsService.listAll();
            logger.debug("Admin: Retrieved {} cars (all)", cars.size());
        } else {
            cars = carsService.listByUser(userId);
            logger.debug("User: Retrieved {} cars for userId={}", cars.size(), userId);
        }
        
        List<CarDtos.CarResponse> list = cars.stream().map(mapper::toResponse).collect(Collectors.toList());
        long took = System.currentTimeMillis() - t0;
        logger.debug("GET /cars completed in {}ms", took);
        return ResponseEntity.ok(list);
    }

    /**
     * Obtiene un auto por su ID.
     * Los usuarios normales solo pueden ver sus propios autos.
     * Los administradores pueden ver cualquier auto.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CarDtos.CarResponse> getById(@PathVariable("id") Long id, HttpServletRequest request) {
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        boolean admin = AuthUtils.isAdmin(request, tokenProvider);
        
        logger.debug("GET /cars/{} - userId={}, isAdmin={}", id, userId, admin);
        
        Car car;
        if (admin) {
            car = carsService.findById(id)
                .orElseThrow(() -> new CarNotFoundException(id));
            logger.debug("Admin: Found car id={}, userId={}", id, car.getUserId());
        } else {
            car = carsService.findByIdAndUserId(userId, id)
                .orElseThrow(() -> new CarNotFoundException(userId, id));
            logger.debug("User: Found car id={} belongs to userId={}", id, car.getUserId());
        }
        
        return ResponseEntity.ok(mapper.toResponse(car));
    }

    /**
     * Crea un nuevo auto para el usuario autenticado.
     */
    @PostMapping
    public ResponseEntity<CarDtos.CarResponse> create(
            @Valid @RequestBody CarDtos.CreateCarRequest body, 
            HttpServletRequest request) {
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        logger.debug("POST /cars - userId={}, licensePlate={}", userId, body.licensePlate);
        
        Car created = carsService.create(userId, body.brand, body.model, body.year, body.licensePlate, body.color);
        logger.info("Car created: id={}, userId={}, licensePlate={}", created.getId(), userId, body.licensePlate);
        
        return ResponseEntity.ok(mapper.toResponse(created));
    }

    /**
     * Actualiza un auto existente.
     * Los usuarios normales solo pueden actualizar sus propios autos.
     * Los administradores pueden actualizar cualquier auto.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CarDtos.CarResponse> update(
            @PathVariable("id") Long id, 
            @Valid @RequestBody CarDtos.UpdateCarRequest body, 
            HttpServletRequest request) {
        boolean admin = AuthUtils.isAdmin(request, tokenProvider);
        logger.debug("PUT /cars/{} - isAdmin={}", id, admin);
        
        Car updated;
        if (admin) {
            updated = carsService.updateAdmin(id, body.brand, body.model, body.year, body.licensePlate, body.color);
        } else {
            Long userId = AuthUtils.extractUserId(request, tokenProvider);
            updated = carsService.update(userId, id, body.brand, body.model, body.year, body.licensePlate, body.color);
        }
        
        logger.info("Car updated: id={}", id);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    /**
     * Elimina un auto por su ID.
     * Los usuarios normales solo pueden eliminar sus propios autos.
     * Los administradores pueden eliminar cualquier auto.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<CarDtos.DeleteCarResponse> delete(@PathVariable("id") Long id, HttpServletRequest request) {
        boolean admin = AuthUtils.isAdmin(request, tokenProvider);
        logger.debug("DELETE /cars/{} - isAdmin={}", id, admin);
        
        if (admin) {
            carsService.deleteById(id);
        } else {
            Long userId = AuthUtils.extractUserId(request, tokenProvider);
            carsService.delete(userId, id);
        }
        
        logger.info("Car deleted: id={}", id);
        return ResponseEntity.ok(new CarDtos.DeleteCarResponse(id));
    }
}


