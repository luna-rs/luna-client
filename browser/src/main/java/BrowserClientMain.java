import luna.CacheBootstrap;
import luna.ClientConfiguration;
import luna.ClientPaths;
import luna.browser.BrowserConfiguration;
import org.teavm.jso.JSBody;
import sign.signlink;

/**
 * Boots the shared Java client using the browser platform without the desktop process lifecycle.
 *
 * @author lare96
 */
public final class BrowserClientMain {

    private static boolean started;
    private static long startedAt;

    private BrowserClientMain() {
    }

    public static void main(String[] args) {
        if (started) return;
        started = true;
        startedAt = System.currentTimeMillis();
        System.setProperty("user.home", "/files");
        try {
            BrowserConfiguration.load();
            ClientConfiguration configuration = ClientConfiguration.get();
            String host = configuration.string("connectHost");
            int portOffset = configuration.integer("portOffset", 0, 65534);
            int port = configuration.integer("connectPort", 1, 65535) + portOffset;
            if (!configurationMatches(host, port, configuration.string("websocketUrl"))) {
                throw new IllegalStateException("The browser connection must match the selected client.properties. Rebuild the browser site.");
            }
            System.out.println("TeaVM: shared Java client starting");
            System.out.println(configuration.string("clientName"));
            System.out.println("Server: " + host + ":" + port);
            System.out.println("Browser cache: " + ClientPaths.cacheDirectory());
            CacheBootstrap.installBundledCache();
            client.world = configuration.integer("world", 0, 65535);
            client.portOffset = portOffset;
            if (configuration.bool("lowMemory")) client.switchToLowMem();
            else client.switchToHighMem();
            client.memberServer = configuration.bool("members");
            signlink.storeid = configuration.integer("cacheStoreId", 0, 255);
            signlink.startpriv(luna.browser.net.InetAddress.getByName(host));
            byte[] title = new FileStore(1, 0x927c0, signlink.cache_dat, signlink.cache_idx[0]).get(1);
            if (title == null) {
                throw new IllegalStateException("The verified browser cache could not read its title archive");
            }
            Archive titleArchive = new Archive(title);
            if (titleArchive.get("p11_full.dat") == null)
                throw new IllegalStateException("The browser cache title archive is missing its font data");
            System.out.println("Shared cache decoder ready: " + title.length + " title archive bytes");
            client.settings = ClientSettings.load();
            SceneGraph.setResizableDrawDistanceIncrease(0);
            ParallelRasterizer.setThreadCount(1);
            client game = new client();
            game.start(765, 503);
        } catch (BrowserConfiguration.OutdatedPageException exception) {
            clientUpdateRequired();
        } catch (Exception exception) {
            exception.printStackTrace();
            clientFailed();
        }
    }

    public static void clientReady() {
        System.out.println("TeaVM client ready in " + (System.currentTimeMillis() - startedAt) + " ms");
        showReady();
    }

    @JSBody(script = "window.LunaClientScreen.failed('Unable to load the game.');")
    public static native void clientFailed();

    @JSBody(script = "window.LunaClientScreen.updateRequired();")
    public static native void clientUpdateRequired();

    @JSBody(params = {"host", "port", "websocketUrl"}, script = """
            var config = window.LUNA_CLIENT_CONFIG;
            return !!config && config.host === host && config.port === port
                && config.websocketUrl === websocketUrl;
            """)
    private static native boolean configurationMatches(String host, int port, String websocketUrl);

    @JSBody(script = "window.LunaClientScreen.ready();")
    private static native void showReady();
}
