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
package client;

import static com.google.inject.Guice.createInjector;

import java.io.IOException;
import java.net.URISyntaxException;

import client.scenes.*;
import client.services.CollectionManager;
import client.services.ConfigService;
import client.services.SyncService;
import com.google.inject.Injector;

import client.utils.ServerUtils;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main application class for the NetNode client.
 * Initializes the dependency injection framework and launches the shell layout.
 */
public class Main extends Application {

	private static final Injector INJECTOR = createInjector(new MyModule());
	private static final MyFXML FXML = new MyFXML(INJECTOR);


	/**
	 * Initializes the ServerUtils object, setting up any required dependencies or services.
	 */
	private boolean initializeServerUtils() {
		var serverUtils = INJECTOR.getInstance(ServerUtils.class);

		if (!serverUtils.isServerAvailable()) {
			var msg = "Server needs to be started before the client, but it does not seem to be available. Shutting down.";
			System.err.println(msg);
			return false;
		}

		return true;
	}

	/**
	 * The main entry point of the JavaFX app.
	 * @param args command-line arguments passed to the executable
	 * @throws URISyntaxException if we use an invalid string as a URI
	 * @throws IOException if a referenced file could not be found
	 * 					   (in this case mostly FXML files)
	 */
	public static void main(String[] args) throws URISyntaxException, IOException {
		launch(args);
	}

	/**
	 * Starts the JavaFX application by loading the shell layout and initializing the dependency injection.
	 * @param primaryStage the primary stage of this application
	 * @throws Exception if an error occurs during initialization
	 */
	@Override
	public void start(Stage primaryStage) throws Exception {
		if (!initializeServerUtils()) {
			INJECTOR.getInstance(ServerUtils.class).showServerPopup(INJECTOR);
			return;
		};

		var configService = INJECTOR.getInstance(ConfigService.class);
		configService.loadConfig(INJECTOR);
		configService.checkConfig(INJECTOR);

		var collectionManager = INJECTOR.getInstance(CollectionManager.class);
		collectionManager.initializeConnections(configService.getCollectionDetailsList());

		var syncService = INJECTOR.getInstance(SyncService.class);
		syncService.initialize(configService.getDefaultCollectionDetails().getServerURL(), configService.getDefaultCollectionDetails().getCollectionId());

		var sceneCtrl = INJECTOR.getInstance(SceneController.class);
		sceneCtrl.initialize(FXML);


		var shellCtrl = INJECTOR.getInstance(ApplicationShellCtrl.class);
		shellCtrl.initialize();

		sceneCtrl.switchToShell(primaryStage);

		primaryStage.setOnCloseRequest(
				event -> {
                    try {
						// here can also be added other things useful when closing
                        syncService.closeWebSocketConnection();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
	}
}