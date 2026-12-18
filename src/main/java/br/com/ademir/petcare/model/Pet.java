package br.com.ademir.petcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pet")
public class Pet {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String nome;

	@Column(nullable = false, length = 50)
	private String especie;

	@Column(nullable = false)
	private Double peso;

	// Muitos pets -> 1 tutor. O papel do tutor no diagrama é "dono".
	// Cria a coluna tutor_id (chave estrangeira) na tabela pet.
	@ManyToOne(optional = false)
	@JoinColumn(name = "tutor_id", nullable = false)
	private Tutor dono;

	public Pet() {
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public String getNome() { return nome; }
	public void setNome(String nome) { this.nome = nome; }

	public String getEspecie() { return especie; }
	public void setEspecie(String especie) { this.especie = especie; }

	public Double getPeso() { return peso; }
	public void setPeso(Double peso) { this.peso = peso; }

	public Tutor getDono() { return dono; }
	public void setDono(Tutor dono) { this.dono = dono; }

	@Override
	public String toString() {
		return nome + " (" + especie + ")";
	}
}