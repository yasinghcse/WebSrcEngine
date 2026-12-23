package servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.apache.catalina.startup.Tomcat;
import org.json.simple.JSONValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WebApplicationTest {
    @TempDir
    Path tomcatBase;

    @Test
    void warServesSearchPageAndSearchesBundledData() throws Exception {
        var tomcat = new Tomcat();
        tomcat.setBaseDir(tomcatBase.toString());
        tomcat.setPort(0);
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        tomcat.getHost().setAppBase(Files.createDirectory(tomcatBase.resolve("webapps")).toString());
        tomcat.addWebapp("/WebSrcEngine", System.getProperty("websrc.war"));

        try {
            tomcat.start();
            var base = URI.create("http://127.0.0.1:" + tomcat.getConnector().getLocalPort() + "/WebSrcEngine/");
            try (var client = HttpClient.newHttpClient()) {
                var page = get(client, base);
                assertEquals(200, page.statusCode());
                assertTrue(page.body().contains("<title>Web Search Engine</title>"));

                var results = get(client, base.resolve("WebSrcController?act=getTopUrl&prefix=the"));
                assertEquals(200, results.statusCode());
                var urls = (List<?>) JSONValue.parseWithException(results.body());
                assertTrue(urls.stream().anyMatch(url -> url instanceof String link && link.startsWith("http")),
                        results.body());

                var data = get(client, base.resolve("WEB-INF/LinkedList-luis.ser"));
                assertEquals(404, data.statusCode());
            }
        } finally {
            try {
                tomcat.stop();
            } finally {
                tomcat.destroy();
            }
        }
    }

    private static HttpResponse<String> get(HttpClient client, URI uri)
            throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
