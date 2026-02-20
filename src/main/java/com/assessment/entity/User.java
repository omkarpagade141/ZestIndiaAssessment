package com.assessment.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_user", indexes = @Index(name = "idx_user_username", columnList = "username", unique = true))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 100)
	private String username;

	@Column(nullable = false, length = 255)
	private String password;

	@Column(nullable = false, length = 50)
	private String role;
}
