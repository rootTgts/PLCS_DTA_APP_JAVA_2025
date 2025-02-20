package com.wissen.dta.repository;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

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

	public boolean isTrueInIfmsStatusDataByPpoId(String ppoId) {
		String sql = "SELECT ppo_id FROM ifmis_status_data WHERE ppo_id = :ppoId";
		Query query = this.entityManager.createNativeQuery(sql);
		query.setParameter("ppoId", ppoId);
		List<Object> results = query.getResultList();
		return !results.isEmpty();
	}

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

}
