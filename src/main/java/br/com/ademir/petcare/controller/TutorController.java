package br.com.ademir.petcare.controller;

import br.com.ademir.petcare.dao.TutorDAO;
import br.com.ademir.petcare.model.Tutor;
import br.com.ademir.petcare.util.Alertas;
import br.com.ademir.petcare.util.Navegacao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class TutorController {

	@FXML private TextField txtNome;
	@FXML private TextField txtTelefone;
	@FXML private TextField txtCpf;
	@FXML private Button btnVoltar;

	@FXML private TableView<Tutor> tblTutores;
	@FXML private TableColumn<Tutor, String> colNome;
	@FXML private TableColumn<Tutor, String> colTelefone;
	@FXML private TableColumn<Tutor, String> colCpf;

	private final TutorDAO dao = new TutorDAO();
	private final ObservableList<Tutor> lista = FXCollections.observableArrayList();
	private Tutor selecionado; // tutor em edição (null = novo cadastro)

	/** Roda sozinho quando a tela é carregada. */
	@FXML
	public void initialize() {
		
		txtTelefone.textProperty().addListener((obs, antigo, novo) -> {
			if (!novo.matches("\\d*")) {
				txtTelefone.setText(antigo);
			}
		});  // Valida se ha caracteres no campo telefone
		
		txtCpf.textProperty().addListener((obs, antigo, novo) -> {
			if (!novo.matches("\\d*")) {
				txtCpf.setText(antigo);
			}
		}); // Valida se ha caracteres no campo CFP
		
		
		// Liga cada coluna a um atributo da classe Tutor (usa getNome(), getTelefone()...)
		colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
		colCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
		tblTutores.setItems(lista);

		// Ao selecionar uma linha, preenche o formulário para edição
		tblTutores.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
			selecionado = novo;
			if (novo != null) {
				txtNome.setText(novo.getNome());
				txtTelefone.setText(novo.getTelefone());
				txtCpf.setText(novo.getCpf());
			}
		});

		carregarTabela();
	}

	@FXML
	void onSalvar() {
		String nome = txtNome.getText().trim();
		String telefone = txtTelefone.getText().trim();
		String cpf = txtCpf.getText().replaceAll("\\D", ""); // mantém só os dígitos

		// Validações
		if (nome.isEmpty() || telefone.isEmpty() || cpf.isEmpty()) {
			Alertas.aviso("Campos obrigatórios", "Preencha nome, telefone e CPF.");
			return;
		}
		if (cpf.length() != 11) {
			Alertas.aviso("CPF inválido", "O CPF deve ter 11 dígitos.");
			return;
		}

		boolean edicao = (selecionado != null);
		Tutor tutor = new Tutor();
		tutor.setId(edicao ? selecionado.getId() : null); // id preenchido = atualiza; null = cadastra
		tutor.setNome(nome);
		tutor.setTelefone(telefone);
		tutor.setCpf(cpf);

		try {
			dao.salvar(tutor);
			Alertas.info("Sucesso", edicao ? "Tutor atualizado com sucesso!" : "Tutor cadastrado com sucesso!");
			limpar();
			carregarTabela();
		} catch (Exception e) {
			e.printStackTrace();
			Alertas.erro("Erro ao salvar",
					"Não foi possível salvar o tutor (o CPF pode já estar cadastrado).\n" + Alertas.causaRaiz(e));
		}
	}

	@FXML
	void onCancelar() {
		limpar();
	}

	@FXML
	void onExcluir() {
		if (selecionado == null) {
			Alertas.aviso("Nenhum tutor selecionado", "Selecione um tutor na tabela para excluir.");
			return;
		}
		if (!Alertas.confirmar("Confirmar exclusão",
				"Deseja realmente excluir o tutor \"" + selecionado.getNome() + "\"?")) {
			return;
		}
		try {
			dao.excluir(selecionado.getId());
			Alertas.info("Sucesso", "Tutor excluído com sucesso!");
			limpar();
			carregarTabela();
		} catch (Exception e) {
			e.printStackTrace();
			Alertas.erro("Erro ao excluir", Alertas.causaRaiz(e));
		}
	}

	@FXML
	void onVoltar() {
		Navegacao.irPara(btnVoltar, "TelaInicial.fxml", "PetCare - Clínica Veterinária");
	}

	private void carregarTabela() {
		lista.setAll(dao.listarTodos());
	}

	private void limpar() {
		tblTutores.getSelectionModel().clearSelection(); // desmarca a linha
		selecionado = null;
		txtNome.clear();
		txtTelefone.clear();
		txtCpf.clear();
	}
}