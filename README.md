# Boutique en ligne - Microservices
Java 17, Spring Boot 4.2.0, Spring Cloud, MySQL

Ordre de démarrage :
1. MySQL (port 3306)
2. eureka_server (8761)
3. customer_service (8081)
4. product_service (8082, puis 8083 avec -Dserver.port=8083)
5. order-service (8084)
6. api-gateway (8080)

Accès via la Gateway : http://localhost:8080/api/...