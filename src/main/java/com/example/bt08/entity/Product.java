package com.example.bt08.entity;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

	@Id
	@Column(name = "productId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long productId;

	@Column(name = "productName", nullable = false, length = 255)
	@NotBlank
	@Size(max = 255)
	private String productName;

	@Column(name = "quantity", nullable = false)
	@PositiveOrZero
	private int quantity;

	@Column(name = "unitPrice", nullable = false)
	@PositiveOrZero
	private double unitPrice;

	@Column(name = "images", length = 1000)
	@Size(max = 1000)
	private String images;

	@Column(name = "description", columnDefinition = "nvarchar(max)")
	private String description;

	@Column(name = "discount", nullable = false)
	@PositiveOrZero
	@DecimalMax("100.0")
	private double discount;

	@Column(name = "createDate", nullable = false)
	@NotNull
	private Date createDate;

	@Column(name = "status", nullable = false)
	private short status;

	@NotNull
	@ManyToOne(optional = false)
	@JoinColumn(name = "categoryId", nullable = false)
	private Category category;
}
