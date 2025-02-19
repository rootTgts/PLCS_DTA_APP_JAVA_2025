package com.wissen.dta.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.wissen.dta.entity.DtaRegistration;

@Repository
public interface DtaRegistrationRepo extends JpaRepository<DtaRegistration, String> {

	Optional<DtaRegistration> findByRequestId(String requestId);

	@Query(value = "SELECT dta.* FROM dta_registration dta " + "WHERE ppo_id = :ppoId "
			+ "AND photo_match_status = 'MATCHED' limit 1", nativeQuery = true)
	List<DtaRegistration> findByPpoId(@Param("ppoId") String ppoId);

	DtaRegistration findByApplicationNumber(String applicationNo);

	@Query(value = "SELECT DISTINCT d.status FROM dta_registration d WHERE d.ppo_id = :ppoId", nativeQuery = true)
	List<String> findStatusByPpoId(String ppoId);

	@Query(value = "SELECT dta.* FROM dta_registration dta " + "WHERE ppo_id = :ppoId "
			+ "AND photo_match_status = 'MATCHED'  limit 1", nativeQuery = true)
	//+ " AND ifmis_status='true' ", nativeQuery = true)
	DtaRegistration findByPpoIdAndIfmisStatus(@Param("ppoId") String ppoId);

}
