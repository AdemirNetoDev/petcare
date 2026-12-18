package br.com.ademir.petcare.util;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

public class Alertas {

	public static void info(String titulo, String mensagem) {
		mostrar(AlertType.INFORMATION, titulo, mensagem);
	}

	public static void aviso(String titulo, String mensagem) {
		mostrar(AlertType.WARNING, titulo, mensagem);
	}

	public static void erro(String titulo, String mensagem) {
		mostrar(AlertType.ERROR, titulo, mensagem);
	}

	/** Alert do tipo CONFIRMATION (exigido na exclusão). Retorna true se clicou em OK. */
	public static boolean confirmar(String titulo, String mensagem) {
		Alert alert = new Alert(AlertType.CONFIRMATION);
		alert.setTitle(titulo);
		alert.setHeaderText(null);
		alert.setContentText(mensagem);
		Optional<ButtonType> resposta = alert.showAndWait();
		return resposta.isPresent() && resposta.get() == ButtonType.OK;
	}

	/** Pega a mensagem da causa original da exceção (mais legível que a do Hibernate). */
	public static String causaRaiz(Throwable e) {
		Throwable t = e;
		while (t.getCause() != null && t.getCause() != t) {
			t = t.getCause();
		}
		return t.getMessage() != null ? t.getMessage() : t.toString();
	}

	private static void mostrar(AlertType tipo, String titulo, String mensagem) {
		Alert alert = new Alert(tipo);
		alert.setTitle(titulo);
		alert.setHeaderText(null);
		alert.setContentText(mensagem);
		alert.showAndWait();
	}
}