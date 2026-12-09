// Base URL of the Spring Boot API, used by every service.
// Kubernetes: the backend is exposed by the NodePort Service on 30081.
// Local development (mvn spring-boot:run): use 'http://localhost:8080'.
export const API_BASE_URL = 'http://localhost:30081';
