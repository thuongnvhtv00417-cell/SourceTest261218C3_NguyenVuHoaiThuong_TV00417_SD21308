package com.demo.selenium.base;

import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;

import java.net.ServerSocket;

/** Khoi dong AppServer (Embedded Tomcat) mot lan cho ca bo test Selenium, tren cong trong. */
public final class EmbeddedServer {

    private static Tomcat tomcat;
    private static int port;

    private EmbeddedServer() {
    }

    public static synchronized String start() throws Exception {
        if (tomcat == null) {
            port = freePort();
            tomcat = AppServer.createAndStart(port);
            Runtime.getRuntime().addShutdownHook(new Thread(EmbeddedServer::stop));
        }
        return baseUrl();
    }

    public static String baseUrl() {
        return "http://localhost:" + port;
    }

    public static synchronized void stop() {
        if (tomcat != null) {
            try {
                tomcat.stop();
                tomcat.destroy();
            } catch (Exception ignored) {
                // dong may chu, khong anh huong ket qua test
            }
            tomcat = null;
        }
    }

    private static int freePort() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}