# TrabajoSQL

este es el codigo de la base de datos SQL

CREATE DATABASE empresa_db;
USE empresa_db;


CREATE TABLE departamentos (
    id_depto INT AUTO_INCREMENT PRIMARY KEY,
    nombre_depto VARCHAR(50) NOT NULL
);


INSERT INTO departamentos (nombre_depto) VALUES ('Recursos Humanos'), ('Finanzas'), ('IT');


CREATE TABLE empleados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    id_depto INT,
    ruta_foto VARCHAR(255),
    FOREIGN KEY (id_depto) REFERENCES departamentos(id_depto)
);
