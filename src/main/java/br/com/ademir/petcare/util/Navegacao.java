package br.com.ademir.petcare.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Navegacao {

	/**
	 * Troca a tela da janela atual.
	 * @param origem qualquer componente da tela atual (ex.: um botão)
	 * @param fxml   nome do arquivo na pasta view (ex.: "TelaTutor.fxml")
	 * @param titulo título da janela
	 */
	public static void irPara(Node origem, String fxml, String titulo) {
		try {
			Parent root = FXMLLoader.load(Navegacao.class.getResource("/view/" + fxml));
			Stage stage = (Stage) origem.getScene().getWindow();
			stage.setScene(new Scene(root));
			stage.setTitle(titulo);
			stage.centerOnScreen();
		} catch (Exception e) {
			e.printStackTrace();
			Alertas.erro("Erro", "Não foi possível abrir a tela " + fxml + ":\n" + Alertas.causaRaiz(e));
		}
	}
}