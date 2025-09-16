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

import client.scenes.*;
import client.services.CollectionManager;
import client.services.ConfigService;
import com.google.inject.Binder;
import com.google.inject.Module;
import com.google.inject.Scopes;

/**
 * Dependency injection module for NetNode.
 * Configures the binding of controllers to singleton scopes.
 */
public class MyModule implements Module {
    /**
     * Configures the bindings for controllers.
     *
     * @param binder the Guice binder for setting up dependencies.
     */
    @Override
    public void configure(Binder binder) {
        binder.bind(MarkdownEditorCtrl.class).in(Scopes.SINGLETON);
        binder.bind(ApplicationShellCtrl.class).in(Scopes.SINGLETON);
        binder.bind(CollectionManager.class).in(Scopes.SINGLETON);
        binder.bind(SideMenuCtrl.class).in(Scopes.SINGLETON);
        binder.bind(CreateNoteCtrl.class).in(Scopes.SINGLETON);
        binder.bind(EditCollectionsCtrl.class).in(Scopes.SINGLETON);
        binder.bind(ConfigService.class).in(Scopes.SINGLETON);
        binder.bind(SceneController.class).in(Scopes.SINGLETON);
    }
}