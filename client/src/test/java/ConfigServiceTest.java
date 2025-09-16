import client.services.ConfigService;
import com.google.inject.Binder;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.Scopes;
import org.junit.Test;
import static org.junit.Assert.*;
import static com.google.inject.Guice.createInjector;

import java.io.File;
import java.io.IOException;

class TestModule implements Module {
    @Override
    public void configure(Binder binder) {
        binder.bind(ConfigService.class).in(Scopes.SINGLETON);
    }
}

public class ConfigServiceTest {
    private static final Injector INJECTOR = createInjector(new TestModule());
    ConfigService configService;

    @Test
    public void clientDefaultConfigFileCreation() throws IOException {
        configService = INJECTOR.getInstance(ConfigService.class);

        var file = new File("test_client.json");

        if (file.exists()) {
            if (!file.delete()) {
                throw new IOException("Failed to delete existing `test_client.json` file");
            }
        }

        assertFalse(file.exists());

        configService.loadConfig(INJECTOR, "test_client.json");

        assertTrue(file.exists());

        if (!file.delete()) {
            throw new IOException("Failed to delete existing `test_client.json` file");
        }
    }

    @Test
    public void clientDefaultConfigFileContent() throws IOException {
        configService = INJECTOR.getInstance(ConfigService.class);

        var file = new File("test_client.json");

        if (file.exists()) {
            if (!file.delete()) {
                throw new IOException("Failed to delete existing `test_client.json` file");
            }
        }

        configService.loadConfig(INJECTOR, "test_client.json");

        assertNull(configService.getDefaultCollectionDetails());
        assertEquals(0, configService.getCollectionDetailsList().size());

        if (!file.delete()) {
            throw new IOException("Failed to delete existing `test_client.json` file");
        }
    }
}

