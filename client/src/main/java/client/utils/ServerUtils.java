/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.io.IOException;
import java.net.ConnectException;
import java.util.Locale;
import java.util.ResourceBundle;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Injector;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;

public class ServerUtils {

	private static final String SERVER = "http://localhost:8080/";

	public void showServerPopup(Injector injector) throws IOException {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		ObjectMapper objectMapper = new ObjectMapper();
		ResourceBundle resourceBundle = ResourceBundle.getBundle("client.languages.lang", new Locale("en"));
		alert.setTitle(resourceBundle.getString("serverPopup.title"));
		alert.setHeaderText(resourceBundle.getString("serverPopup.paragraph"));

		ButtonType buttonYes = new ButtonType(resourceBundle.getString("serverPopup.button"));
		alert.getButtonTypes().setAll(buttonYes);

		var result = alert.showAndWait();
		if (result.isPresent() && result.get() == buttonYes) {
			System.exit(0);
		} else {
			System.exit(0);
		}
	}


	public boolean isServerAvailable() {
		try {
			ClientBuilder.newClient(new ClientConfig()) //
					.target(SERVER) //
					.request(APPLICATION_JSON) //
					.get();
		} catch (ProcessingException e) {
			if (e.getCause() instanceof ConnectException) {
				return false;
			}
		}
		return true;
	}
}