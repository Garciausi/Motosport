-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 19-08-2025 a las 04:57:45
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `motosport`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cargos`
--

CREATE TABLE `cargos` (
  `id_cargo` int(11) NOT NULL,
  `nombre_cargo` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `cargos`
--

INSERT INTO `cargos` (`id_cargo`, `nombre_cargo`) VALUES
(1, 'Gerente'),
(2, 'Empleado');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `empleados`
--

CREATE TABLE `empleados` (
  `id_empleado` int(11) NOT NULL,
  `id_cargo` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `correo` varchar(100) DEFAULT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `usuario` varchar(50) NOT NULL,
  `contrasena` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `empleados`
--

INSERT INTO `empleados` (`id_empleado`, `id_cargo`, `nombre`, `correo`, `telefono`, `usuario`, `contrasena`) VALUES
(1, 1, 'Usiel', '19409675@uagro.mx', '7447494306', 'usi', 'b8b4b727d6f5d1b61fff7be687f7970f'),
(5, 1, 'yahir', 'yajirantonio143@gmail.com', '7361181709', 'yahir', '81dc9bdb52d04dc20036dbd8313ed055'),
(6, 1, 'omar', 'omarsalgado@gmail.com', '7335841494', 'omar', '827ccb0eea8a706c4c34a16891f84e7b'),
(16, 1, 'Luis', 'lgar@hotmail.com', '7361176714', 'Admin2', '81dc9bdb52d04dc20036dbd8313ed055'),
(19, 2, 'Ema', 'usielsotelog@gmail.com', '4251365842', 'ema', '12345');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `especificaciones_moto`
--

CREATE TABLE `especificaciones_moto` (
  `id_especificacion` int(11) NOT NULL,
  `id_moto` int(11) NOT NULL,
  `cilindrada` int(11) DEFAULT NULL,
  `potencia` int(11) DEFAULT NULL,
  `motor` varchar(50) DEFAULT NULL,
  `transmision` varchar(50) DEFAULT NULL,
  `peso` float DEFAULT NULL,
  `velocidad_maxima` int(11) DEFAULT NULL,
  `combustible` varchar(30) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `especificaciones_moto`
--

INSERT INTO `especificaciones_moto` (`id_especificacion`, `id_moto`, `cilindrada`, `potencia`, `motor`, `transmision`, `peso`, `velocidad_maxima`, `combustible`) VALUES
(2, 77, 998, 200, '4 cilindros', '6 velocidades', 254, 312, '17'),
(3, 78, 998, 310, '4 cilindros', '6 velocidades', 260, 350, '17'),
(4, 79, 999, 210, '4 cilindros', '6 velocidades', 193.5, 310, '16.5'),
(7, 82, 279, 20, '4 tiempos', '5 velocidades', 155, 120, '13'),
(8, 83, 220, 18, '4 tiempos', '5 velocidades', 152, 120, '13'),
(9, 84, 200, 17, '4 tiempos', '5 velocidades', 138, 110, '12'),
(15, 90, 250, 20, '4 tiempos', 'Manual 6 velocidades', 142, 125, '12'),
(16, 64, 150, 13, '4 tiempos', 'Manual 6 velocidades', 128, 105, '12'),
(17, 65, 160, 14, '4 tiempos', 'Manual 5 velocidades', 132, 110, '12'),
(18, 66, 270, 18, '4 tiempos', 'Manual 5 velocidades', 148, 120, '13'),
(19, 67, 189, 16, '4 tiempos', 'Manual 5 velocidades', 126, 110, '11'),
(22, 92, 279, 24, '4 tiempos', 'Manual 6 velocidades', 162, 135, '12');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `motos`
--

CREATE TABLE `motos` (
  `id_moto` int(11) NOT NULL,
  `marca` varchar(50) NOT NULL,
  `modelo` varchar(50) NOT NULL,
  `anio` year(4) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `stok` int(11) NOT NULL,
  `categoria` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `motos`
--

INSERT INTO `motos` (`id_moto`, `marca`, `modelo`, `anio`, `precio`, `stok`, `categoria`) VALUES
(64, 'Italika', '150Z', '2025', 36999.00, 10, 'Urbana'),
(65, 'Hunk', '160R', '2025', 39999.00, 6, 'Urbana'),
(66, 'Vento', 'CrossMax 300 Rally', '2025', 40999.00, 8, 'Doble Proposito'),
(67, 'Honda', 'XR190L', '2026', 63990.00, 5, 'Doble Proposito'),
(77, 'Yamaha', 'R1', '2025', 824999.00, 1, 'Deportiva'),
(78, 'Kawasaki', 'Ninja H2R', '2024', 899999.00, 5, 'Deportiva'),
(79, 'BMW', 'S 1000 RR', '2024', 825999.00, 10, 'Deportiva'),
(82, 'Italika', 'Chopper TC300', '2024', 65000.00, 12, 'Chopper'),
(83, 'Bajaj', 'Avenger 220', '2024', 63499.00, 15, 'Chopper'),
(84, 'Senda', 'Santana 200', '2024', 250000.00, 8, 'Chopper'),
(90, 'Italika', '250Z', '2025', 49999.00, 15, 'Urbana'),
(92, 'Italika', 'DM300', '2024', 41999.00, 15, 'Doble Proposito');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `moto_colores`
--

CREATE TABLE `moto_colores` (
  `id_color` int(11) NOT NULL,
  `id_moto` int(11) DEFAULT NULL,
  `color_nombre` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `moto_colores`
--

INSERT INTO `moto_colores` (`id_color`, `id_moto`, `color_nombre`) VALUES
(227, 82, '#FF1C1C1C'),
(228, 83, '#FF1A1A1A'),
(229, 84, '#FF000000'),
(271, 79, '#FF000000'),
(277, 90, '#FF000000'),
(279, 64, '#FF1DF55B'),
(282, 65, '#FF2760FF'),
(284, 66, '#FFFF1440'),
(286, 67, '#FFFF442F'),
(297, 92, '#FF959595'),
(306, 77, '#FF1200FF'),
(307, 78, '#FF1E1E1E');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `moto_imagenes`
--

CREATE TABLE `moto_imagenes` (
  `id_imagen` int(11) NOT NULL,
  `id_moto` int(11) DEFAULT NULL,
  `url_imagen` varchar(255) DEFAULT NULL,
  `url_imagen2` varchar(255) DEFAULT NULL,
  `url_imagen3` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `moto_imagenes`
--

INSERT INTO `moto_imagenes` (`id_imagen`, `id_moto`, `url_imagen`, `url_imagen2`, `url_imagen3`) VALUES
(91, 64, 'moto_64_0.png', 'moto_64_1.png', 'moto_64_2.png'),
(92, 65, 'moto_65_0.png', 'moto_65_1.png', 'moto_65_2.png'),
(93, 66, 'moto_66_0.png', 'moto_66_1.png', 'moto_66_2.png'),
(94, 67, 'moto_67_0.png', 'moto_67_1.png', 'moto_67_2.png'),
(102, 77, 'moto_77_0.png', 'moto_77_1.png', 'moto_77_2.png'),
(103, 78, 'moto_78_0.png', 'moto_78_1.png', 'moto_78_2.png'),
(104, 79, 'moto_79_0.png', 'moto_79_1.png', 'moto_79_2.png'),
(107, 82, 'moto_82_0.png', 'moto_82_1.png', 'moto_82_2.png'),
(108, 83, 'moto_83_0.png', 'moto_83_1.png', 'moto_83_2.png'),
(109, 84, 'moto_84_0.png', 'moto_84_1.png', 'moto_84_2.png'),
(115, 90, 'moto_90_0.png', 'moto_90_1.png', 'moto_90_2.png'),
(117, 92, 'moto_92_0.png', 'moto_92_1.png', 'moto_92_2.png');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `cargos`
--
ALTER TABLE `cargos`
  ADD PRIMARY KEY (`id_cargo`);

--
-- Indices de la tabla `empleados`
--
ALTER TABLE `empleados`
  ADD PRIMARY KEY (`id_empleado`),
  ADD UNIQUE KEY `usuario` (`usuario`);

--
-- Indices de la tabla `especificaciones_moto`
--
ALTER TABLE `especificaciones_moto`
  ADD PRIMARY KEY (`id_especificacion`),
  ADD KEY `id_moto` (`id_moto`);

--
-- Indices de la tabla `motos`
--
ALTER TABLE `motos`
  ADD PRIMARY KEY (`id_moto`);

--
-- Indices de la tabla `moto_colores`
--
ALTER TABLE `moto_colores`
  ADD PRIMARY KEY (`id_color`),
  ADD KEY `id_moto` (`id_moto`);

--
-- Indices de la tabla `moto_imagenes`
--
ALTER TABLE `moto_imagenes`
  ADD PRIMARY KEY (`id_imagen`),
  ADD KEY `id_moto` (`id_moto`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `cargos`
--
ALTER TABLE `cargos`
  MODIFY `id_cargo` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `empleados`
--
ALTER TABLE `empleados`
  MODIFY `id_empleado` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT de la tabla `especificaciones_moto`
--
ALTER TABLE `especificaciones_moto`
  MODIFY `id_especificacion` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=26;

--
-- AUTO_INCREMENT de la tabla `motos`
--
ALTER TABLE `motos`
  MODIFY `id_moto` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=96;

--
-- AUTO_INCREMENT de la tabla `moto_colores`
--
ALTER TABLE `moto_colores`
  MODIFY `id_color` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=308;

--
-- AUTO_INCREMENT de la tabla `moto_imagenes`
--
ALTER TABLE `moto_imagenes`
  MODIFY `id_imagen` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=121;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `especificaciones_moto`
--
ALTER TABLE `especificaciones_moto`
  ADD CONSTRAINT `especificaciones_moto_ibfk_1` FOREIGN KEY (`id_moto`) REFERENCES `motos` (`id_moto`);

--
-- Filtros para la tabla `moto_colores`
--
ALTER TABLE `moto_colores`
  ADD CONSTRAINT `moto_colores_ibfk_1` FOREIGN KEY (`id_moto`) REFERENCES `motos` (`id_moto`);

--
-- Filtros para la tabla `moto_imagenes`
--
ALTER TABLE `moto_imagenes`
  ADD CONSTRAINT `moto_imagenes_ibfk_1` FOREIGN KEY (`id_moto`) REFERENCES `motos` (`id_moto`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
