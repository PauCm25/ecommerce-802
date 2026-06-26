# Simulador de Comercio Electrónico - Backend API 

Este repositorio contiene el desarrollo del backend para una simulación completa de una plataforma de comercio electrónico (E-commerce). El proyecto fue diseñado con un enfoque académico riguroso para modelar y resolver las reglas de negocio típicas de una tienda virtual, abarcando la gestión de usuarios, flujos de carritos de compras y catálogos de productos.

---

## Tecnologías y Herramientas Utilizadas

*   **Lenguaje de Programación:** Java 17 (JDK 17)
*   **Framework Principal:** Spring Boot
*   **Entorno de Desarrollo (IDE):** IntelliJ IDEA
*   **Sistema Gestor de Base de Datos:** PostgreSQL
*   **Pruebas de Integración y Validación de Endpoints:** Postman
*   **Control de Versiones:** Git & GitHub

---

## Arquitectura del Sistema

El sistema se ha construido siguiendo rigurosamente los principios de **Arquitectura Limpia (Clean Architecture)**. El código fuente está desacoplado en tres capas independientes con responsabilidades claramente definidas:

1.  **Dominio:** Contiene las entidades esenciales del negocio (`Usuario`, `Producto` y las reglas lógicas puras, libre de dependencias de frameworks o librerías externas.
2.  **Aplicación:** Implementa los casos de uso específicos del e-commerce (añadir productos al carrito, procesar una compra, registrar usuarios) y define los puertos de comunicación.
3.  **Infraestructura:** Contiene las implementaciones técnicas concretas, incluyendo los controladores de las APIs REST de Spring Boot, los repositorios de Spring Data JPA para el acceso a datos y la configuración de la base de datos PostgreSQL.

Esta estructura modular asegura la mantenibilidad del software, la facilidad para realizar pruebas y la independencia total de la lógica frente a las herramientas técnicas de la infraestructura.

---

## Robustez y Estrategia de Pruebas

*   **Manejo Global de Excepciones:** Se implementó un controlador centralizado para capturar fallos en los flujos lógicos y retornar respuestas estandarizadas al cliente, garantizando la estabilidad de las APIs.
*   **Validación de Datos:** Se incluyeron reglas estrictas de validación de entrada de datos para asegurar la integridad de la información antes de ser procesada por las capas de negocio.
*   **Pruebas de Integración:** Todo el flujo interactivo de los endpoints y la comunicación entre capas se validó de extremo a extremo mediante suites de pruebas automatizadas en **Postman**.

---

## Ejecución y Pruebas (Postman)

### 1. Prerrequisitos
*   Tener instalado el **JDK 17**.
*   Contar con una instancia de **PostgreSQL** configurada según los parámetros del archivo `application.properties`.
*   Tener instalado **Postman** para interactuar con los servicios.
