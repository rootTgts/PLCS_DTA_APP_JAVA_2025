package com.wissen.dta.repository;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.wissen.dta.dto.StoDetails;

@Repository
public class TappRepository {
	/*
	 * @Value("${targetTable}") private String table;
	 */
	@Autowired
	private EntityManager entityManager;

	public String isAlreadyExistsByPpoId(String ppoId) {
		String sql = "SELECT ppo_id FROM ifmis_data_tapp WHERE ppo_id = :ppoId";
		javax.persistence.Query query = entityManager.createNativeQuery(sql);
		query.setParameter("ppoId", ppoId);

		List<Object> results = query.getResultList();
		return results.isEmpty() ? null : results.get(0).toString();
	}
	
	
	
	

//	public boolean isTrueInIfmsStatusDataByPpoId(String ppoId) {
//		String sql = "SELECT ppo_id FROM ifmis_status_data WHERE ppo_id = :ppoId";
//		Query query = this.entityManager.createNativeQuery(sql);
//		query.setParameter("ppoId", ppoId);
//		List<Object> results = query.getResultList();
//		return !results.isEmpty();
//	}

	public String checkStoStatusByPpoId(String ppoId) {
		String sql = "SELECT status FROM sto_audit WHERE ppo_id = :ppoId limit 1";
		javax.persistence.Query query = entityManager.createNativeQuery(sql);
		query.setParameter("ppoId", ppoId);

		try {
			Object result = query.getSingleResult();
			return (result != null) ? result.toString() : null;
		} catch (NoResultException e) {
			return null; // Return null if no result is found
		}
	}

	public StoDetails getStoDetailsByPpoId(String ppoId) {
		String sql = "SELECT status, created_date FROM sto_audit WHERE ppo_id = :ppoId LIMIT 1";
		Query query = entityManager.createNativeQuery(sql);
		query.setParameter("ppoId", ppoId);
		List<Object[]> results = query.getResultList();

		if (!results.isEmpty()) {
			Object[] data = results.get(0);
			StoDetails details = new StoDetails();

			if (data[0] != null) {
				if (data[0] instanceof String) {
					details.setStatus((String) data[0]); // Safe cast
				} else {
					details.setStatus(data[0].toString()); // Fallback
				}
			}

			if (data[1] != null) {
				if (data[1] instanceof java.sql.Timestamp) {
					details.setCreatedDate(((java.sql.Timestamp) data[1]).toString()); // Convert to
																								// LocalDateTime
				} else if (data[1] instanceof java.time.LocalDateTime) {
					details.setCreatedDate((LocalDateTime) data[1]);
				}
			}

			return details;
		}
		return null; // If no data is found
	}

}
