package com.gio.secureops.order;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gio.secureops.config.OpenApiConfig;
import com.gio.secureops.error.ApiErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
    name = "Orders",
    description = "Order placement and order lookup endpoints."
)
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
@RestController
@RequestMapping("/api/orders")
public class OrderController {
   
    private OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> getOrder() {
        return orderService.findAllResponses();
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable Long id) {
        return orderService.getResponseById(id);
    }

    @Operation(
        summary = "Place a new order",
        description = """
            Create a new order, reduces product stock, publishes an order event after
            commit, and triggers async fake email and WebSocket notification flows.
            Requires USER or ADMIN role."""
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Order placed successfull",
            content = @Content(
                schema = @Schema(implementation = ApiErrorResponse.class)
        )),
        @ApiResponse(responseCode = "400",
            description = "Invalid product request",
            content = @Content(
                schema = @Schema(implementation = ApiErrorResponse.class)
        )),
        @ApiResponse(responseCode = "404",
            description = "Product not found",
            content = @Content(
                schema = @Schema(implementation = ApiErrorResponse.class)
        )),
        @ApiResponse(responseCode = "409",
            description = "Insufficient stock",
            content = @Content(
                schema = @Schema(implementation = ApiErrorResponse.class)
        )),
    }) 
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
        @Valid @RequestBody PlaceOrderRequest request
    ) {
        OrderResponse response = orderService.placeOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
