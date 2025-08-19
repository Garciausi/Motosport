<?php
header('Content-Type: application/json');
include 'Conexion.php';

$conexion = new Conexion();

// Datos de la moto
$marca = $_POST['marca'] ?? '';
$modelo = $_POST['modelo'] ?? '';
$anio = $_POST['anio'] ?? '';
$precio = $_POST['precio'] ?? '';
$stok = $_POST['stok'] ?? '';
$categoria = $_POST['categoria'] ?? '';

// Nuevos campos técnicos
$cilindrada = $_POST['cilindrada'] ?? null;
$potencia = $_POST['potencia'] ?? null;
$motor = $_POST['motor'] ?? null;
$transmision = $_POST['transmision'] ?? null;
$peso = $_POST['peso'] ?? null;
$velocidad_maxima = $_POST['velocidad_maxima'] ?? null;
$combustible = $_POST['combustible'] ?? null;

// Arrays
$imagenes = json_decode($_POST['imagenes'] ?? '[]', true);
$colores = json_decode($_POST['colores'] ?? '[]', true);

// Validación básica
if (!$marca || !$modelo || !$anio || !$precio || !$stok || !$categoria) {
    echo json_encode(['success' => false, 'message' => 'Faltan datos obligatorios']);
    exit;
}

// Insertar moto
$sqlMoto = "INSERT INTO motos (marca, modelo, anio, precio, stok, categoria) VALUES (?, ?, ?, ?, ?, ?)";
$stmt = $conexion->conn->prepare($sqlMoto);
if (!$stmt) {
    echo json_encode(['success' => false, 'message' => 'Error en prepare moto: ' . $conexion->conn->error]);
    exit;
}
$stmt->bind_param("sssiis", $marca, $modelo, $anio, $precio, $stok, $categoria);
if (!$stmt->execute()) {
    echo json_encode(['success' => false, 'message' => 'Error al insertar moto: ' . $stmt->error]);
    exit;
}
$idMoto = $stmt->insert_id;
$stmt->close();

// Insertar especificaciones técnicas
$sqlEsp = "INSERT INTO especificaciones_moto (id_moto, cilindrada, potencia, motor, transmision, peso, velocidad_maxima, combustible) 
           VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
$stmtEsp = $conexion->conn->prepare($sqlEsp);
if (!$stmtEsp) {
    echo json_encode(['success' => false, 'message' => 'Error en prepare especificaciones: ' . $conexion->conn->error]);
    exit;
}

// 👉 CORREGIDO: 8 tipos, 8 variables
$stmtEsp->bind_param("iisssdis", $idMoto, $cilindrada, $potencia, $motor, $transmision, $peso, $velocidad_maxima, $combustible);
$stmtEsp->execute();
$stmtEsp->close();

// Carpeta de imágenes
$carpeta = "motosImg/";
if (!file_exists($carpeta)) {
    mkdir($carpeta, 0777, true);
}

$url1 = $url2 = $url3 = null;

for ($i = 0; $i < count($imagenes) && $i < 3; $i++) {
    $base64 = $imagenes[$i];
    $nombreArchivo = "moto_{$idMoto}_$i.png";
    $rutaArchivo = $carpeta . $nombreArchivo;

    if (file_put_contents($rutaArchivo, base64_decode($base64))) {
        if ($i == 0) $url1 = $nombreArchivo;
        if ($i == 1) $url2 = $nombreArchivo;
        if ($i == 2) $url3 = $nombreArchivo;
    }
}

// Insertar imágenes
$sqlImagen = "INSERT INTO moto_imagenes (id_moto, url_imagen, url_imagen2, url_imagen3) VALUES (?, ?, ?, ?)";
$stmtImg = $conexion->conn->prepare($sqlImagen);
if (!$stmtImg) {
    echo json_encode(['success' => false, 'message' => 'Error en prepare imágenes: ' . $conexion->conn->error]);
    exit;
}
$stmtImg->bind_param("isss", $idMoto, $url1, $url2, $url3);
if (!$stmtImg->execute()) {
    echo json_encode(['success' => false, 'message' => 'Error al insertar imágenes: ' . $stmtImg->error]);
    exit;
}
$stmtImg->close();

// Insertar colores
$sqlColor = "INSERT INTO moto_colores (id_moto, color_nombre) VALUES (?, ?)";
$stmtCol = $conexion->conn->prepare($sqlColor);
if (!$stmtCol) {
    echo json_encode(['success' => false, 'message' => 'Error en prepare colores: ' . $conexion->conn->error]);
    exit;
}
foreach ($colores as $color) {
    $stmtCol->bind_param("is", $idMoto, $color);
    $stmtCol->execute();
}
$stmtCol->close();

echo json_encode(['success' => true, 'message' => 'Moto insertada con éxito']);
?>