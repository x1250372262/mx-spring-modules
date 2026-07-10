package com.mx.spring.dev.startup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

@Slf4j
public class MxStartupInfoPrinter implements ApplicationRunner {

    private final Environment env;

    public MxStartupInfoPrinter(Environment env) {
        this.env = env;
    }

    private static String getLocalIp() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || !ni.isUp()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "127.0.0.1";
    }

    @Override
    public void run(ApplicationArguments args) {
        String port = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "");
        String appName = env.getProperty("spring.application.name", "");

        String localhostUrl = "http://127.0.0.1:" + port + contextPath;
        String hostUrl = "http://localhost:" + port + contextPath;
        String lanUrl = "http://" + getLocalIp() + ":" + port + contextPath;

        log.info("""
                        
                        ----------------------------------------------------------
                          {} 启动成功!
                        ----------------------------------------------------------
                          Local:     {}
                          Host:      {}
                          Network:   {}
                        ----------------------------------------------------------""",
                appName, localhostUrl, hostUrl, lanUrl);
    }
}
