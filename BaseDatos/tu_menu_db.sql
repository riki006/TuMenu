-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 02-12-2026 a las 04:57:09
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
-- Base de datos: `tu_menu_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categorias`
--

CREATE TABLE `categorias` (
  `id_categoria` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `imagen` varchar(1000) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `categorias`
--

INSERT INTO `categorias` (`id_categoria`, `nombre`, `descripcion`, `imagen`) VALUES
(1, 'Comidas rápidas', 'Sabores clásicos, recién preparados.', 'uploads/categorias/comidas.jpeg'),
(2, 'Bebidas', 'Opciones frescas para acompañar.', 'uploads/categorias/bebidas.jpeg'),
(3, 'Postres', 'El final dulce que mereces.', 'uploads/categorias/postres.jpeg');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `configuracion_restaurante`
--

CREATE TABLE `configuracion_restaurante` (
  `id_configuracion` int(11) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `telefono` varchar(30) DEFAULT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `horario` varchar(255) DEFAULT NULL,
  `descripcion` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `configuracion_restaurante`
--

INSERT INTO `configuracion_restaurante` (`id_configuracion`, `nombre`, `telefono`, `direccion`, `horario`, `descripcion`) VALUES
(1, 'Tu Menú', '7502-4084', 'Interior de la Universidad Luterana Salvadoreña', 'Lunes a domingo, 9:00 a. m. - 8:00 p. m.', 'Restaurante');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `favoritos`
--

CREATE TABLE `favoritos` (
  `id_favorito` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `id_platillo` int(11) NOT NULL,
  `fecha_registro` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `favoritos`
--

INSERT INTO `favoritos` (`id_favorito`, `id_usuario`, `id_platillo`, `fecha_registro`) VALUES
(4, 3, 2, '2026-11-24 03:45:24'),
(7, 10, 1, '2026-11-29 17:28:22');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `historial_envios`
--

CREATE TABLE `historial_envios` (
  `id_envio` int(11) NOT NULL,
  `id_promocion` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `correo_destino` varchar(150) NOT NULL,
  `asunto` varchar(255) NOT NULL,
  `estado` enum('pendiente','procesando','enviado','fallido','cancelado') NOT NULL DEFAULT 'pendiente',
  `intentos` int(10) UNSIGNED NOT NULL DEFAULT 0,
  `mensaje_error` text DEFAULT NULL,
  `fecha_envio` datetime DEFAULT NULL,
  `ultimo_intento` datetime DEFAULT NULL,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  `fecha_actualizacion` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `historial_envios`
--

INSERT INTO `historial_envios` (`id_envio`, `id_promocion`, `id_usuario`, `correo_destino`, `asunto`, `estado`, `intentos`, `mensaje_error`, `fecha_envio`, `ultimo_intento`, `fecha_creacion`, `fecha_actualizacion`) VALUES
(1, 1, 9, 'rikijr503100@gmail.com', 'Tu Menú | Super promocion 2x1 en hamburguesas', 'enviado', 1, NULL, '2026-11-25 01:13:38', '2026-11-25 01:13:36', '2026-11-25 07:13:36', '2026-11-25 07:13:38'),
(2, 2, 9, 'rikijr503100@gmail.com', 'Tu Menú | 20% de descuento en pizza', 'enviado', 1, NULL, '2026-11-25 01:29:39', '2026-11-25 01:29:36', '2026-11-25 07:29:36', '2026-11-25 07:29:39'),
(3, 1, 10, 'ld6209014@gmail.com', 'Tu Menú | Super promocion 2x1 en hamburguesas', 'enviado', 1, NULL, '2026-11-26 19:03:49', '2026-11-26 19:03:38', '2026-11-27 01:03:38', '2026-11-27 01:03:49'),
(4, 2, 10, 'ld6209014@gmail.com', 'Tu Menú | 20% de descuento en pizza', 'enviado', 1, NULL, '2026-11-26 19:29:28', '2026-11-26 19:29:19', '2026-11-27 01:29:19', '2026-11-27 01:29:28'),
(5, 1, 11, 'tutajr100@gmail.com', 'Tu Menú | Super promocion 2x1 en hamburguesas', 'enviado', 1, NULL, '2026-11-26 19:41:09', '2026-11-26 19:41:01', '2026-11-27 01:41:01', '2026-11-27 01:41:09'),
(6, 9, 9, 'rikijr503100@gmail.com', 'Tu Menú | OFERTA DE POLLO', 'enviado', 1, NULL, '2026-11-26 19:57:12', '2026-11-26 19:57:04', '2026-11-27 01:57:04', '2026-11-27 01:57:12'),
(7, 9, 10, 'ld6209014@gmail.com', 'Tu Menú | OFERTA DE POLLO', 'enviado', 1, NULL, '2026-11-26 19:57:27', '2026-11-26 19:57:21', '2026-11-27 01:57:21', '2026-11-27 01:57:27'),
(8, 9, 11, 'tutajr100@gmail.com', 'Tu Menú | OFERTA DE POLLO', 'enviado', 1, NULL, '2026-11-26 19:57:35', '2026-11-26 19:57:27', '2026-11-27 01:57:27', '2026-11-27 01:57:35'),
(9, 10, 9, 'rikijr503100@gmail.com', 'Tu Menú | promoción de pasta', 'enviado', 1, NULL, '2026-11-29 11:37:46', '2026-11-29 11:37:43', '2026-11-29 17:37:43', '2026-11-29 17:37:46'),
(10, 10, 10, 'ld6209014@gmail.com', 'Tu Menú | promoción de pasta', 'enviado', 1, NULL, '2026-11-29 11:37:49', '2026-11-29 11:37:46', '2026-11-29 17:37:46', '2026-11-29 17:37:49'),
(11, 10, 11, 'tutajr100@gmail.com', 'Tu Menú | promoción de pasta', 'enviado', 1, NULL, '2026-11-29 11:37:51', '2026-11-29 11:37:49', '2026-11-29 17:37:49', '2026-11-29 17:37:51');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `platillos`
--

CREATE TABLE `platillos` (
  `id_platillo` int(11) NOT NULL,
  `id_categoria` int(11) NOT NULL,
  `nombre` varchar(150) NOT NULL,
  `descripcion` text NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `imagen` varchar(1000) DEFAULT NULL,
  `disponible` tinyint(1) NOT NULL DEFAULT 1,
  `destacado` tinyint(1) NOT NULL DEFAULT 0,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `platillos`
--

INSERT INTO `platillos` (`id_platillo`, `id_categoria`, `nombre`, `descripcion`, `precio`, `imagen`, `disponible`, `destacado`, `fecha_creacion`) VALUES
(1, 1, 'Hamburguesa clásica', 'Carne jugosa, queso, lechuga fresca, tomate y nuestra salsa especial.', 3.50, 'uploads/platillos/hamburguesa.jpeg', 1, 0, '2026-11-21 22:41:06'),
(2, 1, 'Pizza personal', 'Masa artesanal, salsa de tomate, mozzarella y albahaca fresca.', 5.00, 'uploads/platillos/pizza.jpeg', 1, 0, '2026-11-21 22:41:06'),
(3, 2, 'Limonada natural', 'Bebida refrescante preparada con limón natural.', 1.50, 'uploads/platillos/limonada.jpeg', 1, 0, '2026-11-21 22:41:06'),
(4, 3, 'Pastel de chocolate', 'Delicioso pastel de chocolate con una textura suave y cremosa.', 2.50, 'uploads/platillos/pastel.jpeg', 1, 0, '2026-11-21 22:41:06'),
(6, 1, 'Pollo a la plancha', 'Pollo acompañado de vegetales', 5.50, 'uploads/platillos/aa049bbc81bf31b4e021c562b8b0ef00.jpg', 1, 0, '2026-11-23 19:42:15'),
(8, 1, 'Pasta', 'Lasaña de pollo', 5.00, 'uploads/platillos/a489cf140d1095832a0dcce6eae9e512.jpg', 1, 1, '2026-11-29 17:34:46');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `preferencias_notificaciones`
--

CREATE TABLE `preferencias_notificaciones` (
  `id_usuario` int(11) NOT NULL,
  `recibir_promociones` tinyint(1) NOT NULL DEFAULT 0,
  `fecha_consentimiento` datetime DEFAULT NULL,
  `fecha_cancelacion` datetime DEFAULT NULL,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  `fecha_actualizacion` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Volcado de datos para la tabla `preferencias_notificaciones`
--

INSERT INTO `preferencias_notificaciones` (`id_usuario`, `recibir_promociones`, `fecha_consentimiento`, `fecha_cancelacion`, `fecha_creacion`, `fecha_actualizacion`) VALUES
(1, 0, NULL, NULL, '2026-11-25 03:13:30', '2026-11-25 03:13:30'),
(3, 0, '2026-11-25 00:40:40', '2026-11-25 01:10:16', '2026-11-25 03:13:30', '2026-11-25 07:10:16'),
(4, 0, NULL, NULL, '2026-11-25 03:13:30', '2026-11-25 03:13:30'),
(5, 0, NULL, NULL, '2026-11-25 03:13:30', '2026-11-25 03:13:30'),
(6, 0, NULL, NULL, '2026-11-25 03:13:30', '2026-11-25 03:13:30'),
(7, 0, NULL, NULL, '2026-11-25 03:13:30', '2026-11-25 03:13:30'),
(8, 0, NULL, NULL, '2026-11-25 03:13:30', '2026-11-25 03:13:30'),
(9, 1, '2026-11-25 01:12:13', NULL, '2026-11-25 07:12:13', '2026-11-25 07:12:13'),
(10, 1, '2026-11-26 18:53:37', NULL, '2026-11-27 00:53:37', '2026-11-27 00:53:37'),
(11, 1, '2026-11-26 19:12:42', NULL, '2026-11-27 01:12:42', '2026-11-27 01:12:42');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `promociones`
--

CREATE TABLE `promociones` (
  `id_promocion` int(11) NOT NULL,
  `id_platillo` int(11) DEFAULT NULL,
  `creado_por` int(11) DEFAULT NULL,
  `titulo` varchar(150) NOT NULL,
  `descripcion` text NOT NULL,
  `imagen` varchar(1000) DEFAULT NULL,
  `codigo_promocional` varchar(50) DEFAULT NULL,
  `condiciones` text DEFAULT NULL,
  `fecha_inicio` datetime NOT NULL,
  `fecha_fin` datetime NOT NULL,
  `exclusiva` tinyint(1) NOT NULL DEFAULT 0,
  `activa` tinyint(1) NOT NULL DEFAULT 1,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  `fecha_actualizacion` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Volcado de datos para la tabla `promociones`
--

INSERT INTO `promociones` (`id_promocion`, `id_platillo`, `creado_por`, `titulo`, `descripcion`, `imagen`, `codigo_promocional`, `condiciones`, `fecha_inicio`, `fecha_fin`, `exclusiva`, `activa`, `fecha_creacion`, `fecha_actualizacion`) VALUES
(1, 1, 2, 'Super promocion 2x1 en hamburguesas', 'Disfruta dos hamburguesas clasicas por solo 3.50 dolares.', 'fotos_promociones/1ee57b4f73c05a2145d72584d6b9f8cb.jpg', 'SUPER2X1', 'Valido unicamente en el restaurante. Sujeto a disponibilidad. No acumulable con otras promociones.', '2026-11-24 21:31:36', '2026-12-04 21:31:36', 0, 1, '2026-11-25 03:36:36', '2026-11-25 03:51:29'),
(2, 2, 2, '20% de descuento en pizza', 'Disfruta una pizza personal por solo 4.00 dolares. Beneficio exclusivo para clientes registrados.', NULL, 'PIZZA20', 'Valido unicamente para clientes registrados de Tu Menu. Canjeable en el restaurante. No acumulable con otras promociones.', '2026-11-24 21:34:46', '2026-12-01 21:39:46', 1, 1, '2026-11-25 03:39:46', '2026-11-25 03:39:46'),
(9, 6, 2, 'OFERTA DE POLLO', 'Pollo 2x1', NULL, 'pollo', 'Solo en restaurante', '2026-11-26 19:55:47', '2026-12-03 19:55:47', 1, 1, '2026-11-27 01:56:48', '2026-11-27 01:56:48'),
(10, 8, 2, 'promoción de pasta', 'pastas', NULL, 'PAST123', 'Solo para llevar', '2026-11-29 11:35:43', '2026-12-06 11:35:43', 1, 1, '2026-11-29 17:36:59', '2026-11-29 17:36:59');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `sesiones`
--

CREATE TABLE `sesiones` (
  `id_sesion` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `token` char(64) NOT NULL,
  `fecha_creacion` timestamp NOT NULL DEFAULT current_timestamp(),
  `fecha_expiracion` datetime NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `sesiones`
--

INSERT INTO `sesiones` (`id_sesion`, `id_usuario`, `token`, `fecha_creacion`, `fecha_expiracion`) VALUES
(2, 2, '564f95c02b34eb9f0fe721fe8b00320caf5b04faf0f7f7a9e4361d1c05157abd', '2026-11-21 23:41:12', '2026-11-28 17:41:12'),
(3, 2, '97066b953d89178f018fccd2b78172307c8a67079ec159c5c757419b75551708', '2026-11-21 23:42:05', '2026-11-28 17:42:05'),
(4, 2, '7497b0958b17fcca5542534324bccbadad458e249950fb76ed06af85d2f67ad0', '2026-11-21 23:42:06', '2026-11-28 17:42:06'),
(5, 2, '6ed90fc667c5b020fe1bce2f497903bb100bb3f69ac26adaeb0e04677d90088a', '2026-11-21 23:42:09', '2026-11-28 17:42:09'),
(6, 2, 'f9a8870315d03e18a7800418010ebea4f9859eee1811e5a81293b91817307262', '2026-11-21 23:42:12', '2026-11-28 17:42:12'),
(8, 2, '7ee8572bc8d0e49e2bb89dc3c97624e6cdb66db0f86a65c48dd7a83c46f6d454', '2026-11-21 23:48:46', '2026-11-28 17:48:46'),
(9, 2, 'e0ee09bb69086460d90954b39f3e5983479c381b879cf8cd7fdebf8bb818f67f', '2026-11-21 23:55:45', '2026-11-28 17:55:45'),
(10, 2, '94ece224dc4a9b629f06a723dc6086dbeb43395022c90851c6fc1ac6b5fac358', '2026-11-22 02:11:34', '2026-11-28 20:11:34'),
(11, 3, '668e634749c6e7e32c8859cf506bebbfe023c5f24c5fa30034930edc21e1d50d', '2026-11-22 02:55:03', '2026-11-28 20:55:03'),
(12, 4, '93c2b18e9ecc3ef90fc5f9bfa0834074b7571ecb2e4128616739259320c12a7d', '2026-11-22 03:00:30', '2026-11-28 21:00:30'),
(13, 2, '9b36a872c3146f94105d1db4532c18d2cd9c3835bf5307abbdfff1f8affb1b34', '2026-11-22 04:18:58', '2026-11-28 22:18:58'),
(14, 5, 'fde27192ff1948f22594651a1d1c908cfd370dc79a70e4b7e8fdd0ed3a8318ff', '2026-11-22 15:51:42', '2026-11-29 09:51:42'),
(15, 6, '3327e46f0f307e6c6eedcf1fb3496c2cd975f57ddc139a981fa1691d3916487b', '2026-11-22 15:53:47', '2026-11-29 09:53:47'),
(16, 7, '46b55c8aa179338892de7f8c2338bafef0884b45767638b3d6acf85ac631b401', '2026-11-22 15:56:42', '2026-11-29 09:56:42'),
(17, 2, '3ee063ef2c328dc1bf6f562bfe24c66f8c02059d5cc86dd2097a901221db28c3', '2026-11-22 16:20:28', '2026-11-29 10:20:28'),
(18, 5, '245c30ab67bc9cf02340b85907ce06bca00939aeedca6db72432024440498dcb', '2026-11-22 17:18:06', '2026-11-29 11:18:06'),
(19, 8, 'b1771111e68e1f857049928dcaabf508c317625849163d28589562306774518f', '2026-11-22 17:23:22', '2026-11-29 11:23:22'),
(20, 2, 'fd4d1b2f6ddbfd78a14600f863902315eb073d6dbb50a4e0b497b8655f7b4bd1', '2026-11-22 17:23:56', '2026-11-29 11:23:56'),
(21, 2, '18a5883da07c6344cf99bb7175f63a4d8a6cc24adcf2bedc413db98bd52482fd', '2026-11-23 19:24:42', '2026-11-30 13:24:42'),
(22, 2, '49a9b26ba8a62f179730b460755ed46e074b455a46604a96971211904a7b81b4', '2026-11-23 19:41:25', '2026-11-30 13:41:25'),
(23, 2, '38f66edfd44d8e73a83594f217c6c66dfa4e53c92956c8e7eaff31cf51fcfbc4', '2026-11-23 19:52:59', '2026-11-30 13:52:59'),
(24, 2, '2f65934691163e39e575fb494a930d4b31ceff5cdb048aea27bd9487d17a1f51', '2026-11-23 19:55:43', '2026-11-30 13:55:43'),
(25, 2, '03340f9e31048a5ac4eaf3271dd43b86c8bf6437391a69a638c44931c10d8a44', '2026-11-23 19:58:42', '2026-11-30 13:58:42'),
(26, 2, 'cfafe615d141a1e9afa854b95cef49495341f4478f9aa4a245f912d4b00402c4', '2026-11-23 20:06:40', '2026-11-30 14:06:40'),
(27, 2, '77c175043cfed708952875b88a7564e8f613e58d1fa52760d33857b4054aa356', '2026-11-23 20:22:16', '2026-11-30 14:22:16'),
(28, 2, 'c5bbcd40d2c0ce23f12149b3f879d842c6cb914fa724e53a2089174eea2ff65c', '2026-11-23 21:05:40', '2026-11-30 15:05:40'),
(29, 2, '43b25864781ed02bbd91500f8b3045bf4f6861b3f2f9f2aee1f4158fa37cec26', '2026-11-23 21:24:10', '2026-11-30 15:24:10'),
(30, 2, '122955a63659d687b6d5837722130a2925d7a665c1471d89332f11fe967c36ee', '2026-11-23 22:05:48', '2026-11-30 16:05:48'),
(31, 3, '875bf908cdf6bed32bfb76a5d3c997fac1c8ab2a233308a05c6cb52364f63f4e', '2026-11-23 22:48:24', '2026-11-30 16:48:24'),
(32, 3, '298d0cc1006ca2af14dee5f51c5b2d34db2ca5bd12d66153ca1152495cab91e7', '2026-11-23 23:12:32', '2026-11-30 17:12:32'),
(33, 2, '25985f7a0d223671d1c93d21c300d00cb92caec0aafb734757b67dbe97a765f9', '2026-11-23 23:16:25', '2026-11-30 17:16:25'),
(34, 2, 'fdbb256719a6dd13a2f62c74547b62d8574af7b72820e8c09c8ef76bfdca3319', '2026-11-23 23:33:30', '2026-11-30 17:33:30'),
(35, 2, '2dab0158a380eeb97e67828e4e94a36d205dd353b6686ec6111d7a42cec1d806', '2026-11-23 23:41:14', '2026-11-30 17:41:14'),
(36, 2, 'ffbfce509de32f3f6a0189312d83bcd29beda4a86c556a94696e287f92eca00f', '2026-11-23 23:47:16', '2026-11-30 17:47:16'),
(37, 3, '4319e81a3642363181b9c41adaa2e8c2ac87d2c27526e8a24a63d4580f89f512', '2026-11-23 23:47:46', '2026-11-30 17:47:46'),
(38, 3, 'c1034f500a73fabf2eff4cdf457da92728f9404941653dd0a0c03227893f8b70', '2026-11-23 23:58:23', '2026-11-30 17:58:23'),
(39, 3, '52f8de447b51a4275ed9ff034870f19b8dce28ab54716c7baf571c3eb9c60285', '2026-11-24 00:04:15', '2026-11-30 18:04:15'),
(40, 3, '7937738e3f04bdee4082ef3e7405f7cb36d882cea74175581fb461dad1ee77a4', '2026-11-24 00:05:53', '2026-11-30 18:05:53'),
(41, 2, 'f7b8c1c3b4a7df65f9785ba1b57f06c61d2049de355805fb674928058ca0e433', '2026-11-24 00:11:01', '2026-11-30 18:11:01'),
(42, 2, '256e00ae71bce06073c2e7d22a706165c050733ea423ccafdf9c78bf0194c350', '2026-11-24 00:22:39', '2026-11-30 18:22:39'),
(43, 2, '87b2778d83d2c8888070b667d96976c8405cacf13c2feeb7a1b5b6b8d9b8e473', '2026-11-24 00:24:42', '2026-11-30 18:24:42'),
(44, 2, '692b077d4a9097c36ed22a65e85b0931bbb66357f086136cf3565114c1039a13', '2026-11-24 00:28:35', '2026-11-30 18:28:35'),
(45, 2, '9c7ff0a02d12aa7e829b32f1c2db25efc935fe8cfda3ecb2a9f6f49705b7b707', '2026-11-24 00:32:11', '2026-11-30 18:32:11'),
(46, 3, '7188119eae8a79d1bc07130690a8281240a15c6c5388c2796f46dfc4d1d6beba', '2026-11-24 00:50:02', '2026-11-30 18:50:02'),
(47, 2, '52eddc8a787fedeccef452c7b3da6b950ee360d87066ac194f91bde60f6611ab', '2026-11-24 00:50:49', '2026-11-30 18:50:49'),
(48, 3, '4b431f2aba71034df3eb27c86179293cc54322585f77c60360c54e27d0b060b1', '2026-11-24 00:57:33', '2026-11-30 18:57:33'),
(49, 3, '16cbafca373fc7bf718b06623f8354e39402c0b6d44c7fa5a420fbb5549d6fdb', '2026-11-24 03:44:54', '2026-11-30 21:44:54'),
(50, 2, '554e57a66abef239c96a3d1d4db4217faa79c5f0fc96ad87004c0a527d474b2f', '2026-11-24 03:48:39', '2026-11-30 21:48:39'),
(51, 2, '0f099820f7f3b1aec56c60a84ed8f6a76e517a2c9cf554800f9ad4f7b1da4179', '2026-11-25 03:35:25', '2026-12-01 21:35:25'),
(52, 3, '86d22f332a6c8c1faf36ad71270fc51336fa2c55bf5df227230f96fc9c0e87b8', '2026-11-25 03:43:40', '2026-12-01 21:43:40'),
(53, 2, '492c8096047f3448eb7e1a8d82f66af3230c70e4984c7e46c93740c70ab4e6f9', '2026-11-25 03:56:37', '2026-12-01 21:56:37'),
(54, 3, 'b51669355c3886d092e66a73aa478f7fd3b4c0c178050df2e70e7fa20887b047', '2026-11-25 04:01:23', '2026-12-01 22:01:23'),
(55, 2, '5bf611aae160d5fdbe983049fa9098012dfc0ba087bd1946d8edddef99a79757', '2026-11-25 04:40:24', '2026-12-01 22:40:24'),
(56, 3, '991b1098e78aeadeff921339bc50beaffa8a547c316866da6c17ba01fa90f543', '2026-11-25 04:42:52', '2026-12-01 22:42:52'),
(57, 2, '75986cc93465f4629fe1a724e34a8bb76700684764ff5f54d282b84c6b588657', '2026-11-25 04:45:03', '2026-12-01 22:45:03'),
(58, 2, '6ef775652f14eff74fcd38f285a05cfdac000f0eb2d520ce75bfcabc5ee967bd', '2026-11-25 04:48:11', '2026-12-01 22:48:11'),
(59, 2, '31b1606087c9da22d864a675faa8eb7bc9bad32c7e2473f6d82ae21c54349a47', '2026-11-25 04:49:36', '2026-12-01 22:49:36'),
(60, 2, '4517cea8f94c9761c1a8b590dfb5c2183db60dc298a991fa3185fe2de99850c1', '2026-11-25 05:11:24', '2026-12-01 23:11:24'),
(61, 2, '94e553fd3b7213b6dd789169316558af84b743884904b9517478f1549a68907f', '2026-11-25 05:33:31', '2026-12-01 23:33:31'),
(62, 3, 'c9d6fdda8e33f29268e1f6e3d98daabb06a3f5cb6e2257d5111ce80db60a0389', '2026-11-25 06:00:29', '2026-12-02 00:00:29'),
(63, 2, '22c1dd6428f91a284bed753633542ec86ab7797a9d53c8a6c13315484a5756e6', '2026-11-25 06:04:36', '2026-12-02 00:04:36'),
(64, 3, 'd909f61c6d888b9f08cfff3a9a849a01038c2a2312dbd853169f8faa9a16fd5f', '2026-11-25 06:12:14', '2026-12-02 00:12:14'),
(65, 3, '4e566151aebd11241716a3190a48d4a227a468ee7486e65f1dda08c801472300', '2026-11-25 06:14:04', '2026-12-02 00:14:04'),
(66, 2, 'f350a10bdab706e3a457c67bac7923fd77c790a5cfa852a3cf9b17894679d486', '2026-11-25 06:21:17', '2026-12-02 00:21:17'),
(67, 3, 'dc937ae1a082ebf61b43413d36d3d1d1b88ea48069737f587ff1af9dcbd5f112', '2026-11-25 06:36:06', '2026-12-02 00:36:06'),
(68, 3, '06177c9d947da486d8053dd77376b2d09dad89c7fb0fa67ba7d45f7572bee7b3', '2026-11-25 06:46:08', '2026-12-02 00:46:08'),
(69, 9, '48ad7df4ae333f459c2074af08d4fd6684faa719266c56f42ecb4e703609cce6', '2026-11-25 06:58:17', '2026-12-02 00:58:17'),
(70, 2, '4c20c9398277ced70dadf759638124386cd7583c457488169707cddbecc0b9c7', '2026-11-25 07:07:59', '2026-12-02 01:07:59'),
(71, 3, 'a458bfc3890787d31625db4732b55885dcc8fb6fca8b885a861137a197173ab7', '2026-11-25 07:10:13', '2026-12-02 01:10:13'),
(72, 9, '075ad1dc180b417c96a8dd8f7744639b43af56a3e8e1ea9bd6b2263b1024804d', '2026-11-25 07:12:07', '2026-12-02 01:12:07'),
(73, 2, 'b34337ccd94673aa9318eca8913a5ce0debe9476c0e99df7b13b1e2072433b28', '2026-11-25 07:28:32', '2026-12-02 01:28:32'),
(74, 10, '0d403ffd60968014474893bff395450a638888792381e5fbe60fc33e6f3e303c', '2026-11-27 00:53:08', '2026-12-03 18:53:08'),
(75, 3, '2fcbb17114e3d52dd8f65707474c3819d929ec20614527caa866e64b511aec42', '2026-11-27 01:02:42', '2026-12-03 19:02:42'),
(76, 2, 'a42f64030150acaf59d159a5cfb57f0b2fc6806e689023ce21227c6e155b7416', '2026-11-27 01:03:07', '2026-12-03 19:03:07'),
(77, 11, '31da2d88b1303b9c3e6e9bff07048ef6fbd95fdf9166e2bda38bcd3e093c85e7', '2026-11-27 01:12:05', '2026-12-03 19:12:05'),
(78, 2, '53f55d77a857538ee1b18d8a09061ea585a66b630ef863615354defc56f42ee8', '2026-11-27 01:12:59', '2026-12-03 19:12:59'),
(79, 2, '70cf62b73ff25c67ca1a13ff0e446b086af86d95262652905e9fb369562f487c', '2026-11-27 01:25:28', '2026-12-03 19:25:28'),
(80, 3, '72e9c49ba65a2a2fb320ed89ada49d2f414e4b634bacd09c3c457775fa0170d8', '2026-11-27 01:35:17', '2026-12-03 19:35:17'),
(81, 2, '2761c01313b6fd2af85b0106a59c5a8086a8ede0759b8a9a8fc37a8dd3648962', '2026-11-27 01:39:59', '2026-12-03 19:39:59'),
(82, 2, '9671811cf3b4b0cb1a473e5350a54a2240f62ee714e63206649f19747d64f521', '2026-11-27 02:27:05', '2026-12-03 20:27:05'),
(83, 10, '635abfd86a5c733d9ae1ccb9311148d2c35a4e0624ca7612f2a5870f5f2ba0db', '2026-11-29 16:14:48', '2026-12-06 10:14:48'),
(84, 2, 'e8917dac831b3edf4a5a6de40eba93db401389917f6b1d82424f68a2815f8f8d', '2026-11-29 16:19:47', '2026-12-06 10:19:47'),
(85, 2, '0cacf8f59ffbff5f547902bae93ad822757bd0aa3e27da789702c162ebc2157a', '2026-11-29 16:46:53', '2026-12-06 10:46:53'),
(86, 10, '9b2890058c1fc34d0f18639ef8c37f753f3363d490e5d8c75a2f07bafbb218c7', '2026-11-29 16:48:32', '2026-12-06 10:48:32'),
(87, 2, '3571a0108f841c8edab9968e8daf4d255c70d17091660851ec7a02f6994c65e6', '2026-11-29 17:23:09', '2026-12-06 11:23:09'),
(88, 10, '6ac6576ede26f67a2d63130050c56364d6daec4c5f180e4ee113b30f3ce58807', '2026-11-29 17:27:27', '2026-12-06 11:27:27'),
(89, 2, '0171a7c45fec96ead635a2368d3b6fddeccf969cd3e61d92940bef018c3690fa', '2026-11-29 17:32:00', '2026-12-06 11:32:00');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id_usuario` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `correo` varchar(150) NOT NULL,
  `foto_perfil` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `rol` enum('cliente','admin') NOT NULL DEFAULT 'cliente',
  `fecha_registro` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id_usuario`, `nombre`, `correo`, `foto_perfil`, `password`, `rol`, `fecha_registro`) VALUES
(1, 'Maria López', 'usuario@tumenu.com', NULL, '$2y$10$rJ9NBMaJPkZ15aRTOzrkz.UKaNlNy3Nl52yPIeahntwFwRk3W.KeG', 'cliente', '2026-11-21 23:15:53'),
(2, 'Administrador', 'admin@tumenu.com', 'fotos_perfil/e76c1b280d3ccdb0f4fabe66e4ee5af2.jpg', '$2y$10$khjOsNmXcJrAcdFAuNRwyOAPgw02ngdUa3NIQuPgE64SC3cdPQfV2', 'admin', '2026-11-21 23:15:53'),
(3, 'Nelson García', 'nelson@correo.com', NULL, '$2y$10$c4ILi9Q6sHX6l4T1WhNi..SqytQAKpwmDSUgVE6hB8X641iojxrrq', 'cliente', '2026-11-21 23:30:24'),
(4, 'Carlos Martinez', 'carlos@correo.com', NULL, '$2y$10$xZLR9PoPobeNvszj/.OSIuZlzBRpU2sU7EsvmgbZJALoAmXOoDpYu', 'cliente', '2026-11-22 03:00:08'),
(5, 'Luis Emmanuel Deleon Portillo', 'luis@gmail.com', NULL, '$2y$10$hEiw63MEErPdoFJ4BTOC5.Q8AItLjwp8e78vGNS3FT/rd5au77LlW', 'cliente', '2026-11-22 15:51:27'),
(6, 'marcela', 'marcela@gmail.com', NULL, '$2y$10$pmcwRG54YEyQ6ooIqD7At.KoFC2efvIWUQJv24zzyLYDFEMmQYaL.', 'cliente', '2026-11-22 15:53:29'),
(7, 'susan', 'susanaleman@gmail.com', NULL, '$2y$10$pelvfs3ThlUdq0IIw1tbru9gxI/gr7jTgzlq67/CKOhW0pl9.V.eS', 'cliente', '2026-11-22 15:56:16'),
(8, 'Nelson', 'nelson@gmail.com', NULL, '$2y$10$.iSQ0SriOWzQpgyEwl.diu1gaAlPh7o0SokDl5KJ.fCwVec365vEC', 'cliente', '2026-11-22 17:23:02'),
(9, 'riki', 'rikijr503100@gmail.com', NULL, '$2y$10$dJ.I3O3D8ynjOrMppvMH4OSQn9J/GjgYtsMsMPgBxJMqHFJVk2IDq', 'cliente', '2026-11-25 06:58:07'),
(10, 'Emmanuel Deleon', 'ld6209014@gmail.com', 'fotos_perfil/78524eea4c230cb47cce5d2094bcc4e8.jpg', '$2y$10$uQDmyr6U8V8qBG3G3Vy9SuGRVAjT.b7T/cx1BzxEw2dcbjDSHsIJ2', 'cliente', '2026-11-27 00:52:41'),
(11, 'Gámez', 'tutajr100@gmail.com', NULL, '$2y$10$O9a072u6IT6v4jZpP9kCfe98uIGcVz.ZyOcnktIm6O1gdVzZ8BfdG', 'cliente', '2026-11-27 01:11:48');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `categorias`
--
ALTER TABLE `categorias`
  ADD PRIMARY KEY (`id_categoria`),
  ADD UNIQUE KEY `nombre` (`nombre`);

--
-- Indices de la tabla `configuracion_restaurante`
--
ALTER TABLE `configuracion_restaurante`
  ADD PRIMARY KEY (`id_configuracion`);

--
-- Indices de la tabla `favoritos`
--
ALTER TABLE `favoritos`
  ADD PRIMARY KEY (`id_favorito`),
  ADD UNIQUE KEY `uq_usuario_platillo` (`id_usuario`,`id_platillo`),
  ADD KEY `idx_favoritos_platillo` (`id_platillo`);

--
-- Indices de la tabla `historial_envios`
--
ALTER TABLE `historial_envios`
  ADD PRIMARY KEY (`id_envio`),
  ADD UNIQUE KEY `uq_promocion_usuario` (`id_promocion`,`id_usuario`),
  ADD KEY `idx_envios_usuario` (`id_usuario`),
  ADD KEY `idx_envios_estado` (`estado`),
  ADD KEY `idx_envios_fecha` (`fecha_envio`);

--
-- Indices de la tabla `platillos`
--
ALTER TABLE `platillos`
  ADD PRIMARY KEY (`id_platillo`),
  ADD KEY `id_categoria` (`id_categoria`);

--
-- Indices de la tabla `preferencias_notificaciones`
--
ALTER TABLE `preferencias_notificaciones`
  ADD PRIMARY KEY (`id_usuario`),
  ADD KEY `idx_preferencias_promociones` (`recibir_promociones`);

--
-- Indices de la tabla `promociones`
--
ALTER TABLE `promociones`
  ADD PRIMARY KEY (`id_promocion`),
  ADD KEY `idx_promociones_platillo` (`id_platillo`),
  ADD KEY `idx_promociones_creador` (`creado_por`),
  ADD KEY `idx_promociones_vigencia` (`activa`,`fecha_inicio`,`fecha_fin`);

--
-- Indices de la tabla `sesiones`
--
ALTER TABLE `sesiones`
  ADD PRIMARY KEY (`id_sesion`),
  ADD UNIQUE KEY `token` (`token`),
  ADD KEY `id_usuario` (`id_usuario`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id_usuario`),
  ADD UNIQUE KEY `correo` (`correo`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `categorias`
--
ALTER TABLE `categorias`
  MODIFY `id_categoria` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `configuracion_restaurante`
--
ALTER TABLE `configuracion_restaurante`
  MODIFY `id_configuracion` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `favoritos`
--
ALTER TABLE `favoritos`
  MODIFY `id_favorito` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT de la tabla `historial_envios`
--
ALTER TABLE `historial_envios`
  MODIFY `id_envio` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT de la tabla `platillos`
--
ALTER TABLE `platillos`
  MODIFY `id_platillo` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `promociones`
--
ALTER TABLE `promociones`
  MODIFY `id_promocion` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `sesiones`
--
ALTER TABLE `sesiones`
  MODIFY `id_sesion` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=90;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id_usuario` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `favoritos`
--
ALTER TABLE `favoritos`
  ADD CONSTRAINT `fk_favoritos_platillo` FOREIGN KEY (`id_platillo`) REFERENCES `platillos` (`id_platillo`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_favoritos_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `historial_envios`
--
ALTER TABLE `historial_envios`
  ADD CONSTRAINT `fk_envios_promocion` FOREIGN KEY (`id_promocion`) REFERENCES `promociones` (`id_promocion`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_envios_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `platillos`
--
ALTER TABLE `platillos`
  ADD CONSTRAINT `platillos_ibfk_1` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `preferencias_notificaciones`
--
ALTER TABLE `preferencias_notificaciones`
  ADD CONSTRAINT `fk_preferencias_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `promociones`
--
ALTER TABLE `promociones`
  ADD CONSTRAINT `fk_promociones_creador` FOREIGN KEY (`creado_por`) REFERENCES `usuarios` (`id_usuario`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_promociones_platillo` FOREIGN KEY (`id_platillo`) REFERENCES `platillos` (`id_platillo`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Filtros para la tabla `sesiones`
--
ALTER TABLE `sesiones`
  ADD CONSTRAINT `sesiones_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
