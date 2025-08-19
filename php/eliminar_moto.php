<?php
header('Content-Type: application/json; charset=utf-8');
include 'Conexion.php';

$conexion = new Conexion();
$conn = $conexion->conn;

// Validar conexión
if ($conn === null) {
    echo json_encode(['success' => false, 'message' => 'Error en conexión']);
    exit;
}

// Validar que se recibió el ID
if (!isset($_POST['id_moto'])) {
    echo json_encode(['success' => false, 'message' => 'Falta el parámetro id_moto']);
    exit;
}

$id_moto = intval($_POST['id_moto']);

// Verificar que la moto exista
$stmt = $conn->prepare("SELECT id_moto FROM motos WHERE id_moto = ?");
$stmt->bind_param("i", $id_moto);
$stmt->execute();
if ($stmt->get_result()->num_rows == 0) {
    echo json_encode(['success' => false, 'message' => 'La moto no existe']);
    exit;
}
$stmt->close();

// Carpeta de imágenes
$carpeta = $_SERVER['DOCUMENT_ROOT'] . "/Proyecto_concesionaria/motosImg/";

// Iniciar transacción
$conn->begin_transaction();

try {
    // Obtener imágenes antes de eliminar
    $stmtImg = $conn->prepare("SELECT url_imagen, url_imagen2, url_imagen3 FROM moto_imagenes WHERE id_moto = ?");
    $stmtImg->bind_param("i", $id_moto);
    $stmtImg->execute();
    $resultImg = $stmtImg->get_result();
    if ($resultImg->num_rows > 0) {
        $row = $resultImg->fetch_assoc();
        foreach ($row as $url) {
            if (!empty($url)) {
                $ruta = $carpeta . $url;
                if (file_exists($ruta)) {
                    unlink($ruta); // Borrar archivo físico
                }
            }
        }
    }
    $stmtImg->close();

    // Eliminar en orden correcto
    $conn->query("DELETE FROM moto_colores WHERE id_moto = $id_moto");
    $conn->query("DELETE FROM especificaciones_moto WHERE id_moto = $id_moto");
    $conn->query("DELETE FROM moto_imagenes WHERE id_moto = $id_moto");
    $conn->query("DELETE FROM motos WHERE id_moto = $id_moto");

    $conn->commit();

    echo json_encode([
        'success' => true,
        'message' => 'Moto eliminada correctamente'
    ]);

} catch (Exception $e) {
    $conn->rollback();
    echo json_encode([
        'success' => false,
        'message' => 'Error al eliminar: ' . $e->getMessage()
    ]);
}
?>