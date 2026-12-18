package br.com.ademir.petcare.dao;

import java.util.List;

import br.com.ademir.petcare.model.Tutor;
import br.com.ademir.petcare.util.JPAUtil;
import jakarta.persistence.EntityManager;

public class TutorDAO {

	/** Insere (id == null) ou atualiza (id preenchido). */
	public Tutor salvar(Tutor tutor) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Tutor salvo = em.merge(tutor); // INSERT se for novo, UPDATE se já existir
			em.getTransaction().commit();
			return salvo;
		} catch (RuntimeException e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback(); // desfaz se algo deu errado
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public void excluir(Long id) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			// Regra: não deixa excluir tutor que ainda tem pets
			Long qtdPets = em
					.createQuery("SELECT COUNT(p) FROM Pet p WHERE p.dono.id = :id", Long.class)
					.setParameter("id", id)
					.getSingleResult();
			if (qtdPets > 0) {
				throw new IllegalStateException("Este tutor possui " + qtdPets
						+ " pet(s) cadastrado(s). Exclua os pets antes de excluir o tutor.");
			}

			em.getTransaction().begin();
			Tutor tutor = em.find(Tutor.class, id);
			if (tutor != null) {
				em.remove(tutor);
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

	public List<Tutor> listarTodos() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			return em.createQuery("SELECT t FROM Tutor t ORDER BY t.nome", Tutor.class).getResultList();
		} finally {
			em.close();
		}
	}
}