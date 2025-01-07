package com.wissen.dta.repository;

import java.util.List;

import javax.persistence.EntityManager;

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

}
