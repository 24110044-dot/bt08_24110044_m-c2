package com.example.bt08.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductRequest {

	@NotBlank(message = "Tên Product không được để trống.")
	@Size(max = 255, message = "Tên Product không được vượt quá 255 ký tự.")
	private String productName;

	@NotNull(message = "Số lượng không được để trống.")
	@PositiveOrZero(message = "Số lượng không được là số âm.")
	private Integer quantity;

	@NotNull(message = "Đơn giá không được để trống.")
	@PositiveOrZero(message = "Đơn giá không được là số âm.")
	private Double unitPrice;

	@Size(max = 1000, message = "Đường dẫn ảnh không được vượt quá 1000 ký tự.")
	private String images;

	private String description;

	@NotNull(message = "Mức giảm giá không được để trống.")
	@PositiveOrZero(message = "Mức giảm giá không được là số âm.")
	@DecimalMax(value = "100.0", message = "Mức giảm giá không được vượt quá 100.")
	private Double discount;

	@NotNull(message = "Trạng thái không được để trống.")
	private Short status;

	@NotNull(message = "categoryId không được để trống.")
	private Long categoryId;
}
