package br.com.ademir.petcare.model;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tutor")
public class Tutor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String nome;

	@Column(nullable = false, length = 20)
	private String telefone;

	@Column(nullable = false, unique = true, length = 11)
	private String cpf;

	public Tutor() {
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getNome() { return nome; }
	public void setNome(String nome) { this.nome = nome; }

	public String getTelefone() { return telefone; }
	public void setTelefone(String telefone) { this.telefone = telefone; }

	public String getCpf() { return cpf; }
	public void setCpf(String cpf) { this.cpf = cpf; }

	// Dois tutores são "o mesmo" se tiverem o mesmo id.
	// O ComboBox precisa disso para selecionar o tutor certo ao editar um pet.
	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Tutor)) return false;
		Tutor outro = (Tutor) o;
		return id != null && id.equals(outro.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	// É o texto que o ComboBox<Tutor> exibe para cada tutor.
	@Override
	public String toString() {
		return nome + " - CPF " + cpf;
	}
}