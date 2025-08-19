<?php
header('Content-Type: application/json; charset=utf-8');
include 'Conexion.php';

$conexion = new Conexion();
$baseUrl = "http://192.168.1.72/Proyecto_concesionaria/motosImg/";

if ($conexion->conn === null) {
    echo json_encode(['success' => false, 'message' => 'Error en conexión']);
    exit;
}

// Mostrar múltiples categorías
$sql = "
    SELECT 
        m.id_moto, m.marca, m.modelo, m.anio, m.precio, m.stok, m.categoria,
        e.cilindrada, e.potencia, e.motor, e.transmision, e.peso, e.velocidad_maxima, e.combustible
    FROM motos m
    LEFT JOIN especificaciones_moto e ON m.id_moto = e.id_moto
    WHERE m.categoria IN ('Deportiva', 'Urbana', 'Doble Proposito', 'Chopper')
";
$result = $conexion->conn->query($sql);

if (!$result) {
    echo json_encode(['success' => false, 'message' => 'Error SQL: ' . $conexion->conn->error]);
    exit;
}

$motos = [];

while ($row = $result->fetch_assoc()) {
    $id_moto = $row['id_moto'];

    // Obtener imágenes
    $imagenes_array = [];
    $imgSql = "SELECT url_imagen, url_imagen2, url_imagen3 FROM moto_imagenes WHERE id_moto = $id_moto";
    $imagenes_result = $conexion->conn->query($imgSql);

    if ($imagenes_result && $imagenes_result->num_rows > 0) {
        $img_row = $imagenes_result->fetch_assoc();
        foreach (['url_imagen', 'url_imagen2', 'url_imagen3'] as $key) {
            if (!empty($img_row[$key])) {
                $nombreArchivo = basename($img_row[$key]);
                $nombreArchivoConTimestamp = $nombreArchivo . "?t=" . time(); // evitar caché
                $imagenes_array[] = ['nombre_imagen' => $nombreArchivoConTimestamp];
            }
        }
    }

    // Obtener colores
    $colores_array = [];
    $colorSql = "SELECT color_nombre FROM moto_colores WHERE id_moto = $id_moto";
    $colores_result = $conexion->conn->query($colorSql);

    if ($colores_result && $colores_result->num_rows > 0) {
        while ($color = $colores_result->fetch_assoc()) {
            $colores_array[] = ['color_nombre' => $color['color_nombre']];
        }
    }

    // 🔧 Obtener especificaciones técnicas
    $especificaciones = [
        'cilindrada' => $row['cilindrada'] !== null ? (int)$row['cilindrada'] : null,
        'potencia' => $row['potencia'] !== null ? (int)$row['potencia'] : null,
        'motor' => $row['motor'] !== null ? $row['motor'] : null,
        'transmision' => $row['transmision'] !== null ? $row['transmision'] : null,
        'peso' => $row['peso'] !== null ? (float)$row['peso'] : null,
        'velocidad_maxima' => $row['velocidad_maxima'] !== null ? (int)$row['velocidad_maxima'] : null,
        'combustible' => $row['combustible'] !== null ? $row['combustible'] : null
    ];

    $motos[] = [
        'id_moto' => (int)$row['id_moto'],
        'marca' => $row['marca'],
        'modelo' => $row['modelo'],
        'anio' => (int)$row['anio'],
        'precio' => (float)$row['precio'],
        'stok' => (int)$row['stok'],
        'categoria' => $row['categoria'],
        'imagenes' => $imagenes_array,
        'colores' => $colores_array,
        'especificaciones' => $especificaciones  // ✅ Aquí van las especificaciones
    ];
}

echo json_encode(['success' => true, 'motos' => $motos], JSON_UNESCAPED_UNICODE);
exit;
?>