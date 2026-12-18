package br.com.ademir.petcare.controller;

import br.com.ademir.petcare.util.Navegacao;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class InicialController {

	@FXML
	private Button btnTutores;

	@FXML
	private Button btnPets;

	@FXML
	void onTutores() {
		Navegacao.irPara(btnTutores, "TelaTutor.fxml", "PetCare - Tutores");
	}

	@FXML
	void onPets() {
		Navegacao.irPara(btnPets, "TelaPet.fxml", "PetCare - Pets");
	}
}