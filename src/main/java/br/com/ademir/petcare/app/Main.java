package br.com.ademir.petcare.app;

import br.com.ademir.petcare.util.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

	@Override
	public void start(Stage primaryStage) {
		try {
			Parent root = FXMLLoader.load(getClass().getResource("/view/TelaInicial.fxml"));
			primaryStage.setScene(new Scene(root));
			primaryStage.setTitle("PetCare - Clínica Veterinária");
			primaryStage.show();
		} catch (Exception e) {
			System.err.println("Erro ao carregar a tela inicial: " + e.getMessage());
			e.printStackTrace();
		}
	}

	@Override
	public void stop() {
		JPAUtil.close(); // fecha a conexão com o banco ao sair do programa
	}

	public static void main(String[] args) {
		launch(args);
	}
}