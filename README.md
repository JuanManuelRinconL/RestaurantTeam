# 🍽️ Restaurant Management API

API REST completa para la gestión de un restaurante desarrollada con Spring Boot 3.5.4.

## 📋 Descripción

Sistema de gestión integral para restaurantes que incluye:
- **Gestión de usuarios** (Clientes, Meseros, Administradores, Chefs)
- **Gestión de mesas** (Estado, ocupación, tickets)
- **Gestión de menú** (Platos, precios, descripción)
- **Gestión de pedidos** (Creación, seguimiento, estados)
- **Gestión de pagos** (Métodos de pago, facturación)

## 🛠️ Tecnologías Utilizadas

- **Spring Boot 3.5.4**
- **Spring Data JPA**
- **Spring Security**
- **MySQL 8.4.6**
- **Lombok**
- **MapStruct**
- **Swagger/OpenAPI 3.0**
- **Maven**

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture** con las siguientes capas:

```
src/main/java/com/example/demo/restaurant/
├── config/          # Configuraciones de la aplicación
├── controller/      # Controladores REST
├── dto/            # Data Transfer Objects
│   ├── common/     # DTOs comunes
│   ├── request/    # DTOs de petición
│   └── response/   # DTOs de respuesta
├── entity/         # Entidades JPA
├── enums/          # Enumeraciones
├── exception/      # Manejo de excepciones
├── repository/     # Repositorios de datos
└── service/        # Lógica de negocio
```

## 🚀 Instalación y Configuración

### Prerrequisitos
- Java 17+
- Maven 3.6+
- MySQL 8.0+

### Configuración de Base de Datos

1. Instalar MySQL Server
2. Crear la base de datos:
```sql
CREATE DATABASE restaurant_management;
```

3. Configurar las credenciales en `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/restaurant_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=tu_password
```

### Ejecución

1. Clonar el repositorio:
```bash
git clone https://github.com/veynzu/RestaurantTeam.git
cd RestaurantTeam
```

2. Compilar el proyecto:
```bash
mvn clean compile
```

3. Ejecutar la aplicación:
```bash
mvn spring-boot:run
```

4. La aplicación estará disponible en: `http://localhost:8080`

## 📚 Documentación de la API

### Swagger UI
- **URL**: `http://localhost:8080/swagger-ui.html`
- **API Docs**: `http://localhost:8080/v3/api-docs`

### Endpoints Principales

#### Usuarios
- `GET /api/users` - Listar usuarios
- `POST /api/users` - Crear usuario
- `GET /api/users/{id}` - Obtener usuario por ID
- `PUT /api/users/{id}` - Actualizar usuario
- `DELETE /api/users/{id}` - Eliminar usuario

#### Mesas
- `GET /api/tables` - Listar mesas
- `POST /api/tables` - Crear mesa
- `GET /api/tables/{id}` - Obtener mesa por ID
- `PUT /api/tables/{id}` - Actualizar mesa

#### Menú
- `GET /api/menu` - Listar platos
- `POST /api/menu` - Crear plato
- `GET /api/menu/{id}` - Obtener plato por ID
- `PUT /api/menu/{id}` - Actualizar plato
- `DELETE /api/menu/{id}` - Eliminar plato

#### Pedidos
- `GET /api/orders` - Listar pedidos
- `POST /api/orders` - Crear pedido
- `GET /api/orders/{id}` - Obtener pedido por ID
- `PUT /api/orders/{id}/status` - Actualizar estado del pedido

#### Pagos
- `GET /api/payments` - Listar pagos
- `POST /api/payments` - Crear pago
- `GET /api/payments/{orderId}` - Obtener pagos por pedido

## 🗄️ Modelo de Datos

### Entidades Principales

- **User**: Usuarios del sistema (Clientes, Empleados)
- **RestaurantTable**: Mesas del restaurante
- **Dish**: Platos del menú
- **Order**: Pedidos de clientes
- **OrderDetail**: Detalles de pedidos
- **Payment**: Pagos realizados

### Roles de Usuario

- **CLIENTE**: Puede hacer pedidos y ver menú
- **MESERO**: Puede crear pedidos para mesas
- **ADMINISTRADOR**: Gestión completa del sistema
- **CHEF**: Actualizar estado de pedidos

## 🔒 Seguridad

- Spring Security configurado
- Autenticación básica (usuario: admin, contraseña: admin123)
- JWT implementado (pendiente de activación)

## 🧪 Testing

```bash
# Ejecutar tests
mvn test

# Ejecutar tests con cobertura
mvn test jacoco:report
```

## 📊 Características Técnicas

- **Validaciones**: Bean Validation en todos los DTOs
- **Manejo de errores**: Excepciones globales personalizadas
- **Paginación**: Implementada en todos los endpoints de listado
- **Logging**: Configurado con SLF4J
- **Documentación**: OpenAPI 3.0 con Swagger UI
- **Base de datos**: JPA/Hibernate con MySQL

## 🤝 Contribución

1. Fork el proyecto
2. Crear una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abrir un Pull Request

## 📝 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.

## 👨‍💻 Autor

**Veynzu**
- GitHub: [@veynzu](https://github.com/veynzu)
- Email: andresf.ruize@uqvirtual.edu.co

## 📞 Soporte

Si tienes alguna pregunta o problema, por favor:
1. Revisa la documentación de Swagger UI
2. Abre un issue en GitHub
3. Contacta al desarrollador

---

**Desarrollado con ❤️ para la gestión de restaurantes**
