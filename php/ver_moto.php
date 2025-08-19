<?php
header('Content-Type: application/json; charset=utf-8');
include 'Conexion.php';

$conexion = new Conexion();
$baseUrl = "http://192.168.1.72/Proyecto_concesionaria/motosImg/";

if ($conexion->conn === null) {
    echo json_encode(['success' => false, 'message' => 'Error en conexión'], JSON_UNESCAPED_UNICODE);
    exit;
}

// Consulta con LEFT JOIN a especificaciones_moto
$sql = "
    SELECT 
        m.id_moto, m.marca, m.modelo, m.anio, m.precio, m.stok, m.categoria,
        e.cilindrada, e.potencia, e.motor, e.transmision, e.peso, e.velocidad_maxima, e.combustible
    FROM motos m
    LEFT JOIN especificaciones_moto e ON m.id_moto = e.id_moto
";

$result = $conexion->conn->query($sql);

if (!$result) {
    echo json_encode(['success' => false, 'message' => 'Error SQL: ' . $conexion->conn->error], JSON_UNESCAPED_UNICODE);
    exit;
}

$motos = [];

while ($row = $result->fetch_assoc()) {
    $id_moto = (int)$row['id_moto'];

    // --- Imágenes ---
    $imagenes_array = [];
    $imgSql = "SELECT url_imagen, url_imagen2, url_imagen3 FROM moto_imagenes WHERE id_moto = $id_moto";
    $imgResult = $conexion->conn->query($imgSql);
    if ($imgResult && $imgResult->num_rows > 0) {
        $imgRow = $imgResult->fetch_assoc();
        foreach (['url_imagen', 'url_imagen2', 'url_imagen3'] as $key) {
            if (!empty($imgRow[$key])) {
                $nombreArchivo = basename($imgRow[$key]);
                $imagenes_array[] = ['nombre_imagen' => $nombreArchivo];
            }
        }
    }

    // --- Colores ---
    $colores_array = [];
    $colorSql = "SELECT color_nombre FROM moto_colores WHERE id_moto = $id_moto";
    $colorResult = $conexion->conn->query($colorSql);
    if ($colorResult && $colorResult->num_rows > 0) {
        while ($color = $colorResult->fetch_assoc()) {
            $colores_array[] = ['color_nombre' => $color['color_nombre']];
        }
    }

    // --- Especificaciones ---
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
        'id_moto' => $id_moto,
        'marca' => $row['marca'],
        'modelo' => $row['modelo'],
        'anio' => (int)$row['anio'],
        'precio' => (float)$row['precio'],
        'stok' => (int)$row['stok'],
        'categoria' => $row['categoria'],
        'imagenes' => $imagenes_array,
        'colores' => $colores_array,
        'especificaciones' => $especificaciones  // ✅ Incluimos especificaciones
    ];
}

echo json_encode(['success' => true, 'motos' => $motos], JSON_UNESCAPED_UNICODE);
$conexion->conn->close();
exit;
?>