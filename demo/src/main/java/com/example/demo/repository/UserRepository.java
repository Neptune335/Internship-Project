package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	User findByUsername(String username);

	User findById(long id);

	void deleteById(long id);

	boolean existsByUsername(String username);

	boolean existsById(Long id);

	List<User> findAll();

}