<?php
// Eliminar cualquier salida previa
if (ob_get_level()) {
    while (ob_get_level()) ob_end_clean();
}
ob_start();

// Solo este encabezado
header('Content-Type: application/json; charset=utf-8');

// Incluir conexión
include 'Conexion.php';

$conexion = new Conexion();
$conn = $conexion->conn;

// Validar conexión
if (!$conn || $conn->connect_error) {
    @ob_end_clean();
    echo json_encode(['success' => false, 'message' => 'Error de conexión a la base de datos']);
    exit;
}

// Recibir datos
$idMoto = isset($_POST['id_moto']) ? intval($_POST['id_moto']) : 0;
$marca = trim($_POST['marca'] ?? '');
$modelo = trim($_POST['modelo'] ?? '');
$anio = trim($_POST['anio'] ?? '');
$precio = trim($_POST['precio'] ?? '');
$stok = trim($_POST['stok'] ?? '');
$categoria = trim($_POST['categoria'] ?? '');

// ✅ Especificaciones
$cilindrada = $_POST['cilindrada'] ?? '';
$potencia = $_POST['potencia'] ?? '';
$motor = $_POST['motor'] ?? '';
$transmision = $_POST['transmision'] ?? '';
$peso = $_POST['peso'] ?? '';
$velocidad_maxima = $_POST['velocidad_maxima'] ?? '';
$combustible = $_POST['combustible'] ?? '';

// Limpiar
$motor = trim($motor);
$transmision = trim($transmision);
$combustible = trim($combustible);

// Convertir tipos
$cilindrada = is_numeric($cilindrada) ? (int)$cilindrada : null;
$potencia = is_numeric($potencia) ? (int)$potencia : null;
$peso = is_numeric($peso) ? (float)$peso : null;
$velocidad_maxima = is_numeric($velocidad_maxima) ? (int)$velocidad_maxima : null;

// Validar campos obligatorios
if (!$idMoto || !$marca || !$modelo || !$anio || !$precio || !$stok || !$categoria) {
    @ob_end_clean();
    echo json_encode(['success' => false, 'message' => 'Faltan datos obligatorios']);
    exit;
}

// Iniciar transacción
$conn->begin_transaction();

