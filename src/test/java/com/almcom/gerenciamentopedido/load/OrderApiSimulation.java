package com.almcom.gerenciamentopedido.load;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.time.Duration;
import java.util.UUID;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.rampUsers;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class OrderApiSimulation extends Simulation {

    private final HttpProtocolBuilder httpProtocol = http
            .baseUrl(System.getProperty("baseUrl", "http://localhost:8080"))
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    private final ScenarioBuilder createOrders = scenario("Create Orders")
            .exec(session -> session.set("externalId", "LOAD-" + UUID.randomUUID()))
            .exec(http("post order")
                    .post("/api/orders")
                    .body(StringBody("""
                            {
                              \"externalOrderId\": \"#{externalId}\",
                              \"items\": [
                                { \"sku\": \"SKU-1\", \"unitPrice\": 10.0, \"quantity\": 2 },
                                { \"sku\": \"SKU-2\", \"unitPrice\": 5.0, \"quantity\": 4 }
                              ]
                            }
                            """))
                    .check(status().in(201, 409)));

    {
        setUp(
                createOrders.injectOpen(
                        rampUsers(200).during(Duration.ofSeconds(20)),
                        constantUsersPerSec(80).during(Duration.ofSeconds(40))
                )
        ).protocols(httpProtocol);
    }
}

