/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package nemanjav.soa_a;

import java.io.IOException;
import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import nemanjav.soa_a.dao.ResourcesManager;
import nemanjav.soa_a.rest.RestApplication;
import nemanjav.soa_a.service.PrijavaServiceFactory;

/**
 *
 * @author nemvel
 */
public class SOA_A {

    public static final String BASE_URI = "http://localhost:8080/";

    public static void main(String[] args) throws IOException {

        ResourcesManager.init();
        PrijavaServiceFactory.get();
        System.out.println("Prijava: " + PrijavaServiceFactory.opis());

        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
            URI.create(BASE_URI),
            new RestApplication()
        );

        System.out.println("REST server je pokrenut.");
        System.out.println("Adresa: " + BASE_URI + "api/studenti");

        System.in.read();

        server.shutdownNow();
        ResourcesManager.close();
    }
}
