package br.com.ademir.petcare.controller;

import java.util.Map; // NOVO

import br.com.ademir.petcare.dao.PetDAO;
import br.com.ademir.petcare.dao.TutorDAO;
import br.com.ademir.petcare.model.Pet;
import br.com.ademir.petcare.model.Tutor;
import br.com.ademir.petcare.util.Alertas;
import br.com.ademir.petcare.util.Navegacao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart; // NOVO
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class PetController {

	@FXML private TextField txtBusca;
	@FXML private TextField txtNome;
	@FXML private TextField txtEspecie;
	@FXML private TextField txtPeso;
	@FXML private ComboBox<Tutor> cbTutor;
	@FXML private Button btnVoltar;
	@FXML private PieChart chartEspecies; // NOVO (DESAFIO)

	@FXML private TableView<Pet> tblPets;
	@FXML private TableColumn<Pet, String> colNome;
	@FXML private TableColumn<Pet, String> colEspecie;
	@FXML private TableColumn<Pet, Double> colPeso;
	@FXML private TableColumn<Pet, String> colTutor;

	private final PetDAO petDAO = new PetDAO();
	private final TutorDAO tutorDAO = new TutorDAO();
	private final ObservableList<Pet> lista = FXCollections.observableArrayList();
	private Pet selecionado; // pet em edição (null = novo cadastro)

	@FXML
	public void initialize() {
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colEspecie.setCellValueFactory(new PropertyValueFactory<>("especie"));
		colPeso.setCellValueFactory(new PropertyValueFactory<>("peso"));
		// A coluna do tutor mostra o nome do "dono" do pet
		colTutor.setCellValueFactory(c -> new SimpleStringProperty(
				c.getValue().getDono() != null ? c.getValue().getDono().getNome() : ""));
		tblPets.setItems(lista);

		// ComboBox<Tutor> populado dinamicamente com os tutores do banco
		cbTutor.setItems(FXCollections.observableArrayList(tutorDAO.listarTodos()));

		// Ao selecionar uma linha, preenche o formulário para edição
		tblPets.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
			selecionado = novo;
			if (novo != null) {
				txtNome.setText(novo.getNome());
				txtEspecie.setText(novo.getEspecie());
				txtPeso.setText(String.valueOf(novo.getPeso()).replace('.', ','));
				cbTutor.setValue(novo.getDono());
			}
		});

		// Filtro de busca: a cada letra digitada, consulta o banco (Criteria + LIKE)
		txtBusca.textProperty().addListener((obs, antigo, novo) -> carregarTabela());

		carregarTabela();
		atualizarGrafico(); // NOVO
	}

	@FXML
	void onSalvar() {
		String nome = txtNome.getText().trim();
		String especie = txtEspecie.getText().trim();
		String pesoTexto = txtPeso.getText().trim();
		Tutor tutor = cbTutor.getValue();

		// Validação de campos obrigatórios
		if (nome.isEmpty() || especie.isEmpty() || pesoTexto.isEmpty() || tutor == null) {
			Alertas.aviso("Campos obrigatórios", "Preencha nome, espécie, peso e selecione o tutor.");
			return;
		}

		// Tratamento de erro de conversão numérica
		double peso;
		try {
			peso = Double.parseDouble(pesoTexto.replace(',', '.'));
		} catch (NumberFormatException e) {
			Alertas.erro("Peso inválido", "Digite um número válido para o peso (ex.: 12,5).");
			return;
		}
		if (peso <= 0 || Double.isNaN(peso) || Double.isInfinite(peso)) {
			Alertas.aviso("Peso inválido", "O peso deve ser maior que zero.");
			return;
		}

		boolean edicao = (selecionado != null);
		Pet pet = new Pet();
		pet.setId(edicao ? selecionado.getId() : null); // id preenchido = atualiza; null = cadastra
		pet.setNome(nome);
		pet.setEspecie(especie);
		pet.setPeso(peso);
		pet.setDono(tutor);

		try {
			petDAO.salvar(pet);
			Alertas.info("Sucesso", edicao ? "Pet atualizado com sucesso!" : "Pet cadastrado com sucesso!");
			limpar();
			carregarTabela();
			atualizarGrafico(); // NOVO
		} catch (Exception e) {
			e.printStackTrace();
			Alertas.erro("Erro ao salvar", "Não foi possível salvar o pet.\n" + Alertas.causaRaiz(e));
		}
	}

	@FXML
	void onCancelar() {
		limpar();
	}

	@FXML
	void onExcluir() {
		if (selecionado == null) {
			Alertas.aviso("Nenhum pet selecionado", "Selecione um pet na tabela para excluir.");
			return;
		}
		if (!Alertas.confirmar("Confirmar exclusão",
				"Deseja realmente excluir o pet \"" + selecionado.getNome() + "\"?")) {
			return;
		}
		try {
			petDAO.excluir(selecionado.getId());
			Alertas.info("Sucesso", "Pet excluído com sucesso!");
			limpar();
			carregarTabela();
			atualizarGrafico(); // NOVO
		} catch (Exception e) {
			e.printStackTrace();
			Alertas.erro("Erro ao excluir", Alertas.causaRaiz(e));
		}
	}

	@FXML
	void onVoltar() {
		Navegacao.irPara(btnVoltar, "TelaInicial.fxml", "PetCare - Clínica Veterinária");
	}

	/** Sem texto na busca lista tudo; com texto, usa a consulta Criteria + LIKE do PetDAO. */
	private void carregarTabela() {
		String filtro = txtBusca.getText();
		if (filtro == null || filtro.isBlank()) {
			lista.setAll(petDAO.listarTodos());
		} else {
			lista.setAll(petDAO.buscarPorNome(filtro.trim()));
		}
	}

	/** NOVO (DESAFIO): monta as fatias do PieChart com a quantidade de pets por espécie. */
	private void atualizarGrafico() {
		ObservableList<PieChart.Data> fatias = FXCollections.observableArrayList();
		for (Map.Entry<String, Long> linha : petDAO.contarPorEspecie().entrySet()) {
			fatias.add(new PieChart.Data(linha.getKey() + " (" + linha.getValue() + ")", linha.getValue()));
		}
		chartEspecies.setData(fatias);
	}

	private void limpar() {
		tblPets.getSelectionModel().clearSelection(); // desmarca a linha
		selecionado = null;
		txtNome.clear();
		txtEspecie.clear();
		txtPeso.clear();
		cbTutor.setValue(null);
	}
}