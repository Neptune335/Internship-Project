package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.IdType;
import com.example.demo.model.LastId;

import java.util.Optional;

@Repository
public interface LastIdRepository extends JpaRepository<LastId, IdType> {
	Optional<LastId> findByIdType(IdType idType);

}
