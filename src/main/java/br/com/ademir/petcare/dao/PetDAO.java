package br.com.ademir.petcare.dao;

import java.util.List;

import java.util.LinkedHashMap;
import java.util.Map;
import br.com.ademir.petcare.model.Pet;
import br.com.ademir.petcare.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public class PetDAO {

	/** Insere (id == null) ou atualiza (id preenchido). */
	public Pet salvar(Pet pet) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Pet salvo = em.merge(pet);
			em.getTransaction().commit();
			return salvo;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public void excluir(Long id) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Pet pet = em.find(Pet.class, id);
			if (pet != null) {
				em.remove(pet);
			}
			em.getTransaction().commit();
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Pet> listarTodos() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			return em.createQuery("SELECT p FROM Pet p ORDER BY p.nome", Pet.class).getResultList();
		} finally {
			em.close();
		}
	}

	/** Filtro de busca exigido no trabalho: consulta CRITERIA com LIKE pelo nome do pet. */
	public List<Pet> buscarPorNome(String nome) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<Pet> cq = cb.createQuery(Pet.class);
			Root<Pet> pet = cq.from(Pet.class);

			cq.select(pet)
			  .where(cb.like(cb.lower(pet.get("nome")), "%" + nome.toLowerCase() + "%"))
			  .orderBy(cb.asc(pet.get("nome")));

			return em.createQuery(cq).getResultList();
		} finally {
			em.close();
		}
	}
	/** DESAFIO (PieChart): quantidade de pets por espécie, usando GROUP BY. */
	public Map<String, Long> contarPorEspecie() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			List<Object[]> linhas = em.createQuery(
					"SELECT p.especie, COUNT(p) FROM Pet p GROUP BY p.especie ORDER BY p.especie",
					Object[].class).getResultList();

			Map<String, Long> resultado = new LinkedHashMap<>();
			for (Object[] linha : linhas) {
				resultado.put((String) linha[0], (Long) linha[1]);
			}
			return resultado;
		} finally {
			em.close();
		}
	}
}