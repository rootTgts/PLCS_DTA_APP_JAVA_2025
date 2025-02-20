package com.wissen.dta.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.wissen.dta.entity.StatusCheck;

@Repository
public interface StatusEntityRepository extends JpaRepository<StatusCheck, String> {

	@Query(value = "SELECT * FROM status_check WHERE pensioner_id = :pensionerId LIMIT 1", nativeQuery = true)
	StatusCheck findByPensionerId(@Param("pensionerId") String pensionerId);

	

	 
}