try {
    // 1. Actualizar moto
    $stmt = $conn->prepare("UPDATE motos SET marca = ?, modelo = ?, anio = ?, precio = ?, stok = ?, categoria = ? WHERE id_moto = ?");
    $stmt->bind_param("sssiisi", $marca, $modelo, $anio, $precio, $stok, $categoria, $idMoto);
    $stmt->execute();
    $stmt->close();

    // 2. Manejo de imágenes
    $resImg = $conn->prepare("SELECT url_imagen, url_imagen2, url_imagen3 FROM moto_imagenes WHERE id_moto = ?");
    $resImg->bind_param("i", $idMoto);
    $resImg->execute();
    $resultImg = $resImg->get_result();
    $existeImg = $resultImg->num_rows > 0;
    $imagenesAntiguas = $existeImg ? $resultImg->fetch_assoc() : [];
    $resImg->close();

    $urlsParaBD = [];
    $carpeta = $_SERVER['DOCUMENT_ROOT'] . "/Proyecto_concesionaria/motosImg/";
    $imagenes = json_decode($_POST['imagenes'] ?? '[]', true);

    for ($i = 0; $i < 3; $i++) {
        $campo = "url_imagen" . ($i == 0 ? "" : $i + 1);
        $imagenAntigua = $imagenesAntiguas[$campo] ?? null;

        if (isset($imagenes[$i]) && $imagenes[$i] !== null && $imagenes[$i] !== '') {
            $imgData = $imagenes[$i];

            // Si es base64 (comienza con "data:image" o es base64 puro)
            if (strpos($imgData, 'data:image') === 0 || base64_encode(base64_decode($imgData, true)) === $imgData) {
                // Limpiar base64
                $base64Data = preg_replace('#^data:image/\w+;base64,#i', '', $imgData);
                $contenido = base64_decode($base64Data, true);
                if ($contenido === false) {
                    throw new Exception("Base64 inválido en imagen $i");
                }

                // Nombre del archivo
                $nombreArchivo = "moto_{$idMoto}_{$i}.png";
                $rutaArchivo = $carpeta . $nombreArchivo;

                // Guardar archivo
                if (file_put_contents($rutaArchivo, $contenido) === false) {
                    throw new Exception("No se pudo guardar la imagen en: $rutaArchivo");
                }

                $urlsParaBD[] = $nombreArchivo;
            } else {
                // No es base64 → es una URL existente
                $urlsParaBD[] = $imgData;
            }
        } else {
            // No se envió nueva imagen → usar la antigua
            $urlsParaBD[] = $imagenAntigua;
        }
    }

    // Insertar o actualizar imágenes
    if ($existeImg) {
        $sqlImg = "UPDATE moto_imagenes SET url_imagen = ?, url_imagen2 = ?, url_imagen3 = ? WHERE id_moto = ?";
        $stmtImg = $conn->prepare($sqlImg);
        $stmtImg->bind_param("sssi", $urlsParaBD[0], $urlsParaBD[1], $urlsParaBD[2], $idMoto);
    } else {
        $sqlImg = "INSERT INTO moto_imagenes (url_imagen, url_imagen2, url_imagen3, id_moto) VALUES (?, ?, ?, ?)";
        $stmtImg = $conn->prepare($sqlImg);
        $stmtImg->bind_param("sssi", $urlsParaBD[0], $urlsParaBD[1], $urlsParaBD[2], $idMoto);
    }
    $stmtImg->execute();
    $stmtImg->close();

    // 3. Colores
    $colores = json_decode($_POST['colores'] ?? '[]', true);
    if (is_array($colores)) {
        $stmtDel = $conn->prepare("DELETE FROM moto_colores WHERE id_moto = ?");
        $stmtDel->bind_param("i", $idMoto);
        $stmtDel->execute();
        $stmtDel->close();

        $stmtCol = $conn->prepare("INSERT INTO moto_colores (id_moto, color_nombre) VALUES (?, ?)");
        foreach ($colores as $color) {
            if (is_string($color) && !empty($color)) {
                $stmtCol->bind_param("is", $idMoto, $color);
                $stmtCol->execute();
            }
        }
        $stmtCol->close();
    }

    // 4. Especificaciones
    $existeEsp = $conn->prepare("SELECT id_especificacion FROM especificaciones_moto WHERE id_moto = ?");
    $existeEsp->bind_param("i", $idMoto);
    $existeEsp->execute();
    $existeEsp->store_result();

    if ($existeEsp->num_rows > 0) {
        $sqlEsp = "UPDATE especificaciones_moto SET cilindrada = ?, potencia = ?, motor = ?, transmision = ?, peso = ?, velocidad_maxima = ?, combustible = ? WHERE id_moto = ?";
    } else {
        $sqlEsp = "INSERT INTO especificaciones_moto (id_moto, cilindrada, potencia, motor, transmision, peso, velocidad_maxima, combustible) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    }

    $stmtEsp = $conn->prepare($sqlEsp);
    if (!$stmtEsp) throw new Exception("Error SQL especificaciones: " . $conn->error);

    // ✅ bind_param CORREGIDO: i i s s d i s i
    if ($existeEsp->num_rows > 0) {
        $stmtEsp->bind_param("iissdisi", 
            $cilindrada, 
            $potencia, 
            $motor, 
            $transmision, 
            $peso, 
            $velocidad_maxima, 
            $combustible, 
            $idMoto
        );
    } else {
        $stmtEsp->bind_param("iissdisi", 
            $idMoto, 
            $cilindrada, 
            $potencia, 
            $motor, 
            $transmision, 
            $peso, 
            $velocidad_maxima, 
            $combustible
        );
    }

    $stmtEsp->execute();
    $stmtEsp->close();
    $existeEsp->close();

    // ✅ Confirmar transacción
    $conn->commit();

    // ✅ Respuesta final
    @ob_end_clean();
    echo json_encode([
        'success' => true,
        'message' => 'Moto modificada correctamente'
    ]);

} catch (Exception $e) {
    $conn->rollback();
    @ob_end_clean();
    echo json_encode([
        'success' => false,
        'message' => 'Error: ' . $e->getMessage()
    ]);
}

// Enviar respuesta
ob_end_flush();
?>