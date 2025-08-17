Proyecto de Microservicio - Products

EstE proyecto contiene dos microservicio desarrollado con Spring Boot 3, WebFlux, programación reactiva y programación funcional con Optionals. Los servicios gestionan Productos.


1. Microservicio de Productos
	•	Puerto: 8082
	•	Responsabilidades:
	•	Crear, listar, actualizar, buscar por id y eliminar productos.
	•	Los productos son utilizados por el microservicio de Órdenes.

URL de Swagger UI:
http://localhost:8082/swagger-ui/index.html#

⸻

⚡ Cómo Ejecutar los Microservicios
	1.	Construir el proyecto

	2.	Ejecutar el microservicio de Productos

./mvnw spring-boot:run

	•	Se ejecuta en http://localhost:8082

⸻

🔹 Ejemplos de Peticiones

Productos
	•	GET todos los productos:

GET http://localhost:8082/products/v1

	•	PUT actualizar producto:

PUT http://localhost:8082/products/v1/{id}
Content-Type: application/json

{
  "name": "Nombre Actualizado del Producto",
  "price": 1200.50
}

