package luna;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Properties;
import java.util.stream.Stream;

/**
 * Selects a temporary root configuration and a temporary {@code user.home} for one regression fixture, so fixtures
 * never read or write the repository settings or the real game cache. Closing it restores both.
 */
public final class ClientConfigurationFixture implements AutoCloseable {
    private static final String DEFAULTS = """
            settingsFile=client.properties
            clientName=Luna
            connectHost=127.0.0.1
            connectPort=43594
            jaggrabPort=43595
            httpPort=80
            portOffset=0
            world=10
            members=true
            lowMemory=false
            debug=true
            rsaEnabled=true
            rsaModulus=3233
            rsaExponent=17
            cacheDirectory=${user.home}/luna/cache
            cacheStoreId=32
            clientSize=0
            width=1280
            height=800
            defaultWidth=1280
            defaultHeight=800
            coloredGameMessages=true
            targetFps=60
            renderThreads=auto
            drawDistance=20
            showFps=false
            graphicsD3d=false
            graphicsOpenGl=false
            graphicsNoDraw=true
            brightness=2
            musicVolume=0
            soundVolume=0
            mouseButtons=0
            chatEffects=0
            splitPrivateChat=0
            bankInsertMode=0
            publicChatMode=0
            privateChatMode=0
            tradeChatMode=0
            rememberUsername=false
            lastUsername=
            loginMusicEnabled=true
            """;

    private final Path directory;
    private final Path path;
    private final String previousHome;

    private ClientConfigurationFixture(Path directory, Path path, String previousHome) {
        this.directory = directory;
        this.path = path;
        this.previousHome = previousHome;
    }

    /**
     * Writes {@link #defaults()} to a new temporary directory and selects it before any configuration loads. The file
     * is read lazily, so callers may rewrite it with {@link #write(Path, Properties)} before the client starts.
     */
    public static ClientConfigurationFixture install() throws IOException {
        Path directory = Files.createTempDirectory("luna-client-configuration-").toAbsolutePath().normalize();
        Path path = directory.resolve("client.properties");
        Path home = directory.resolve("home");
        try {
            Files.createDirectory(home);
            write(path, defaults());
            ClientConfiguration.selectFile(path.toString());
        } catch (IOException | RuntimeException exception) {
            delete(directory);
            throw exception;
        }
        String previousHome = System.getProperty("user.home");
        System.setProperty("user.home", home.toString());
        return new ClientConfigurationFixture(directory, path, previousHome);
    }

    /**
     * Returns a new, complete and valid configuration with fixed mode, a 1280x800 resizable preset and a small public
     * RSA key ({@code 3233}, {@code 17}).
     */
    public static Properties defaults() {
        try {
            return parse(new StringReader(DEFAULTS));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Reads a properties file as UTF-8.
     */
    public static Properties read(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return parse(reader);
        }
    }

    /**
     * Writes a properties file as UTF-8, replacing any existing file.
     */
    public static void write(Path file, Properties properties) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            properties.store(writer, null);
        }
    }

    /**
     * Returns the selected {@code client.properties} file.
     */
    public Path path() {
        return path;
    }

    /**
     * Returns the temporary directory that holds the selected file and the temporary {@code user.home}.
     */
    public Path directory() {
        return directory;
    }

    /**
     * Restores {@code user.home}, forgets the selected configuration and deletes the temporary directory.
     */
    @Override
    public void close() {
        if (previousHome == null) System.clearProperty("user.home");
        else System.setProperty("user.home", previousHome);
        ClientConfiguration.reset();
        delete(directory);
    }

    private static Properties parse(Reader reader) throws IOException {
        Properties properties = new Properties();
        properties.load(reader);
        return properties;
    }

    private static void delete(Path directory) {
        try (Stream<Path> paths = Files.walk(directory)) {
            for (Path entry : paths.sorted(Comparator.reverseOrder()).toArray(Path[]::new)) {
                try {
                    Files.deleteIfExists(entry);
                } catch (IOException exception) {
                    System.err.println("Unable to delete client configuration fixture file " + entry);
                }
            }
        } catch (IOException exception) {
            System.err.println("Unable to clean up client configuration fixture " + directory);
        }
    }
}
