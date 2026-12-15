-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 15-12-2026 a las 03:02:09
-- Versión del servidor: 10.11.19-MariaDB
-- Versión de PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `copihue_express`
--
CREATE DATABASE IF NOT EXISTS `copihue_express` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `copihue_express`;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `envios`
--

CREATE TABLE IF NOT EXISTS `envios` (
                                        `codigo` varchar(9) NOT NULL,
    `tipo` enum('Sobre','Paquete','Carga') NOT NULL,
    `descripcion` varchar(60) NOT NULL,
    `destinatario` varchar(100) NOT NULL,
    `ciudad` varchar(100) NOT NULL,
    `zona` enum('Local','Regional','Nacional') NOT NULL,
    `estado` enum('Admitido','En bodega','En ruta','Entregado') NOT NULL DEFAULT 'Admitido',
    `rut_remitente` varchar(10) NOT NULL,
    `cantidad_hojas` int(11) DEFAULT NULL,
    `servicio` enum('Normal','Certificado') DEFAULT NULL,
    `peso` int(11) DEFAULT NULL,
    `tamanio` enum('Pequeño','Mediano','Grande') DEFAULT NULL,
    `cantidad_bultos` int(11) DEFAULT NULL,
    PRIMARY KEY (`codigo`),
    KEY `rut_remitente` (`rut_remitente`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `envios`
--

INSERT INTO `envios` (`codigo`, `tipo`, `descripcion`, `destinatario`, `ciudad`, `zona`, `estado`, `rut_remitente`, `cantidad_hojas`, `servicio`, `peso`, `tamanio`, `cantidad_bultos`) VALUES
                                                                                                                                                                                            ('CG-000001', 'Carga', 'Mercadería', 'Carlos Pérez', 'Santiago', 'Nacional', 'Admitido', '99999999-K', NULL, NULL, 120, NULL, 3),
                                                                                                                                                                                            ('CG-000002', 'Carga', 'Materiales de construcción', 'Francisco Silva', 'Los Ángeles', 'Regional', 'En ruta', '99999997-K', NULL, NULL, 200, NULL, 5),
                                                                                                                                                                                            ('PQ-000001', 'Paquete', 'Ropa deportiva', 'Pedro Soto', 'Concepción', 'Local', 'Entregado', '99999999-K', NULL, NULL, 8, 'Mediano', NULL),
                                                                                                                                                                                            ('PQ-000002', 'Paquete', 'Artículos electrónicos', 'Diego Martínez', 'Chillán', 'Regional', 'En bodega', '99999998-K', NULL, NULL, 15, 'Grande', NULL),
                                                                                                                                                                                            ('SB-000001', 'Sobre', 'Documentos', 'Juan Pérez', 'Los Ángeles', 'Regional', 'Admitido', '99999999-K', 60, 'Certificado', NULL, NULL, NULL),
                                                                                                                                                                                            ('SB-000002', 'Sobre', 'Documentos personales', 'Felipe Soto', 'Concepción', 'Local', 'Admitido', '99999996-K', 20, 'Normal', NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `remitentes`
--

CREATE TABLE IF NOT EXISTS `remitentes` (
                                            `rut` varchar(10) NOT NULL,
    `nombre` varchar(100) NOT NULL,
    `telefono` char(9) NOT NULL,
    PRIMARY KEY (`rut`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `remitentes`
--

INSERT INTO `remitentes` (`rut`, `nombre`, `telefono`) VALUES
                                                           ('99999996-K', 'Remitente de Prueba 4', '987654321'),
                                                           ('99999997-K', 'Remitente de Prueba 3', '934567890'),
                                                           ('99999998-K', 'Remitente de Prueba 2', '923456789'),
                                                           ('99999999-K', 'Remitente de Prueba', '912345678');

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `envios`
--
ALTER TABLE `envios`
    ADD CONSTRAINT `envios_ibfk_1` FOREIGN KEY (`rut_remitente`) REFERENCES `remitentes` (`rut`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
