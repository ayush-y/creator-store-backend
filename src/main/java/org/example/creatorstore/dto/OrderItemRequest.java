package org.example.creatorstore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemRequest {
    @NotNull(message = "Product id is required")
    private Long productId;

    @NotNull(message = "Product id is required")
    @Min(value = 1, message = "Minimum 1 quantity is required")
    private Integer quantity;

}
